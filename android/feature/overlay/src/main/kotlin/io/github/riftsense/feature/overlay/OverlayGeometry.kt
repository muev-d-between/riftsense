package io.github.riftsense.feature.overlay

import kotlin.math.abs
import kotlin.math.sqrt

data class BubblePosition(val x: Int, val y: Int)

object OverlayGeometry {
    fun clampBubble(
        x: Int,
        y: Int,
        bubbleSize: Int,
        screenWidth: Int,
        screenHeight: Int,
        topInset: Int,
        bottomInset: Int,
        margin: Int = 0,
    ): BubblePosition = BubblePosition(
        x = x.coerceIn(0, (screenWidth - bubbleSize - margin).coerceAtLeast(0)),
        y = y.coerceIn(
            topInset,
            (screenHeight - bottomInset - bubbleSize).coerceAtLeast(topInset),
        ),
    )

    fun snapBubble(
        x: Int,
        y: Int,
        bubbleSize: Int,
        screenWidth: Int,
        margin: Int = 0,
    ): BubblePosition {
        val leftDistance = abs(x)
        val rightDistance = abs(screenWidth - bubbleSize - margin - x)
        return BubblePosition(
            x = if (leftDistance <= rightDistance) 0 else (screenWidth - bubbleSize - margin).coerceAtLeast(0),
            y = y,
        )
    }

    fun panelPosition(
        bubbleX: Int,
        bubbleY: Int,
        panelWidth: Int,
        panelHeight: Int,
        screenWidth: Int,
        screenHeight: Int,
        bubbleSize: Int = 56,
    ): Pair<Int, Int> {
        val gap = 8
        val x = if (bubbleX + bubbleSize + panelWidth + gap <= screenWidth) {
            bubbleX + bubbleSize + gap
        } else {
            (bubbleX - panelWidth - gap).coerceAtLeast(0)
        }
        val y = bubbleY.coerceIn(0, (screenHeight - panelHeight).coerceAtLeast(0))
        return x.coerceIn(0, (screenWidth - panelWidth).coerceAtLeast(0)) to y
    }

    fun isOverCloseTarget(
        bubbleCenterX: Int,
        bubbleCenterY: Int,
        targetCenterX: Int,
        targetCenterY: Int,
        radius: Int,
    ): Boolean {
        val dx = (bubbleCenterX - targetCenterX).toDouble()
        val dy = (bubbleCenterY - targetCenterY).toDouble()
        return sqrt(dx * dx + dy * dy) <= radius
    }
}
