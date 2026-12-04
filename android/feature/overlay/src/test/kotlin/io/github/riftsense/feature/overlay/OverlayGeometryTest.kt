package io.github.riftsense.feature.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayGeometryTest {
    @Test
    fun bubbleIsClampedInsideSafeBounds() {
        val position = OverlayGeometry.clampBubble(
            x = -40,
            y = 5000,
            bubbleSize = 56,
            screenWidth = 1000,
            screenHeight = 2000,
            topInset = 80,
            bottomInset = 100,
        )
        assertEquals(0, position.x)
        assertEquals(2000 - 100 - 56, position.y)
    }

    @Test
    fun bubbleClampCanKeepAnEdgeMargin() {
        val position = OverlayGeometry.clampBubble(
            x = 5000,
            y = 300,
            bubbleSize = 56,
            screenWidth = 1000,
            screenHeight = 2000,
            topInset = 0,
            bottomInset = 0,
            margin = 8,
        )
        assertEquals(1000 - 56 - 8, position.x)
    }

    @Test
    fun bubbleSnapsToNearestHorizontalEdge() {
        val left = OverlayGeometry.snapBubble(120, 300, 56, 1000)
        val right = OverlayGeometry.snapBubble(700, 300, 56, 1000)
        assertEquals(0, left.x)
        assertEquals(1000 - 56, right.x)
    }

    @Test
    fun panelOpensOnTheOppositeSideOfTheBubble() {
        val right = OverlayGeometry.panelPosition(0, 200, 420, 600, 1000, 2000)
        val left = OverlayGeometry.panelPosition(800, 200, 420, 600, 1000, 2000)
        assertEquals(56 + 8, right.first)
        assertEquals(800 - 420 - 8, left.first)
    }

    @Test
    fun panelIsClampedInsideScreen() {
        val position = OverlayGeometry.panelPosition(100, 1900, 420, 600, 1000, 2000)
        assertTrue(position.first >= 0)
        assertTrue(position.second + 600 <= 2000)
    }

    @Test
    fun closeTargetUsesCenterDistance() {
        assertTrue(OverlayGeometry.isOverCloseTarget(500, 1800, 500, 1820, 48))
        assertFalse(OverlayGeometry.isOverCloseTarget(500, 1500, 500, 1820, 48))
    }
}
