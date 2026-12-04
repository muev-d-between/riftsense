package io.github.riftsense.core.engine

object SmoothedWinRate {
    fun adjust(winRate: Double, games: Int, prior: Double, k: Double): Double {
        if (games <= 0) return prior
        val sample = games.coerceAtLeast(0).toDouble()
        return (winRate * sample + prior * k) / (sample + k)
    }
}
