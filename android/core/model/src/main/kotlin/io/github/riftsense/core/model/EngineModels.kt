package io.github.riftsense.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EngineWeights(
    val meta: Double = 1.0,
    val lane: Double = 2.0,
    val team: Double = 1.0,
    val synergy: Double = 0.7,
    val comp: Double = 1.0,
    val pool: Double = 1.0,
)

@Serializable
data class SmoothingConfig(
    val basePrior: Double = 0.50,
    val baseK: Double = 500.0,
    val matchupK: Double = 200.0,
)

@Serializable
data class CuratedConfig(
    val matchupDeltaPerRating: Double = 0.02,
    val tierValues: Map<String, Double> = mapOf(
        "S+" to 0.05,
        "S" to 0.03,
        "A" to 0.015,
        "B" to 0.0,
        "C" to -0.015,
        "D" to -0.03,
    ),
    val numericWeight: Double = 0.4,
)

@Serializable
data class ScoreConfig(
    val scale: Double = 40.0,
    val top: Int = 5,
)

@Serializable
data class CompositionConfig(
    val frontlineLackBelow: Double = 2.0,
    val oneSidedShare: Double = 0.8,
    val lowCcBelow: Double = 3.0,
    val frontlineFix: Double = 0.4,
    val damageFix: Double = 0.3,
    val engageFix: Double = 0.2,
    val ccFix: Double = 0.1,
    val worsenPenalty: Double = 0.3,
)

@Serializable
data class EstimateConfig(
    val scale: Double = 8.0,
    val clampLow: Double = 0.35,
    val clampHigh: Double = 0.65,
    val compWeight: Double = 0.5,
    val compScale: Double = 0.03,
)

@Serializable
data class TierConfig(
    val percentiles: Map<String, Double> = mapOf(
        "S+" to 0.05,
        "S" to 0.10,
        "A" to 0.20,
        "B" to 0.30,
        "C" to 0.20,
    ),
)

@Serializable
data class EngineConfig(
    val version: Int = 1,
    val weights: EngineWeights = EngineWeights(),
    val smoothing: SmoothingConfig = SmoothingConfig(),
    val curated: CuratedConfig = CuratedConfig(),
    val score: ScoreConfig = ScoreConfig(),
    val composition: CompositionConfig = CompositionConfig(),
    val estimate: EstimateConfig = EstimateConfig(),
    val tier: TierConfig = TierConfig(),
)

@Serializable
data class RuleCondition(
    val enemyMagicShareGte: Double? = null,
    val enemyPhysicalShareGte: Double? = null,
    val enemyHealingChampionsGte: Int? = null,
    val enemyTanksGte: Int? = null,
    val enemyCritChampionsGte: Int? = null,
    val enemyHeavyCcChampionsGte: Int? = null,
    val myDamage: String? = null,
)

@Serializable
data class RuleAction(
    val slot: String,
    val add: List<String> = emptyList(),
    val replace: List<String> = emptyList(),
)

@Serializable
data class BuildRule(
    val id: String,
    val priority: Int = 0,
    @SerialName("when") val condition: RuleCondition,
    val action: RuleAction,
    val reason: LocalizedName,
)

@Serializable
data class BuildRules(
    val version: Int = 1,
    val rules: List<BuildRule> = emptyList(),
)

@Serializable
data class ChampionStats(
    val winRate: Double,
    val games: Int,
    val pickRate: Double? = null,
    val banRate: Double? = null,
)

@Serializable
data class MatchupStats(
    val winRate: Double,
    val games: Int,
)
