package io.github.riftsense.core.engine

import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.EngineConfig

object TeamComposition {
    fun profile(champions: List<Champion>, config: EngineConfig): TeamProfile {
        if (champions.isEmpty()) return TeamProfile(apShare = 0.5)
        var apPoints = 0.0
        var frontline = 0.0
        var engage = 0.0
        var cc = 0.0
        var peel = 0.0
        var waveclear = 0.0
        for (champion in champions) {
            val tags = champion.tags
            apPoints += when (tags?.damage) {
                "AP" -> 1.0
                "AD" -> 0.0
                else -> 0.5
            }
            frontline += tags?.frontline ?: 0
            engage += tags?.engage ?: 0
            cc += tags?.cc ?: 0
            peel += tags?.peel ?: 0
            waveclear += tags?.waveclear ?: 0
        }
        return TeamProfile(
            championCount = champions.size,
            apShare = apPoints / champions.size,
            frontline = frontline,
            engage = engage,
            cc = cc,
            peel = peel,
            waveclear = waveclear,
        )
    }

    fun report(champions: List<Champion>, config: EngineConfig): TeamCompReport {
        val profile = profile(champions, config)
        if (champions.isEmpty()) return TeamCompReport(profile, emptyList())
        val warnings = buildList {
            if (profile.apShare <= 0.2) add(CompWarning.FullAd)
            if (profile.apShare >= 0.8) add(CompWarning.FullAp)
            if (profile.frontline < config.composition.frontlineLackBelow) add(CompWarning.NoFrontline)
            if (profile.engage < 1.0) add(CompWarning.NoEngage)
            if (profile.cc < config.composition.lowCcBelow) add(CompWarning.LowCc)
        }
        return TeamCompReport(profile, warnings)
    }

    fun fitScore(candidate: Champion, existing: List<Champion>, config: EngineConfig): Double {
        val base = profile(existing, config)
        val tags = candidate.tags
        val candidateDamage = tags?.damage
        val candidateFrontline = tags?.frontline ?: 0
        val candidateEngage = tags?.engage ?: 0
        val candidateCc = tags?.cc ?: 0
        var score = 0.0

        if (base.frontline < config.composition.frontlineLackBelow && candidateFrontline >= 2) {
            score += config.composition.frontlineFix
        }
        val oneSidedAd = existing.isNotEmpty() && base.apShare <= 0.2
        val oneSidedAp = existing.isNotEmpty() && base.apShare >= 0.8
        if (oneSidedAd && candidateDamage == "AP") score += config.composition.damageFix
        if (oneSidedAp && candidateDamage == "AD") score += config.composition.damageFix
        if (base.engage < 1.0 && candidateEngage >= 2) score += config.composition.engageFix
        if (base.cc < config.composition.lowCcBelow && candidateCc >= 2) score += config.composition.ccFix

        val hasNoGaps = base.frontline >= config.composition.frontlineLackBelow &&
            base.engage >= 1.0 &&
            base.cc >= config.composition.lowCcBelow
        if (hasNoGaps && candidateDamage != null) {
            if (oneSidedAd && candidateDamage == "AD") score -= config.composition.worsenPenalty
            if (oneSidedAp && candidateDamage == "AP") score -= config.composition.worsenPenalty
        }
        return score.coerceIn(-1.0, 1.0)
    }

    fun teamFit(team: List<Champion>, config: EngineConfig): Double {
        if (team.isEmpty()) return 0.0
        val profile = profile(team, config)
        var score = 0.0
        if (profile.frontline >= config.composition.frontlineLackBelow) {
            score += config.composition.frontlineFix
        }
        if (profile.apShare > 0.2 && profile.apShare < 0.8) {
            score += config.composition.damageFix
        }
        if (profile.engage >= 2.0) score += config.composition.engageFix
        if (profile.cc >= config.composition.lowCcBelow) score += config.composition.ccFix
        return score.coerceIn(-1.0, 1.0)
    }
}
