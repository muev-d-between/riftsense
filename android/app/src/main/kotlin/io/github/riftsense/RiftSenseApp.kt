package io.github.riftsense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.riftsense.core.data.AppUpdate
import io.github.riftsense.core.designsystem.component.RiftButton
import io.github.riftsense.core.designsystem.component.RiftButtonVariant
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.model.DataStatus

@Composable
fun RiftSenseApp(
    modifier: Modifier = Modifier,
    dataStatus: DataStatus? = null,
    onOpenDraft: (() -> Unit)? = null,
    onOpenChampions: (() -> Unit)? = null,
    onOpenTierList: (() -> Unit)? = null,
    onStartOverlay: (() -> Unit)? = null,
    onLaunchGame: (() -> Unit)? = null,
    update: AppUpdate? = null,
    onDownloadUpdate: (() -> Unit)? = null,
    onDismissUpdate: (() -> Unit)? = null,
) {
    val spacing = LocalRiftSpacing.current
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag("home_list"),
            contentPadding = PaddingValues(
                start = spacing.lg,
                end = spacing.lg,
                top = spacing.xl,
                bottom = spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            item {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            item {
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (update != null && onDownloadUpdate != null && onDismissUpdate != null) {
                item {
                    UpdateBanner(
                        update = update,
                        onDownload = onDownloadUpdate,
                        onDismiss = onDismissUpdate,
                    )
                }
            }
            item {
                RiftCard {
                    RiftSectionHeader(
                        title = stringResource(R.string.home_hero_title),
                        supportingText = stringResource(R.string.home_hero_body),
                    )
                    if (onStartOverlay != null) {
                        RiftButton(
                            text = stringResource(R.string.start_overlay),
                            onClick = onStartOverlay,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (onLaunchGame != null) {
                        RiftButton(
                            text = stringResource(R.string.launch_game),
                            onClick = onLaunchGame,
                            variant = RiftButtonVariant.Tonal,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            item {
                Text(
                    text = stringResource(R.string.home_quick_actions),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = spacing.sm),
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    HomeActionCard(
                        title = stringResource(R.string.nav_champions),
                        body = stringResource(R.string.home_champions_body),
                        onClick = onOpenChampions,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    HomeActionCard(
                        title = stringResource(R.string.nav_tier_list),
                        body = stringResource(R.string.home_tier_body),
                        onClick = onOpenTierList,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
            item {
                RiftCard(onClick = onOpenDraft) {
                    RiftSectionHeader(
                        title = stringResource(R.string.home_draft_title),
                        supportingText = stringResource(R.string.home_draft_body),
                    )
                }
            }
            if (dataStatus != null) {
                item {
                    Text(
                        text = pluralStringResource(
                            R.plurals.data_status,
                            dataStatus.championCount,
                            dataStatus.patch,
                            dataStatus.championCount,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing.sm),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    body: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        RiftCard(onClick = onClick, modifier = Modifier.fillMaxHeight()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
