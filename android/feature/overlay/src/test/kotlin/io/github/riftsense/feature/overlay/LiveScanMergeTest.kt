package io.github.riftsense.feature.overlay

import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.DraftTarget
import org.junit.Assert.assertEquals
import org.junit.Test

class LiveScanMergeTest {
    private val update = LiveScanResult(
        allies = listOf("nasus", "graves", "brand", "miss-fortune", "sona"),
        enemies = listOf("kennen", "dr-mundo", "lissandra", "caitlyn", "blitzcrank"),
    )

    @Test
    fun fillsEmptySlotsFromScan() {
        val merged = mergeLiveScan(DraftBoard(), update, emptySet())
        assertEquals("nasus", merged.championAt(DraftTarget.Ally(0)))
        assertEquals("blitzcrank", merged.championAt(DraftTarget.Enemy(4)))
    }

    @Test
    fun manualPickIsNeverOverwritten() {
        val manual = DraftBoard().select(DraftTarget.Ally(2), "ahri")
        val merged = mergeLiveScan(manual, update, setOf(DraftTarget.Ally(2)))
        assertEquals("ahri", merged.championAt(DraftTarget.Ally(2)))
        assertEquals("nasus", merged.championAt(DraftTarget.Ally(0)))
    }

    @Test
    fun existingPickIsNotReplaced() {
        val board = DraftBoard().select(DraftTarget.Enemy(0), "yasuo")
        val merged = mergeLiveScan(board, update, emptySet())
        assertEquals("yasuo", merged.championAt(DraftTarget.Enemy(0)))
    }

    @Test
    fun duplicateChampionIsNotAddedTwice() {
        val board = DraftBoard().select(DraftTarget.Enemy(3), "nasus")
        val merged = mergeLiveScan(board, update, emptySet())
        assertEquals(1, merged.allies.count { it.championId == "nasus" } + merged.enemies.count { it.championId == "nasus" })
    }
}
