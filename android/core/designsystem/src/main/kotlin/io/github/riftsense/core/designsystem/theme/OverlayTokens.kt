package io.github.riftsense.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class RiftOverlayMetrics(
    val panelWidth: Dp = 420.dp,
    val panelMinWidth: Dp = 360.dp,
    val panelMaxWidthFraction: Float = 0.45f,
    val panelMaxHeightFraction: Float = 0.9f,
    val panelHeaderHeight: Dp = 48.dp,
    val bubbleSize: Dp = 56.dp,
    val bubbleIconSize: Dp = 28.dp,
    val slotHeight: Dp = 56.dp,
    val banPortraitSize: Dp = 32.dp,
)

val RiftOverlay = RiftOverlayMetrics()
