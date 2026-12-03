package io.github.riftsense.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.theme.LocalRiftShapes
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing

@Composable
fun RiftScoreBar(
    score: Int,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalRiftSpacing.current
    val normalized = score.coerceIn(0, 100)
    val numberStyle = MaterialTheme.typography.titleMedium.copy(
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight.Medium,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = normalized.toString(),
                style = numberStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "/ 100",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { normalized / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(LocalRiftShapes.current.full),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
    }
}
