package io.github.riftsense.core.engine

import io.github.riftsense.core.model.BuildRule
import io.github.riftsense.core.model.BuildRules
import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.MatchupStats
import io.github.riftsense.core.model.RuleAction
import io.github.riftsense.core.model.RuleCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoldenScenariosTest {
    private val snapshot = EngineFixtures.baseSnapshot()
    private val engine = DraftEngine(snapshot)
    private val apChampion = snapshot.champions.champions.first { it.id == "ahri" }

    @Test
    fun goldenEmptyDraft() {
        val analysis = engine.analyze(DraftState(myRole = "mid"))
        assertTrue(analysis.recommendations.isNotEmpty())
        assertEquals(0.5, analysis.estimate.value, 0.0001)
    }

    @Test
    fun goldenBanRemovesCandidate() {
        val analysis = engine.analyze(DraftState(myRole = "mid", bans = setOf("lux")))
        assertFalse(analysis.recommendations.any { it.championId == "lux" })
    }

    @Test
    fun goldenAllyPickIsUnavailable() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", allies = listOf(DraftPick("lux", "support"))),
        )
        assertFalse(analysis.recommendations.any { it.championId == "lux" })
    }

    @Test
    fun goldenEnemyPickIsUnavailable() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        )
        assertFalse(analysis.recommendations.any { it.championId == "yasuo" })
    }

    @Test
    fun goldenOnlyRoleCandidates() {
        val analysis = engine.analyze(DraftState(myRole = "mid"))
        assertTrue(analysis.recommendations.all { it.role == "mid" })
    }

    @Test
    fun goldenLaneAdvantage() {
        val ahri = recommendation("ahri", DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))))
        assertTrue(ahri.breakdown.lane > 0)
    }

    @Test
    fun goldenLaneDisadvantage() {
        val lux = recommendation("lux", DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))))
        assertTrue(lux.breakdown.lane < 0)
    }

    @Test
    fun goldenTeamAverage() {
        val ahri = recommendation(
            "ahri",
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid"), DraftPick("lux", "mid")),
            ),
        )
        assertEquals(0.02, ahri.breakdown.team, 0.0001)
    }

    @Test
    fun goldenSynergy() {
        val ahri = recommendation(
            "ahri",
            DraftState(myRole = "mid", allies = listOf(DraftPick("leona", "support"))),
        )
        assertTrue(ahri.breakdown.synergy > 0)
    }

    @Test
    fun goldenPoolBonus() {
        val base = recommendation("ahri", DraftState(myRole = "mid"))
        val pooled = recommendation("ahri", DraftState(myRole = "mid", championPool = setOf("ahri")))
        assertEquals(0.01, pooled.breakdown.raw - base.breakdown.raw, 0.0001)
    }

    @Test
    fun goldenCompFitMagicDamage() {
        val ahri = recommendation(
            "ahri",
            DraftState(
                myRole = "mid",
                allies = listOf(DraftPick("garen", "baron"), DraftPick("jinx", "dragon")),
            ),
        )
        assertTrue(ahri.breakdown.compFit > 0)
        assertTrue(ahri.reasons.any { it.code == ReasonCode.FillsMagicDamage })
    }

    @Test
    fun goldenCompFitFrontline() {
        val sion = EngineFixtures.champion(
            "sion",
            roles = listOf("mid"),
            classes = listOf("tank"),
            damage = "AD",
            frontline = 3,
            engage = 2,
            cc = 2,
        )
        val custom = DraftEngine(EngineFixtures.baseSnapshot(EngineFixtures.defaultChampions() + sion))
        val pick = custom.analyze(
            DraftState(myRole = "mid", allies = listOf(DraftPick("jinx", "dragon"))),
        ).recommendations.first { it.championId == "sion" }
        assertTrue(pick.reasons.any { it.code == ReasonCode.FillsFrontline })
    }

    @Test
    fun goldenTopFive() {
        val champions = EngineFixtures.defaultChampions() + (1..8).map {
            EngineFixtures.champion("extra$it", roles = listOf("mid"))
        }
        val analysis = DraftEngine(EngineFixtures.baseSnapshot(champions))
            .analyze(DraftState(myRole = "mid"))
        assertEquals(5, analysis.recommendations.size)
    }

    @Test
    fun goldenScoreRange() {
        val analysis = engine.analyze(DraftState(myRole = "mid"))
        assertTrue(analysis.recommendations.all { it.score in 0..100 })
    }

    @Test
    fun goldenCountersArePositive() {
        val counters = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        ).counters
        assertTrue(counters.isNotEmpty())
        assertTrue(counters.all { it.delta > 0 })
    }

    @Test
    fun goldenCountersRespectBans() {
        val counters = engine.analyze(
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid")),
                bans = setOf("ahri"),
            ),
        ).counters
        assertFalse(counters.any { it.championId == "ahri" })
    }

    @Test
    fun goldenEstimateClamp() {
        val estimate = engine.analyze(
            DraftState(
                myRole = "mid",
                allies = listOf(DraftPick("leona", "support"), DraftPick("garen", "baron")),
                enemies = listOf(DraftPick("yasuo", "mid"), DraftPick("jinx", "dragon")),
            ),
        ).estimate
        assertTrue(estimate.value in 0.35..0.65)
    }

    @Test
    fun goldenPartialDraft() {
        val analysis = engine.analyze(DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo"))))
        assertTrue(analysis.recommendations.isNotEmpty())
        assertTrue(analysis.estimate.value in 0.35..0.65)
    }

    @Test
    fun goldenUnknownEnemyRoleIsInferred() {
        val ahri = recommendation("ahri", DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo"))))
        assertTrue(ahri.breakdown.lane != 0.0)
    }

    @Test
    fun goldenMyChampionChangesEstimate() {
        val without = engine.analyze(DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))))
        val with = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid")), myChampion = "ahri"),
        )
        assertTrue(with.estimate.value != without.estimate.value)
    }

    @Test
    fun goldenTierMeta() {
        val ahri = recommendation("ahri", DraftState(myRole = "mid"))
        assertEquals(0.05, ahri.breakdown.meta, 0.0001)
    }

    @Test
    fun goldenNumericBlend() {
        val stats = EngineFixtures.FakeStats(
            championStats = mapOf("ahri" to ChampionStats(0.55, 10_000)),
            matchups = mapOf(("ahri" to "yasuo") to MatchupStats(0.60, 1_000)),
        )
        val pick = DraftEngine(snapshot, stats).analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        ).recommendations.first { it.championId == "ahri" }
        val base = SmoothedWinRate.adjust(0.55, 10_000, 0.50, 500.0)
        val matchup = SmoothedWinRate.adjust(0.60, 1_000, base, 200.0)
        assertEquals(2.0 * (0.6 * 0.04 + 0.4 * (matchup - base)), pick.breakdown.lane, 0.0001)
    }

    @Test
    fun goldenLaneReason() {
        val ahri = recommendation("ahri", DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))))
        assertTrue(ahri.reasons.any { it.code == ReasonCode.LaneGood })
    }

    @Test
    fun goldenSynergyReason() {
        val ahri = recommendation(
            "ahri",
            DraftState(myRole = "mid", allies = listOf(DraftPick("leona", "support"))),
        )
        assertTrue(ahri.reasons.any { it.code == ReasonCode.Synergy })
    }

    @Test
    fun goldenPoolReason() {
        val ahri = recommendation("ahri", DraftState(myRole = "mid", championPool = setOf("ahri")))
        assertTrue(ahri.reasons.any { it.code == ReasonCode.Pool })
    }

    @Test
    fun goldenArabicReason() {
        val text = ReasonRenderer.render(
            DraftReason(ReasonCode.LaneGood, enemyId = "yasuo", value = 0.04),
            "ar",
        ) { "ياسو" }
        assertTrue(text.contains("ياسو"))
        assertTrue(text.contains("4.0%"))
    }

    @Test
    fun goldenAdaptiveMagicRule() {
        val rules = BuildRules(
            rules = listOf(
                BuildRule(
                    id = "mr",
                    condition = RuleCondition(enemyMagicShareGte = 0.6),
                    action = RuleAction(slot = "situational", add = listOf("spirit-visage")),
                    reason = LocalizedName("MR", "مقاومة سحرية"),
                ),
            ),
        )
        val result = AdaptiveBuildEngine(snapshot, rules)
            .adapt(EngineFixtures.build("ahri", "mid", "ludens-echo"), apChampion, listOf(apEnemy("e1"), apEnemy("e2")))
        assertTrue("spirit-visage" in result.build.items.situational)
    }

    @Test
    fun goldenAdaptiveHealingRule() {
        val rules = BuildRules(
            rules = listOf(
                BuildRule(
                    id = "heal",
                    condition = RuleCondition(enemyHealingChampionsGte = 2, myDamage = "AP"),
                    action = RuleAction(slot = "situational", add = listOf("morellonomicon")),
                    reason = LocalizedName("Heal", "شفاء"),
                ),
            ),
        )
        val result = AdaptiveBuildEngine(snapshot, rules)
            .adapt(EngineFixtures.build("ahri", "mid", "ludens-echo"), apChampion, listOf(healingEnemy("e1"), healingEnemy("e2")))
        assertTrue("morellonomicon" in result.build.items.situational)
    }

    @Test
    fun goldenAdaptiveNoMatch() {
        val rules = BuildRules(
            rules = listOf(
                BuildRule(
                    id = "mr",
                    condition = RuleCondition(enemyMagicShareGte = 0.6),
                    action = RuleAction(slot = "situational", add = listOf("spirit-visage")),
                    reason = LocalizedName("MR", "مقاومة سحرية"),
                ),
            ),
        )
        val base = EngineFixtures.build("ahri", "mid", "ludens-echo")
        val result = AdaptiveBuildEngine(snapshot, rules).adapt(base, apChampion, listOf(adEnemy("e1")))
        assertEquals(base, result.build)
    }

    @Test
    fun goldenAdaptiveTankPenetration() {
        val rules = BuildRules(
            rules = listOf(
                BuildRule(
                    id = "tank",
                    condition = RuleCondition(enemyTanksGte = 2, myDamage = "AP"),
                    action = RuleAction(slot = "situational", add = listOf("void-staff")),
                    reason = LocalizedName("Tank", "دبابة"),
                ),
            ),
        )
        val result = AdaptiveBuildEngine(snapshot, rules)
            .adapt(EngineFixtures.build("ahri", "mid", "ludens-echo"), apChampion, listOf(tankEnemy("e1"), tankEnemy("e2")))
        assertTrue("void-staff" in result.build.items.situational)
    }

    @Test
    fun goldenAdaptiveCritRule() {
        val rules = BuildRules(
            rules = listOf(
                BuildRule(
                    id = "crit",
                    condition = RuleCondition(enemyCritChampionsGte = 2),
                    action = RuleAction(slot = "situational", add = listOf("randuins-omen")),
                    reason = LocalizedName("Crit", "حرج"),
                ),
            ),
        )
        val result = AdaptiveBuildEngine(snapshot, rules)
            .adapt(EngineFixtures.build("ahri", "mid", "ludens-echo"), apChampion, listOf(critEnemy("e1"), critEnemy("e2")))
        assertTrue("randuins-omen" in result.build.items.situational)
    }

    @Test
    fun goldenTierPercentiles() {
        val champions = (1..100).map { index ->
            "c$index" to ChampionStats(0.40 + index * 0.0015, 5_000)
        }
        assertEquals(100, TierCalculator.assign(champions, snapshot.engineConfig).size)
    }

    @Test
    fun goldenSmoothedPrior() {
        assertEquals(0.50, SmoothedWinRate.adjust(0.70, 0, 0.50, 500.0), 0.0)
    }

    private fun recommendation(championId: String, state: DraftState) =
        engine.analyze(state).recommendations.first { it.championId == championId }

    private fun apEnemy(id: String) = EngineFixtures.champion(id, damage = "AP")

    private fun adEnemy(id: String) = EngineFixtures.champion(id, damage = "AD")

    private fun healingEnemy(id: String) = EngineFixtures.champion(id, damage = "AP", healing = 2)

    private fun tankEnemy(id: String) = EngineFixtures.champion(id, damage = "AD", frontline = 3, tankiness = 3)

    private fun critEnemy(id: String) = EngineFixtures.champion(id, classes = listOf("marksman"), damage = "AD")
}
