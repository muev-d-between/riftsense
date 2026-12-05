package io.github.riftsense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.riftsense.core.data.AppUpdate
import io.github.riftsense.core.designsystem.component.RiftButton
import io.github.riftsense.core.designsystem.component.RiftButtonVariant
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing

@Composable
fun UpdateBanner(
    update: AppUpdate,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalRiftSpacing.current
    RiftCard(modifier = modifier.fillMaxWidth()) {
        RiftStatusBadge(
            text = stringResource(R.string.update_available),
            tone = RiftTone.Info,
        )
        Text(
            text = stringResource(R.string.update_version, update.versionName),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (update.notes.isNotBlank()) {
            Text(
                text = stringResource(R.string.update_whats_new),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.xs),
            )
            Text(
                text = update.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            RiftButton(
                text = stringResource(R.string.update_download),
                onClick = onDownload,
                variant = RiftButtonVariant.Tonal,
                modifier = Modifier.weight(1f),
            )
            RiftButton(
                text = stringResource(R.string.update_later),
                onClick = onDismiss,
                variant = RiftButtonVariant.Text,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
