package io.github.riftsense.core.engine

import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.MatchupStats

interface StatsProvider {
    fun championStats(championId: String): ChampionStats?

    fun matchupStats(championId: String, opponentId: String): MatchupStats?

    fun pickRate(championId: String): Double? = championStats(championId)?.pickRate

    fun banRate(championId: String): Double? = championStats(championId)?.banRate
}
