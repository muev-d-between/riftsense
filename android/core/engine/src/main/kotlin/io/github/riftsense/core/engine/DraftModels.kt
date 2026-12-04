package io.github.riftsense.core.engine

import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.LocalizedName

data class DraftPick(
    val championId: String,
    val role: String? = null,
)

data class DraftState(
    val myRole: String,
    val allies: List<DraftPick> = emptyList(),
    val enemies: List<DraftPick> = emptyList(),
    val bans: Set<String> = emptySet(),
    val championPool: Set<String> = emptySet(),
    val myChampion: String? = null,
)

data class ScoreBreakdown(
    val meta: Double,
    val lane: Double,
    val team: Double,
    val synergy: Double,
    val compFit: Double,
    val pool: Double,
    val raw: Double,
)

data class DraftReason(
    val code: ReasonCode,
    val enemyId: String? = null,
    val allyId: String? = null,
    val value: Double? = null,
    val tier: String? = null,
)

enum class ReasonCode {
    LaneGood,
    LaneBad,
    TeamGood,
    TeamBad,
    Synergy,
    FillsFrontline,
    FillsMagicDamage,
    FillsPhysicalDamage,
    MissingEngage,
    LowCc,
    MetaStrong,
    MetaWeak,
    Pool,
}

data class PickRecommendation(
    val championId: String,
    val role: String,
    val score: Int,
    val breakdown: ScoreBreakdown,
    val reasons: List<DraftReason>,
)

data class CounterPick(
    val championId: String,
    val role: String,
    val delta: Double,
    val rating: Int?,
)

data class TeamProfile(
    val championCount: Int = 0,
    val apShare: Double = 0.0,
    val frontline: Double = 0.0,
    val engage: Double = 0.0,
    val cc: Double = 0.0,
    val peel: Double = 0.0,
    val waveclear: Double = 0.0,
)

enum class CompWarning {
    FullAd,
    FullAp,
    NoFrontline,
    NoEngage,
    LowCc,
}

data class TeamCompReport(
    val profile: TeamProfile,
    val warnings: List<CompWarning>,
)

data class DraftEstimate(
    val value: Double,
    val label: String = "Draft estimate, skill decides the game",
)

data class DraftAnalysis(
    val recommendations: List<PickRecommendation>,
    val counters: List<CounterPick>,
    val allyComp: TeamCompReport,
    val enemyComp: TeamCompReport,
    val estimate: DraftEstimate,
)

data class BuildAdjustment(
    val ruleId: String,
    val slot: String,
    val added: List<String>,
    val removed: List<String>,
    val reason: LocalizedName,
)

data class AdaptiveBuildResult(
    val base: Build,
    val build: Build,
    val adjustments: List<BuildAdjustment>,
)
