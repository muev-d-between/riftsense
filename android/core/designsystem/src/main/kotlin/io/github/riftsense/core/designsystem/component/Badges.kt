package io.github.riftsense.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.riftsense.core.designsystem.theme.LocalRiftExtendedColors
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftColorGroup
import io.github.riftsense.core.designsystem.theme.RiftExtendedColors

enum class RiftTier(val label: String) {
    SPlus("S+"),
    S("S"),
    A("A"),
    B("B"),
    C("C"),
    D("D"),
}

enum class RiftTone {
    Info,
    Success,
    Warning,
    Error,
    Neutral,
}

@Composable
fun RiftTierBadge(
    tier: RiftTier,
    modifier: Modifier = Modifier,
) {
    val extended = LocalRiftExtendedColors.current
    val group = when (tier) {
        RiftTier.SPlus -> extended.tierSPlus
        RiftTier.S -> extended.tierS
        RiftTier.A -> extended.tierA
        RiftTier.B -> extended.tierB
        RiftTier.C -> extended.tierC
        RiftTier.D -> extended.tierD
    }
    BadgeSurface(
        text = tier.label,
        color = group.color,
        contentColor = group.onColor,
        modifier = modifier,
    )
}

@Composable
fun RiftStatusBadge(
    text: String,
    tone: RiftTone,
    modifier: Modifier = Modifier,
) {
    val colors = badgeColors(tone)
    BadgeSurface(
        text = text,
        color = colors.first,
        contentColor = colors.second,
        modifier = modifier,
    )
}

@Composable
private fun BadgeSurface(
    text: String,
    color: Color,
    contentColor: Color,
    modifier: Modifier,
) {
    val spacing = LocalRiftSpacing.current
    Surface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.extraSmall,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = spacing.sm,
                vertical = spacing.xxs,
            ),
        )
    }
}

@Composable
private fun badgeColors(tone: RiftTone): Pair<Color, Color> {
    val extended: RiftExtendedColors = LocalRiftExtendedColors.current
    val group: RiftColorGroup = when (tone) {
        RiftTone.Info -> RiftColorGroup(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            onColor = MaterialTheme.colorScheme.onTertiaryContainer,
            container = MaterialTheme.colorScheme.tertiaryContainer,
            onContainer = MaterialTheme.colorScheme.onTertiaryContainer,
        )

        RiftTone.Success -> extended.positive
        RiftTone.Warning -> extended.warning
        RiftTone.Error -> RiftColorGroup(
            color = MaterialTheme.colorScheme.errorContainer,
            onColor = MaterialTheme.colorScheme.onErrorContainer,
            container = MaterialTheme.colorScheme.errorContainer,
            onContainer = MaterialTheme.colorScheme.onErrorContainer,
        )

        RiftTone.Neutral -> RiftColorGroup(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            onColor = MaterialTheme.colorScheme.onSurfaceVariant,
            container = MaterialTheme.colorScheme.surfaceContainerHigh,
            onContainer = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    return group.container to group.onContainer
}
