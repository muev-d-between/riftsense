package io.github.riftsense.feature.overlay

import io.github.riftsense.core.model.Champion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveScanParserTest {
    private val champions = listOf(
        champion("nasus", "Nasus"),
        champion("graves", "Graves"),
        champion("brand", "Brand"),
        champion("miss-fortune", "Miss Fortune", aliases = listOf("mf")),
        champion("sona", "Sona"),
        champion("kennen", "Kennen"),
        champion("dr-mundo", "Dr. Mundo"),
        champion("lissandra", "Lissandra"),
        champion("caitlyn", "Caitlyn"),
        champion("blitzcrank", "Blitzcrank", aliases = listOf("blitz")),
    )

    @Test
    fun parsesAllTenNamesByColumns() {
        val lines = listOf(
            line("Player 6 (AI)", 40, 300, 280, 330),
            line("Nasus", 300, 300, 420, 340),
            line("Player 9 (AI)", 40, 600, 280, 630),
            line("Graves", 300, 600, 440, 640),
            line("Player 5 (AI)", 40, 900, 280, 930),
            line("Brand", 300, 900, 420, 940),
            line("Player 7 (AI)", 40, 1200, 280, 1230),
            line("Miss Fortune", 300, 1200, 520, 1240),
            line("Player 8 (AI)", 40, 1500, 280, 1530),
            line("Sona", 300, 1500, 420, 1540),
            line("Player 1 (AI)", 700, 300, 940, 330),
            line("Kennen", 960, 300, 1080, 340),
            line("Player 4 (AI)", 700, 600, 940, 630),
            line("RAIJIN", 960, 600, 1060, 630),
            line("Dr. Mundo", 960, 660, 1120, 700),
            line("Lissandra", 960, 900, 1120, 940),
            line("Player 2 (AI)", 700, 1200, 940, 1230),
            line("Caitlyn", 960, 1200, 1100, 1240),
            line("Player 3 (AI)", 700, 1500, 940, 1530),
            line("Blitzcrank", 960, 1500, 1140, 1540),
        )
        val result = parseLiveScan(lines, champions, contentWidth = 1300)
        assertEquals(
            listOf("nasus", "graves", "brand", "miss-fortune", "sona"),
            result.allies,
        )
        assertEquals(
            listOf("kennen", "dr-mundo", "lissandra", "caitlyn", "blitzcrank"),
            result.enemies,
        )
        assertEquals(10, result.detectedCount)
    }

    @Test
    fun mapsByRoleLabelsAndDetectsYou() {
        val lines = listOf(
            line("Baron", 90, 300, 190, 340),
            line("Jungle", 90, 600, 200, 640),
            line("Mid", 90, 900, 150, 940),
            line("Dragon", 90, 1200, 220, 1240),
            line("Support", 90, 1500, 230, 1540),
            line("Brand", 300, 900, 420, 940),
            line("Sona", 300, 1500, 420, 1540),
            line("Nasus", 300, 300, 420, 340),
            line("Graves", 300, 600, 440, 640),
            line("Miss Fortune", 300, 1200, 520, 1240),
            line("You", 300, 930, 380, 960),
            line("Baron", 700, 300, 800, 340),
            line("Jungle", 700, 600, 810, 640),
            line("Mid", 700, 900, 760, 940),
            line("Dragon", 700, 1200, 830, 1240),
            line("Support", 700, 1500, 840, 1540),
            line("Lissandra", 960, 900, 1120, 940),
            line("Blitzcrank", 960, 1500, 1140, 1540),
            line("Kennen", 960, 300, 1080, 340),
            line("Dr. Mundo", 960, 600, 1120, 640),
            line("Caitlyn", 960, 1200, 1100, 1240),
        )
        val result = parseLiveScan(lines, champions, contentWidth = 1300)
        assertEquals(
            listOf("nasus", "graves", "brand", "miss-fortune", "sona"),
            result.allies,
        )
        assertEquals(
            listOf("kennen", "dr-mundo", "lissandra", "caitlyn", "blitzcrank"),
            result.enemies,
        )
        assertEquals("mid", result.myRole)
    }

    @Test
    fun matchesAliasesAndIgnoresPlayerNames() {
        val result = parseLiveScan(
            listOf(
                line("Player 6", 10, 10, 100, 30),
                line("MF", 20, 40, 60, 60),
                line("RAIJIN", 20, 80, 100, 100),
                line("Blitz", 20, 120, 80, 140),
            ),
            champions,
            contentWidth = 600,
        )
        assertEquals("miss-fortune", result.allies[0])
        assertEquals("blitzcrank", result.allies[1])
        assertNull(result.allies[2])
    }

    @Test
    fun fallsBackToOcrOrderWhenOnlyOneColumnIsFound() {
        val result = parseLiveScan(
            listOf(
                line("Nasus", 20, 10, 100, 30),
                line("Graves", 20, 40, 100, 60),
                line("Brand", 20, 70, 100, 90),
                line("Sona", 20, 100, 100, 120),
                line("Kennen", 20, 130, 100, 150),
                line("Lissandra", 20, 160, 100, 180),
            ),
            champions,
            contentWidth = 600,
        )
        assertEquals(listOf("nasus", "graves", "brand", "sona", "kennen"), result.allies)
        assertEquals("lissandra", result.enemies[0])
    }

    private fun champion(
        id: String,
        name: String,
        aliases: List<String> = emptyList(),
    ) = Champion(
        id = id,
        name = name,
        arabicName = name,
        aliases = aliases,
    )

    private fun line(text: String, left: Int, top: Int, right: Int, bottom: Int) =
        ScanLine(text, left, top, right, bottom)
}
