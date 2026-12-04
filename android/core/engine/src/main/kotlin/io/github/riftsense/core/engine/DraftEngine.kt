package io.github.riftsense.core.engine

import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.EngineConfig
import io.github.riftsense.core.model.MatchupStats
import io.github.riftsense.core.model.RiftSnapshot
import kotlin.math.exp
import kotlin.math.roundToInt

class DraftEngine(
    private val snapshot: RiftSnapshot,
    private val stats: StatsProvider? = null,
    private val config: EngineConfig = snapshot.engineConfig,
) {
    private val championsById = snapshot.champions.champions.associateBy { it.id }
    private val roleOrder = listOf("baron", "jungle", "mid", "dragon", "support")

    fun analyze(state: DraftState): DraftAnalysis {
        val recommendations = candidatesFor(state)
            .map { champion -> scoreCandidate(champion, state) }
            .sortedWith(compareByDescending<PickRecommendation> { it.score }.thenBy { it.championId })
            .take(config.score.top)

        val laneOpponent = laneOpponent(state)
        val counters = if (laneOpponent == null) {
            emptyList()
        } else {
            candidatesFor(state)
                .mapNotNull { champion ->
                    val delta = matchupDelta(champion.id, laneOpponent.championId, state.myRole)
                    if (delta <= 0) {
                        null
                    } else {
                        CounterPick(
                            championId = champion.id,
                            role = state.myRole,
                            delta = delta,
                            rating = curatedRating(champion.id, laneOpponent.championId, state.myRole),
                        )
                    }
                }
                .sortedWith(compareByDescending<CounterPick> { it.delta }.thenBy { it.championId })
                .take(5)
        }

        val allyChampions = allyChampions(state)
        val enemyChampions = state.enemies.mapNotNull { championsById[it.championId] }
        return DraftAnalysis(
            recommendations = recommendations,
            counters = counters,
            allyComp = TeamComposition.report(allyChampions, config),
            enemyComp = TeamComposition.report(enemyChampions, config),
            estimate = estimate(state, allyChampions, enemyChampions),
        )
    }

    private fun candidatesFor(state: DraftState): List<Champion> {
        val unavailable = buildSet {
            addAll(state.bans)
            addAll(state.allies.map { it.championId })
            addAll(state.enemies.map { it.championId })
            state.myChampion?.let(::add)
        }
        return snapshot.champions.champions
            .filter { state.myRole in it.roles && it.id !in unavailable }
            .sortedBy { it.id }
    }

    private fun scoreCandidate(champion: Champion, state: DraftState): PickRecommendation {
        val opponent = laneOpponent(state)
        val meta = metaFor(champion.id, state.myRole)
        val lane = opponent?.let { matchupDelta(champion.id, it.championId, state.myRole) } ?: 0.0
        val otherEnemies = state.enemies.filter { it.championId != opponent?.championId }
        val team = if (otherEnemies.isEmpty()) {
            0.0
        } else {
            otherEnemies.map { matchupDelta(champion.id, it.championId, state.myRole) }.average()
        }
        val synergyValues = state.allies.map { ally ->
            synergyDelta(champion.id, ally.championId, state.myRole)
        }
        val synergy = if (synergyValues.isEmpty()) 0.0 else synergyValues.average()
        val compFit = TeamComposition.fitScore(champion, allyChampions(state), config)
        val pool = if (champion.id in state.championPool) 1.0 else 0.0
        val weights = config.weights
        val raw = weights.meta * meta +
            weights.lane * lane +
            weights.team * team +
            weights.synergy * synergy +
            weights.comp * compFit * 0.03 +
            weights.pool * pool * 0.01

        val tier = tierFor(champion.id, state.myRole)
        val bestAlly = state.allies.maxByOrNull {
            synergyDelta(champion.id, it.championId, state.myRole)
        }
        val reasons = buildReasons(
            state = state,
            candidate = champion,
            meta = meta,
            tier = tier,
            lane = lane,
            team = team,
            synergy = synergy,
            bestAlly = bestAlly?.championId,
            compFit = compFit,
            pool = pool > 0,
        )

        return PickRecommendation(
            championId = champion.id,
            role = state.myRole,
            score = (100.0 / (1.0 + exp(-raw * config.score.scale))).roundToInt(),
            breakdown = ScoreBreakdown(
                meta = weights.meta * meta,
                lane = weights.lane * lane,
                team = weights.team * team,
                synergy = weights.synergy * synergy,
                compFit = weights.comp * compFit * 0.03,
                pool = weights.pool * pool * 0.01,
                raw = raw,
            ),
            reasons = reasons,
        )
    }

    private fun buildReasons(
        state: DraftState,
        candidate: Champion,
        meta: Double,
        tier: String?,
        lane: Double,
        team: Double,
        synergy: Double,
        bestAlly: String?,
        compFit: Double,
        pool: Boolean,
    ): List<DraftReason> {
        data class WeightedReason(val weight: Double, val reason: DraftReason)

        val candidates = mutableListOf<WeightedReason>()
        if (lane > 0) {
            candidates += WeightedReason(
                config.weights.lane * lane,
                DraftReason(
                    code = ReasonCode.LaneGood,
                    enemyId = laneOpponent(state)?.championId,
                    value = lane,
                ),
            )
        }
        if (team > 0) {
            candidates += WeightedReason(
                config.weights.team * team,
                DraftReason(code = ReasonCode.TeamGood, value = team),
            )
        }
        if (synergy > 0) {
            candidates += WeightedReason(
                config.weights.synergy * synergy,
                DraftReason(code = ReasonCode.Synergy, allyId = bestAlly, value = synergy),
            )
        }
        if (pool) {
            candidates += WeightedReason(
                config.weights.pool * 0.01,
                DraftReason(code = ReasonCode.Pool),
            )
        }
        if (meta > 0) {
            candidates += WeightedReason(
                config.weights.meta * meta,
                DraftReason(code = ReasonCode.MetaStrong, tier = tier ?: "B", value = meta),
            )
        }
        if (compFit > 0) {
            val base = TeamComposition.profile(allyChampions(state), config)
            val tags = candidate.tags
            val code = when {
                base.frontline < config.composition.frontlineLackBelow &&
                    (tags?.frontline ?: 0) >= 2 -> ReasonCode.FillsFrontline

                base.apShare <= 0.2 && tags?.damage == "AP" -> ReasonCode.FillsMagicDamage
                base.apShare >= 0.8 && tags?.damage == "AD" -> ReasonCode.FillsPhysicalDamage
                base.engage < 1.0 && (tags?.engage ?: 0) >= 2 -> ReasonCode.MissingEngage
                base.cc < config.composition.lowCcBelow && (tags?.cc ?: 0) >= 2 -> ReasonCode.LowCc
                else -> null
            }
            if (code != null) {
                candidates += WeightedReason(
                    config.weights.comp * compFit * 0.03,
                    DraftReason(code = code, value = compFit),
                )
            }
        }
        return candidates
            .sortedWith(compareByDescending<WeightedReason> { it.weight }.thenBy { it.reason.code.name })
            .take(3)
            .map { it.reason }
    }

    private fun laneOpponent(state: DraftState): DraftPick? {
        return state.enemies.firstOrNull { it.role == state.myRole }
            ?: state.enemies.firstOrNull { enemy ->
                val champion = championsById[enemy.championId] ?: return@firstOrNull false
                state.myRole in champion.roles
            }
    }

    private fun allyChampions(state: DraftState): List<Champion> {
        val ids = buildList {
            addAll(state.allies.map { it.championId })
            state.myChampion?.let(::add)
        }.distinct()
        return ids.mapNotNull { championsById[it] }
    }

    private fun estimate(
        state: DraftState,
        allyChampions: List<Champion>,
        enemyChampions: List<Champion>,
    ): DraftEstimate {
        val allyByRole = roleMap(state.allies, state.myChampion, state.myRole)
        val enemyByRole = roleMap(state.enemies, null, null)
        var laneSum = 0.0
        for (role in roleOrder) {
            val ally = allyByRole[role] ?: continue
            val enemy = enemyByRole[role] ?: continue
            laneSum += matchupDelta(ally, enemy, role)
        }
        val allyMeta = allyByRole.entries.sumOf { (role, id) -> metaFor(id, role) }
        val enemyMeta = enemyByRole.entries.sumOf { (role, id) -> metaFor(id, role) }
        val allyFit = TeamComposition.teamFit(allyChampions, config)
        val enemyFit = TeamComposition.teamFit(enemyChampions, config)
        val edge = laneSum +
            config.estimate.compWeight * (allyFit - enemyFit) * config.estimate.compScale +
            allyMeta - enemyMeta
        val value = (1.0 / (1.0 + exp(-edge * config.estimate.scale)))
            .coerceIn(config.estimate.clampLow, config.estimate.clampHigh)
        return DraftEstimate(value)
    }

    private fun roleMap(
        picks: List<DraftPick>,
        myChampion: String?,
        myRole: String?,
    ): Map<String, String> {
        val result = linkedMapOf<String, String>()
        for (pick in picks) {
            val role = pick.role ?: championsById[pick.championId]?.roles?.firstOrNull() ?: continue
            result.putIfAbsent(role, pick.championId)
        }
        if (myChampion != null && myRole != null) result.putIfAbsent(myRole, myChampion)
        return result
    }

    private fun metaFor(championId: String, role: String): Double {
        val sample = stats?.championStats(championId)
        if (sample != null) {
            val adjusted = SmoothedWinRate.adjust(
                sample.winRate,
                sample.games,
                config.smoothing.basePrior,
                config.smoothing.baseK,
            )
            return adjusted - 0.5
        }
        val tier = tierFor(championId, role) ?: return 0.0
        return config.curated.tierValues[tier] ?: 0.0
    }

    private fun tierFor(championId: String, role: String): String? =
        snapshot.tiers[role]?.tiers?.entries?.firstOrNull { championId in it.value }?.key

    private fun curatedRating(championId: String, opponentId: String, role: String): Int? =
        snapshot.matchups["$role:$championId"]
            ?.vs
            ?.firstOrNull { it.id == opponentId }
            ?.rating

    private fun synergyDelta(championId: String, allyId: String, role: String): Double {
        val rating = snapshot.matchups["$role:$championId"]
            ?.synergy
            ?.firstOrNull { it.id == allyId }
            ?.rating
            ?: return 0.0
        return rating * config.curated.matchupDeltaPerRating
    }

    private fun matchupDelta(championId: String, opponentId: String, role: String): Double {
        val rating = curatedRating(championId, opponentId, role)
        val curated = rating?.times(config.curated.matchupDeltaPerRating)
        val numeric = numericMatchupDelta(championId, opponentId)
        return when {
            curated != null && numeric != null ->
                (1.0 - config.curated.numericWeight) * curated + config.curated.numericWeight * numeric

            curated != null -> curated
            numeric != null -> numeric
            else -> 0.0
        }
    }

    private fun numericMatchupDelta(championId: String, opponentId: String): Double? {
        val provider = stats ?: return null
        val matchup: MatchupStats = provider.matchupStats(championId, opponentId) ?: return null
        val base: ChampionStats? = provider.championStats(championId)
        val baseAdjusted = if (base == null) {
            config.smoothing.basePrior
        } else {
            SmoothedWinRate.adjust(
                base.winRate,
                base.games,
                config.smoothing.basePrior,
                config.smoothing.baseK,
            )
        }
        val adjusted = SmoothedWinRate.adjust(
            matchup.winRate,
            matchup.games,
            baseAdjusted,
            config.smoothing.matchupK,
        )
        return adjusted - baseAdjusted
    }
}
