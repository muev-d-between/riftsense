package io.github.riftsense.core.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class SmoothedWinRateTest {
    @Test
    fun smoothedWinRateUsesPriorAndSampleWeight() {
        assertEquals(
            (0.60 * 100 + 0.50 * 500) / 600.0,
            SmoothedWinRate.adjust(0.60, 100, prior = 0.50, k = 500.0),
            0.0000001,
        )
    }

    @Test
    fun zeroGamesReturnsPrior() {
        assertEquals(0.50, SmoothedWinRate.adjust(0.70, 0, prior = 0.50, k = 500.0), 0.0)
    }

    @Test
    fun largeSampleApproachesObservedWinRate() {
        val adjusted = SmoothedWinRate.adjust(0.60, 100_000, prior = 0.50, k = 500.0)
        assertEquals(0.60, adjusted, 0.001)
    }
}
