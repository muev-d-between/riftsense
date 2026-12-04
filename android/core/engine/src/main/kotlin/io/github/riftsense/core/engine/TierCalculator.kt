package io.github.riftsense.core.engine

import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.EngineConfig
import kotlin.math.roundToInt
import kotlin.math.sqrt

object TierCalculator {
    private val ORDER = listOf("S+", "S", "A", "B", "C", "D")

    fun score(stats: ChampionStats, config: EngineConfig): Double {
        val adjusted = SmoothedWinRate.adjust(
            stats.winRate,
            stats.games,
            config.smoothing.basePrior,
            config.smoothing.baseK,
        )
        val pick = stats.pickRate?.coerceAtLeast(0.0) ?: 0.0
        val ban = stats.banRate?.coerceAtLeast(0.0) ?: 0.0
        return (adjusted - 0.5) * 100 +
            0.3 * sqrt(pick * 100) +
            0.2 * sqrt(ban * 100)
    }

    fun assign(
        champions: List<Pair<String, ChampionStats>>,
        config: EngineConfig,
    ): Map<String, String> {
        if (champions.isEmpty()) return emptyMap()
        val sorted = champions.sortedWith(
            compareByDescending<Pair<String, ChampionStats>> { score(it.second, config) }
                .thenBy { it.first },
        )
        val cutoffs = mutableMapOf<String, Double>()
        var cumulative = 0.0
        for (tier in ORDER.take(ORDER.size - 1)) {
            cumulative += config.tier.percentiles[tier] ?: 0.0
            cutoffs[tier] = cumulative
        }
        val total = sorted.size.toDouble()
        val counts = cutoffs.mapValues { (_, cutoff) -> (cutoff * total).roundToInt() }
        return sorted.mapIndexed { index, (id, _) ->
            val tier = ORDER.firstOrNull { label ->
                val boundary = counts[label] ?: return@firstOrNull false
                index < boundary
            } ?: "D"
            id to tier
        }.toMap()
    }
}
