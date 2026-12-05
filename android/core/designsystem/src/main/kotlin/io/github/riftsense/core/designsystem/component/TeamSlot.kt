package io.github.riftsense.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.theme.LocalRiftExtendedColors
import io.github.riftsense.core.designsystem.theme.LocalRiftShapes
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.designsystem.theme.RiftRadii

enum class RiftTeam {
    Ally,
    Enemy,
}

@Composable
fun RiftTeamSlot(
    name: String?,
    role: String,
    team: RiftTeam,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isYou: Boolean = false,
    portrait: Painter? = null,
    isYouLabel: String? = null,
    imagePath: String? = null,
) {
    val spacing = LocalRiftSpacing.current
    val extended = LocalRiftExtendedColors.current
    val teamColor = if (team == RiftTeam.Ally) extended.ally.color else extended.enemy.color
    val shape = RoundedCornerShape(RiftRadii.standard.small)
    val isEmpty = name == null
    val minHeight = spacing.xxxl + spacing.sm
    val outlineColor = MaterialTheme.colorScheme.outline
    val dashedBorder = Modifier.drawBehind {
        drawRoundRect(
            color = outlineColor,
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(6.dp.toPx(), 4.dp.toPx()),
                ),
            ),
            cornerRadius = CornerRadius(RiftRadii.standard.small.toPx()),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(if (isEmpty) dashedBorder else Modifier)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                this.role = Role.Button
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(
                    horizontal = spacing.sm,
                    vertical = spacing.xs,
                ),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isEmpty) {
                Surface(
                    modifier = Modifier.size(RiftPortraitSize.Picker.size),
                    shape = RoundedCornerShape(RiftRadii.standard.small),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(RiftIcons.Add),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                RiftPortrait(
                    painter = portrait,
                    contentDescription = name,
                    size = RiftPortraitSize.Picker,
                    ringColor = teamColor,
                    imagePath = imagePath,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
            ) {
                Text(
                    text = name ?: role,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isEmpty) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                )
                if (!isEmpty) {
                    Text(
                        text = role,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            if (isYou && isYouLabel != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = LocalRiftShapes.current.full,
                ) {
                    Text(
                        text = isYouLabel,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(
                            horizontal = spacing.sm,
                            vertical = spacing.xxs,
                        ),
                    )
                }
            }
        }
    }
}
