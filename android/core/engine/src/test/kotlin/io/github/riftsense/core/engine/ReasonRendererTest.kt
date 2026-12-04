package io.github.riftsense.core.engine

import org.junit.Assert.assertTrue
import org.junit.Test

class ReasonRendererTest {
    private val names = mapOf("yasuo" to "Yasuo", "leona" to "Leona")

    @Test
    fun laneReasonsRenderBothDirections() {
        val good = ReasonRenderer.render(
            DraftReason(ReasonCode.LaneGood, enemyId = "yasuo", value = 0.04),
            "en",
        ) { names[it] ?: it }
        val bad = ReasonRenderer.render(
            DraftReason(ReasonCode.LaneBad, enemyId = "yasuo", value = -0.03),
            "en",
        ) { names[it] ?: it }
        assertTrue(good.contains("Strong vs Yasuo"))
        assertTrue(good.contains("4.0%"))
        assertTrue(bad.contains("Tough vs Yasuo"))
        assertTrue(bad.contains("-3.0%"))
    }

    @Test
    fun teamReasonsRender() {
        assertTrue(
            ReasonRenderer.render(DraftReason(ReasonCode.TeamGood, value = 0.02), "en")
                .contains("Good into their team"),
        )
        assertTrue(
            ReasonRenderer.render(DraftReason(ReasonCode.TeamBad, value = -0.02), "en")
                .contains("Tough team matchup"),
        )
    }

    @Test
    fun synergyAndCompReasonsRender() {
        assertTrue(
            ReasonRenderer.render(DraftReason(ReasonCode.Synergy, allyId = "leona"), "en") { names[it] ?: it }
                .contains("Synergy with Leona"),
        )
        val codes = listOf(
            ReasonCode.FillsFrontline,
            ReasonCode.FillsMagicDamage,
            ReasonCode.FillsPhysicalDamage,
            ReasonCode.MissingEngage,
            ReasonCode.LowCc,
        )
        for (code in codes) {
            val english = ReasonRenderer.render(DraftReason(code), "en")
            val arabic = ReasonRenderer.render(DraftReason(code), "ar")
            assertTrue(english.isNotBlank())
            assertTrue(arabic.isNotBlank())
        }
    }

    @Test
    fun metaAndPoolReasonsRender() {
        assertTrue(
            ReasonRenderer.render(
                DraftReason(ReasonCode.MetaStrong, tier = "S+"),
                "en",
            ).contains("Tier S+"),
        )
        assertTrue(
            ReasonRenderer.render(
                DraftReason(ReasonCode.MetaStrong, tier = "S+"),
                "ar",
            ).contains("S+"),
        )
        assertTrue(
            ReasonRenderer.render(DraftReason(ReasonCode.MetaWeak), "en").contains("Below-average"),
        )
        assertTrue(
            ReasonRenderer.render(DraftReason(ReasonCode.Pool), "en").contains("champion pool"),
        )
        assertTrue(
            ReasonRenderer.render(DraftReason(ReasonCode.Pool), "ar").isNotBlank(),
        )
    }
}
