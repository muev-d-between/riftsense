package io.github.riftsense

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import io.github.riftsense.core.designsystem.component.RiftButton
import io.github.riftsense.core.designsystem.component.RiftButtonVariant
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.feature.overlay.OverlayController

@Composable
fun OverlaySetupScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spacing = LocalRiftSpacing.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    var overlayGranted by remember { mutableStateOf(OverlayController.canDraw(context)) }
    var notificationGranted by remember { mutableStateOf(hasNotificationPermission(context)) }
    var status by remember { mutableStateOf<Int?>(null) }

    val overlayLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        overlayGranted = OverlayController.canDraw(context)
    }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationGranted = granted
    }

    val activity = context as? ComponentActivity
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                overlayGranted = OverlayController.canDraw(context)
                notificationGranted = hasNotificationPermission(context)
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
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
                text = stringResource(R.string.overlay_setup_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.overlay_setup_step, step + 1),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        when (step) {
            0 -> item {
                RiftCard {
                    RiftSectionHeader(
                        title = stringResource(R.string.overlay_page1_title),
                        supportingText = stringResource(R.string.overlay_page1_body),
                    )
                }
            }

            1 -> item {
                RiftCard {
                    RiftSectionHeader(
                        title = stringResource(R.string.overlay_page2_title),
                        supportingText = stringResource(R.string.overlay_page2_body),
                    )
                    RiftStatusBadge(
                        text = stringResource(
                            if (overlayGranted) R.string.overlay_granted else R.string.overlay_not_granted,
                        ),
                        tone = if (overlayGranted) RiftTone.Success else RiftTone.Error,
                    )
                    RiftButton(
                        text = stringResource(R.string.open_overlay_settings),
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                "package:${context.packageName}".toUri(),
                            )
                            runCatching { overlayLauncher.launch(intent) }
                        },
                        variant = RiftButtonVariant.Tonal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            else -> item {
                RiftCard {
                    RiftSectionHeader(
                        title = stringResource(R.string.overlay_page3_title),
                        supportingText = stringResource(R.string.overlay_page3_body),
                    )
                    RowStatus(
                        label = stringResource(R.string.notifications_permission),
                        granted = notificationGranted,
                    )
                    if (!notificationGranted && Build.VERSION.SDK_INT >= 33) {
                        RiftButton(
                            text = stringResource(R.string.request_notifications),
                            onClick = {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            variant = RiftButtonVariant.Tonal,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    RiftButton(
                        text = stringResource(R.string.test_overlay),
                        onClick = {
                            status = if (OverlayController.start(context)) {
                                R.string.overlay_started
                            } else {
                                R.string.overlay_permission_needed
                            }
                        },
                        variant = RiftButtonVariant.Tonal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RiftButton(
                        text = stringResource(R.string.open_language_settings),
                        onClick = { openLanguageSettings(context) },
                        variant = RiftButtonVariant.Text,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                RiftCard {
                    RiftSectionHeader(title = stringResource(R.string.manufacturer_help))
                    Text(
                        text = stringResource(manufacturerHelpRes()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                status?.let {
                    Text(
                        text = stringResource(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                if (step > 0) {
                    RiftButton(
                        text = stringResource(R.string.back),
                        onClick = { step -= 1 },
                        variant = RiftButtonVariant.Text,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (step < 2) {
                    RiftButton(
                        text = stringResource(R.string.next),
                        onClick = { step += 1 },
                        enabled = step != 1 || overlayGranted,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    RiftButton(
                        text = stringResource(R.string.finish_setup),
                        onClick = onDone,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        item {
            TextButton(onClick = onDone) {
                Text(stringResource(R.string.finish_setup))
            }
        }
    }
}

@Composable
private fun RowStatus(label: String, granted: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LocalRiftSpacing.current.xxs),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        RiftStatusBadge(
            text = stringResource(if (granted) R.string.overlay_granted else R.string.overlay_not_granted),
            tone = if (granted) RiftTone.Success else RiftTone.Error,
        )
    }
}

private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

private fun openLanguageSettings(context: Context) {
    val action = if (Build.VERSION.SDK_INT >= 33) {
        "android.settings.APP_LOCALE_SETTINGS"
    } else {
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS
    }
    val intent = Intent(action, "package:${context.packageName}".toUri())
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

private fun manufacturerHelpRes(): Int {
    val manufacturer = Build.MANUFACTURER.lowercase()
    return when {
        "xiaomi" in manufacturer || "redmi" in manufacturer || "poco" in manufacturer ->
            R.string.help_xiaomi

        "samsung" in manufacturer -> R.string.help_samsung
        "oppo" in manufacturer || "realme" in manufacturer || "oneplus" in manufacturer ||
            "vivo" in manufacturer -> R.string.help_oppo

        else -> R.string.help_generic
    }
}
