package io.github.riftsense

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import io.github.riftsense.core.data.AppLanguage
import io.github.riftsense.core.data.AppSettings
import io.github.riftsense.core.data.DataRefreshMode
import io.github.riftsense.core.designsystem.component.RiftButton
import io.github.riftsense.core.designsystem.component.RiftButtonVariant
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftFilterChip
import io.github.riftsense.core.designsystem.component.RiftSearchField
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.model.ChampionCatalog
import java.net.URLEncoder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    catalog: ChampionCatalog,
    patch: String,
    onSettingsChange: (AppSettings) -> Unit,
    onReset: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    liveScanRunning: Boolean = false,
    onStartLiveScan: () -> Unit = {},
    onStopLiveScan: () -> Unit = {},
) {
    val context = LocalContext.current
    val spacing = LocalRiftSpacing.current
    var showPool by rememberSaveable { mutableStateOf(false) }
    var showReset by rememberSaveable { mutableStateOf(false) }
    val crash = remember { CrashReporter.lastCrash(context) }
    val bubbleSizeDescription = stringResource(
        R.string.settings_bubble_size_description,
        settings.bubbleSizeDp,
    )
    val bubbleOpacityDescription = stringResource(
        R.string.settings_bubble_opacity_description,
        (settings.bubbleOpacity * 100).toInt(),
    )

    if (showPool) {
        ChampionPoolDialog(
            catalog = catalog,
            selected = settings.championPool,
            onToggle = { id ->
                val pool = if (id in settings.championPool) {
                    settings.championPool - id
                } else {
                    settings.championPool + id
                }
                onSettingsChange(settings.copy(championPool = pool))
            },
            onDismiss = { showPool = false },
        )
    }
    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(stringResource(R.string.settings_reset_title)) },
            text = { Text(stringResource(R.string.settings_reset_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    onReset()
                }) {
                    Text(stringResource(R.string.settings_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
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
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            RiftCard {
                RiftSectionHeader(
                    title = stringResource(R.string.settings_language),
                    supportingText = stringResource(R.string.settings_language_body),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    LanguageChip(
                        label = stringResource(R.string.settings_language_system),
                        selected = settings.language == AppLanguage.System,
                        onClick = {
                            onSettingsChange(settings.copy(language = AppLanguage.System))
                        },
                    )
                    LanguageChip(
                        label = stringResource(R.string.settings_language_english),
                        selected = settings.language == AppLanguage.English,
                        onClick = {
                            onSettingsChange(settings.copy(language = AppLanguage.English))
                        },
                    )
                    LanguageChip(
                        label = stringResource(R.string.settings_language_arabic),
                        selected = settings.language == AppLanguage.Arabic,
                        onClick = {
                            onSettingsChange(settings.copy(language = AppLanguage.Arabic))
                        },
                    )
                }
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(title = stringResource(R.string.settings_main_role))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    AppSettings.ROLES.forEach { role ->
                        RiftFilterChip(
                            text = roleLabelSettings(role),
                            selected = settings.mainRole == role,
                            onClick = { onSettingsChange(settings.copy(mainRole = role)) },
                        )
                    }
                }
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(
                    title = stringResource(R.string.settings_champion_pool),
                    supportingText = stringResource(R.string.settings_pool_count, settings.championPool.size),
                )
                RiftButton(
                    text = stringResource(R.string.settings_manage_pool),
                    onClick = { showPool = true },
                    variant = RiftButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(title = stringResource(R.string.settings_overlay))
                Text(
                    text = stringResource(R.string.settings_bubble_size) + " · " +
                        stringResource(R.string.settings_bubble_size_value, settings.bubbleSizeDp),
                    style = MaterialTheme.typography.bodySmall,
                )
                Slider(
                    value = settings.bubbleSizeDp.toFloat(),
                    onValueChange = {
                        onSettingsChange(settings.copy(bubbleSizeDp = it.toInt()))
                    },
                    valueRange = 48f..72f,
                    steps = 23,
                    modifier = Modifier.semantics {
                        contentDescription = bubbleSizeDescription
                    },
                )
                Text(
                    text = stringResource(R.string.settings_bubble_opacity) + " · " +
                        stringResource(
                            R.string.settings_bubble_opacity_value,
                            (settings.bubbleOpacity * 100).toInt(),
                        ),
                    style = MaterialTheme.typography.bodySmall,
                )
                Slider(
                    value = settings.bubbleOpacity,
                    onValueChange = { onSettingsChange(settings.copy(bubbleOpacity = it)) },
                    valueRange = 0.4f..1.0f,
                    modifier = Modifier.semantics {
                        contentDescription = bubbleOpacityDescription
                    },
                )
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(
                    title = stringResource(R.string.settings_live_scan),
                    supportingText = stringResource(R.string.settings_live_scan_body),
                )
                if (liveScanRunning) {
                    RiftStatusBadge(
                        text = stringResource(R.string.settings_live_scan_active),
                        tone = RiftTone.Info,
                    )
                }
                RiftButton(
                    text = stringResource(
                        if (liveScanRunning) {
                            R.string.settings_live_scan_stop
                        } else {
                            R.string.settings_live_scan_enable
                        },
                    ),
                    onClick = if (liveScanRunning) onStopLiveScan else onStartLiveScan,
                    variant = RiftButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(
                    title = stringResource(R.string.settings_data),
                    supportingText = stringResource(R.string.settings_refresh_body),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    RefreshChip(
                        label = stringResource(R.string.settings_refresh_auto),
                        selected = settings.refreshMode == DataRefreshMode.Auto,
                        onClick = {
                            onSettingsChange(settings.copy(refreshMode = DataRefreshMode.Auto))
                        },
                    )
                    RefreshChip(
                        label = stringResource(R.string.settings_refresh_wifi),
                        selected = settings.refreshMode == DataRefreshMode.WifiOnly,
                        onClick = {
                            onSettingsChange(settings.copy(refreshMode = DataRefreshMode.WifiOnly))
                        },
                    )
                    RefreshChip(
                        label = stringResource(R.string.settings_refresh_manual),
                        selected = settings.refreshMode == DataRefreshMode.Manual,
                        onClick = {
                            onSettingsChange(settings.copy(refreshMode = DataRefreshMode.Manual))
                        },
                    )
                }
                RiftButton(
                    text = stringResource(R.string.settings_refresh_now),
                    onClick = onRefresh,
                    variant = RiftButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(title = stringResource(R.string.settings_crash))
                if (crash == null) {
                    Text(
                        text = stringResource(R.string.settings_no_crash),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    RiftStatusBadge(
                        text = stringResource(R.string.settings_crash),
                        tone = RiftTone.Warning,
                    )
                    RiftButton(
                        text = stringResource(R.string.settings_copy_crash),
                        onClick = {
                            CrashReporter.copy(context, crash)
                            Toast.makeText(context, R.string.settings_copied, Toast.LENGTH_SHORT).show()
                        },
                        variant = RiftButtonVariant.Tonal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RiftButton(
                        text = stringResource(R.string.settings_report_crash),
                        onClick = { openUrl(context, CrashReporter.issueUrl(context, crash)) },
                        variant = RiftButtonVariant.Text,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item {
            RiftCard {
                RiftSectionHeader(
                    title = stringResource(R.string.settings_about),
                    supportingText = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                )
                Text(
                    text = stringResource(R.string.settings_data_patch, patch),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = stringResource(R.string.settings_data_source),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.settings_license),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = stringResource(R.string.settings_disclaimer_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.settings_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SettingsLink(stringResource(R.string.settings_privacy)) {
                    openUrl(context, "${AppConfig.repositoryUrl}/blob/main/PRIVACY.md")
                }
                SettingsLink(stringResource(R.string.settings_github)) {
                    openUrl(context, AppConfig.repositoryUrl)
                }
                SettingsLink(stringResource(R.string.settings_report)) {
                    openUrl(
                        context,
                        "${AppConfig.issuesUrl}/new?title=" +
                            URLEncoder.encode("RiftSense feedback", "UTF-8"),
                    )
                }
            }
        }
        item {
            RiftButton(
                text = stringResource(R.string.settings_reset),
                onClick = { showReset = true },
                variant = RiftButtonVariant.Outlined,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Text(
                text = stringResource(R.string.settings_data_source) + " · " +
                    stringResource(R.string.settings_data_patch, patch),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RefreshChip(label: String, selected: Boolean, onClick: () -> Unit) {
    RiftFilterChip(text = label, selected = selected, onClick = onClick)
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    RiftFilterChip(text = label, selected = selected, onClick = onClick)
}

@Composable
private fun SettingsLink(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = LocalRiftSpacing.current.xs),
    )
}

@Composable
private fun ChampionPoolDialog(
    catalog: ChampionCatalog,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val spacing = LocalRiftSpacing.current
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val results = catalog.search(query, null, null)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_champion_pool)) },
        text = {
            Column {
                RiftSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.settings_pool_search),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spacing.xxxl * 7),
                ) {
                    items(results, key = { it.id }) { champion ->
                        val name = catalog.championName(champion.id, language) ?: champion.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = champion.id in selected,
                                    role = Role.Checkbox,
                                    onValueChange = { onToggle(champion.id) },
                                )
                                .padding(vertical = spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Checkbox(
                                checked = champion.id in selected,
                                onCheckedChange = null,
                            )
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_pool_done))
            }
        },
    )
}

@Composable
private fun roleLabelSettings(role: String): String = stringResource(
    when (role) {
        "baron" -> R.string.role_baron
        "jungle" -> R.string.role_jungle
        "mid" -> R.string.role_mid
        "dragon" -> R.string.role_dragon
        "support" -> R.string.role_support
        else -> R.string.cancel
    },
)

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, url.toUri())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
