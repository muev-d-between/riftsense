package io.github.riftsense.feature.overlay

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveScanGateTest {
    @Test
    fun rejectsLoadingScreenText() {
        assertFalse(
            LiveScanGate.isChampionSelect(
                "Bruisers are less vulnerable to ganks and usually solo by Baron pit.\n" +
                    "Nasus\nGraves\nBrand\nMiss Fortune\nSona",
            ),
        )
        assertFalse(LiveScanGate.isChampionSelect("Retrieving version information\nApp v7.3.0.2813"))
        assertFalse(LiveScanGate.isChampionSelect(""))
    }

    @Test
    fun acceptsChampionSelectAnchors() {
        assertTrue(
            LiveScanGate.isChampionSelect(
                "Baron\nJungle\nMid\nDragon\nSupport\nNasus\nGraves",
            ),
        )
        assertTrue(LiveScanGate.isChampionSelect("Bans\n00:23\nPick your champion"))
        assertTrue(LiveScanGate.isChampionSelect("حظر\n00:12\nاختيار"))
    }
}
