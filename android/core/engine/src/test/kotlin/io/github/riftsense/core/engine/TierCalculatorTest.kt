package io.github.riftsense.core.engine

import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.EngineConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TierCalculatorTest {
    private val config = EngineConfig()

    @Test
    fun tierScoreCombinesSmoothedWinRatePickAndBanRate() {
        val stats = ChampionStats(winRate = 0.55, games = 10_000, pickRate = 0.10, banRate = 0.05)
        val adjusted = SmoothedWinRate.adjust(0.55, 10_000, 0.50, 500.0)
        val expected = (adjusted - 0.5) * 100 +
            0.3 * kotlin.math.sqrt(0.10 * 100) +
            0.2 * kotlin.math.sqrt(0.05 * 100)
        assertEquals(expected, TierCalculator.score(stats, config), 0.0001)
    }

    @Test
    fun missingPickAndBanRatesContributeZero() {
        val stats = ChampionStats(winRate = 0.55, games = 10_000)
        val adjusted = SmoothedWinRate.adjust(0.55, 10_000, 0.50, 500.0)
        assertEquals((adjusted - 0.5) * 100, TierCalculator.score(stats, config), 0.0001)
    }

    @Test
    fun percentileAssignmentCoversTheWholeRole() {
        val champions = (1..100).map { index ->
            "c$index" to ChampionStats(
                winRate = 0.40 + index * 0.0015,
                games = 5_000,
                pickRate = 0.01 + index * 0.001,
                banRate = 0.005 + index * 0.0005,
            )
        }
        val tiers = TierCalculator.assign(champions, config)
        assertEquals(100, tiers.size)
        assertEquals(5, tiers.values.count { it == "S+" })
        assertEquals(10, tiers.values.count { it == "S" })
        assertEquals(20, tiers.values.count { it == "A" })
        assertEquals(30, tiers.values.count { it == "B" })
        assertEquals(20, tiers.values.count { it == "C" })
        assertEquals(15, tiers.values.count { it == "D" })
        assertTrue(tiers.getValue("c100") in setOf("S+", "S"))
        assertTrue(tiers.getValue("c1") in setOf("C", "D"))
    }

    @Test
    fun emptyRoleReturnsEmptyTiers() {
        assertTrue(TierCalculator.assign(emptyList(), config).isEmpty())
    }
}
