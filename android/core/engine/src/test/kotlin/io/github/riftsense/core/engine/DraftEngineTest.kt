package io.github.riftsense.core.engine

import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.MatchupStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class DraftEngineTest {
    private val snapshot = EngineFixtures.baseSnapshot()
    private val engine = DraftEngine(snapshot)

    @Test
    fun bannedPickedAndWrongRoleChampionsAreNeverRecommended() {
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                allies = listOf(DraftPick("garen", "baron")),
                enemies = listOf(DraftPick("yasuo", "mid")),
                bans = setOf("lux"),
            ),
        )
        val ids = analysis.recommendations.map { it.championId }
        assertFalse("yasuo" in ids)
        assertFalse("garen" in ids)
        assertFalse("lux" in ids)
        assertTrue("ahri" in ids)
        assertTrue("vex" in ids)
    }

    @Test
    fun favorableLaneMatchupRaisesAhriAboveLux() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        val lux = analysis.recommendations.first { it.championId == "lux" }
        assertTrue(ahri.breakdown.lane > 0)
        assertTrue(lux.breakdown.lane < 0)
        assertTrue(ahri.score > lux.score)
    }

    @Test
    fun teamMatchupAveragesOnlyKnownEnemies() {
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid"), DraftPick("lux", "mid")),
            ),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        assertEquals(0.02, ahri.breakdown.team, 0.0001)
    }

    @Test
    fun allySynergyIsConvertedToDelta() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", allies = listOf(DraftPick("leona", "support"))),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        assertTrue(ahri.breakdown.synergy > 0)
    }

    @Test
    fun compFitRewardsMagicDamageIntoOneSidedPhysicalTeam() {
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                allies = listOf(DraftPick("garen", "baron"), DraftPick("jinx", "dragon")),
            ),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        assertTrue(ahri.breakdown.compFit > 0)
    }

    @Test
    fun championPoolBonusRaisesTheSameCandidate() {
        val withoutPool = engine.analyze(DraftState(myRole = "mid"))
            .recommendations.first { it.championId == "ahri" }
        val withPool = engine.analyze(
            DraftState(myRole = "mid", championPool = setOf("ahri")),
        ).recommendations.first { it.championId == "ahri" }
        assertEquals(0.01, withPool.breakdown.raw - withoutPool.breakdown.raw, 0.0001)
        assertTrue(withPool.score >= withoutPool.score)
    }

    @Test
    fun recommendationsAreCappedAtFiveAndScoresStayInRange() {
        val champions = EngineFixtures.defaultChampions() + (1..8).map {
            EngineFixtures.champion("extra$it", roles = listOf("mid"))
        }
        val analysis = DraftEngine(EngineFixtures.baseSnapshot(champions))
            .analyze(DraftState(myRole = "mid"))
        assertEquals(5, analysis.recommendations.size)
        assertTrue(analysis.recommendations.zipWithNext().all { (a, b) -> a.score >= b.score })
        assertTrue(analysis.recommendations.all { it.score in 0..100 })
    }

    @Test
    fun missingMatchupIsNeutral() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("vex", "mid"))),
        )
        val lux = analysis.recommendations.first { it.championId == "lux" }
        assertEquals(0.0, lux.breakdown.lane, 0.0)
    }

    @Test
    fun numericStatsBlendWithCuratedMatchups() {
        val stats = EngineFixtures.FakeStats(
            championStats = mapOf("ahri" to ChampionStats(0.55, 10_000)),
            matchups = mapOf(("ahri" to "yasuo") to MatchupStats(0.60, 1_000)),
        )
        val engine = DraftEngine(snapshot, stats)
        val ahri = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        ).recommendations.first { it.championId == "ahri" }

        val base = SmoothedWinRate.adjust(0.55, 10_000, 0.50, 500.0)
        val matchup = SmoothedWinRate.adjust(0.60, 1_000, base, 200.0)
        val numeric = matchup - base
        val expected = 0.6 * 0.04 + 0.4 * numeric
        assertEquals(expected * 2.0, ahri.breakdown.lane, 0.0001)
    }

    @Test
    fun countersOnlyIncludePositiveLaneMatchups() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        )
        assertTrue(analysis.counters.isNotEmpty())
        assertTrue(analysis.counters.all { it.delta > 0 })
        assertTrue(analysis.counters.any { it.championId == "ahri" })
        assertFalse(analysis.counters.any { it.championId == "lux" })
    }

    @Test
    fun countersExcludeBansAndPicks() {
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid")),
                bans = setOf("ahri"),
            ),
        )
        assertFalse(analysis.counters.any { it.championId == "ahri" })
    }

    @Test
    fun estimateStaysInsideDisplayClamp() {
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                allies = listOf(DraftPick("leona", "support"), DraftPick("garen", "baron")),
                enemies = listOf(DraftPick("yasuo", "mid"), DraftPick("jinx", "dragon")),
            ),
        )
        assertTrue(analysis.estimate.value in 0.35..0.65)
    }

    @Test
    fun partialDraftStillProducesRecommendations() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo"))),
        )
        assertTrue(analysis.recommendations.isNotEmpty())
        assertTrue(analysis.estimate.value in 0.35..0.65)
    }

    @Test
    fun reasonsChooseLargestPositiveComponents() {
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid")),
                allies = listOf(DraftPick("leona", "support")),
                championPool = setOf("ahri"),
            ),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        assertTrue(ahri.reasons.size in 2..3)
        assertTrue(ahri.reasons.any { it.code == ReasonCode.LaneGood })
        assertTrue(ahri.reasons.any { it.code == ReasonCode.Synergy })
        assertTrue(ahri.reasons.any { it.code == ReasonCode.MetaStrong })
    }

    @Test
    fun poolReasonAppearsWhenItIsOneOfTheLargestPositives() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", championPool = setOf("ahri")),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        assertTrue(ahri.reasons.any { it.code == ReasonCode.Pool })
    }

    @Test
    fun reasonRendererLocalizesEnglishAndArabic() {
        val reason = DraftReason(ReasonCode.LaneGood, enemyId = "yasuo", value = 0.04)
        val english = ReasonRenderer.render(reason, "en") { "Yasuo" }
        val arabic = ReasonRenderer.render(reason, "ar") { "ياسو" }
        assertTrue(english.contains("Yasuo"))
        assertTrue(english.contains("4.0%"))
        assertTrue(arabic.contains("ياسو"))
        assertTrue(arabic.contains("4.0%"))
    }

    @Test
    fun tierMetaIsUsedWhenNumericStatsAreMissing() {
        val analysis = engine.analyze(DraftState(myRole = "mid"))
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        val lux = analysis.recommendations.first { it.championId == "lux" }
        assertEquals(0.05, ahri.breakdown.meta, 0.0001)
        assertEquals(0.0, lux.breakdown.meta, 0.0001)
    }

    @Test
    fun unknownEnemyRoleIsInferredFromChampionRoles() {
        val analysis = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo"))),
        )
        val ahri = analysis.recommendations.first { it.championId == "ahri" }
        assertTrue(abs(ahri.breakdown.lane) > 0)
    }

    @Test
    fun myChampionParticipatesInCompReportAndEstimate() {
        val withoutMe = engine.analyze(
            DraftState(myRole = "mid", enemies = listOf(DraftPick("yasuo", "mid"))),
        )
        val withMe = engine.analyze(
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid")),
                myChampion = "ahri",
            ),
        )
        assertEquals(0.0, withoutMe.allyComp.profile.frontline, 0.0001)
        assertTrue(withMe.estimate.value != withoutMe.estimate.value)
    }

    @Test
    fun emptyDraftHasBalancedEstimateAndNoCounters() {
        val analysis = engine.analyze(DraftState(myRole = "mid"))
        assertEquals(0.5, analysis.estimate.value, 0.0001)
        assertTrue(analysis.counters.isEmpty())
        assertTrue(analysis.allyComp.warnings.isEmpty())
    }
}
