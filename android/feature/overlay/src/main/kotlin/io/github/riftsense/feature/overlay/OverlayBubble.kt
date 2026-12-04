package io.github.riftsense.feature.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons

@Composable
fun OverlayBubble(
    onClick: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var dragging = false
                    var total = Offset.Zero
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val delta = change.positionChange()
                        total += delta
                        if (!dragging && total.getDistance() > viewConfiguration.touchSlop) {
                            dragging = true
                            onDragStart()
                        }
                        if (dragging) {
                            change.consume()
                            onDrag(delta.x, delta.y)
                        }
                    }
                    if (dragging) onDragEnd() else onClick()
                }
            }
            .padding(LocalRiftSpacing.current.md),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(RiftIcons.Bolt),
            contentDescription = stringResource(R.string.overlay_bubble_description),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(LocalRiftSpacing.current.xxl),
        )
    }
}

@Composable
fun OverlayCloseTarget(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalRiftSpacing.current
    Box(
        modifier = modifier
            .size(spacing.xxxl + spacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    if (active) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                )
                .padding(spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(RiftIcons.Close),
                contentDescription = stringResource(R.string.overlay_close_description),
                tint = if (active) {
                    MaterialTheme.colorScheme.onError
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
