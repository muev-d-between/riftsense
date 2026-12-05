package io.github.riftsense

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.edit
import io.github.riftsense.core.data.AppSettings
import io.github.riftsense.core.data.AppUpdate
import io.github.riftsense.core.data.SettingsRepository
import io.github.riftsense.core.data.UpdateStateStore
import io.github.riftsense.core.data.toStatus
import io.github.riftsense.core.designsystem.component.RiftDestination
import io.github.riftsense.core.designsystem.component.RiftErrorState
import io.github.riftsense.core.designsystem.component.RiftNavigationSuite
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.champions.ChampionDetailScreen
import io.github.riftsense.feature.champions.ChampionListScreen
import io.github.riftsense.feature.champions.TierListScreen
import io.github.riftsense.feature.draft.DraftScreen
import io.github.riftsense.feature.overlay.LiveScanController
import io.github.riftsense.feature.overlay.LiveScanPermissionActivity
import io.github.riftsense.feature.overlay.OverlayController
import java.io.File

private enum class AppTab {
    Home,
    Draft,
    Champions,
    TierList,
    Settings,
}

enum class RiftStartTab {
    Home,
    Draft,
    Champions,
    TierList,
    Settings,
}

@Composable
fun RiftRoot(
    snapshot: RiftSnapshot?,
    loadError: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: RiftStartTab = RiftStartTab.Home,
    initialSetup: Boolean = false,
    initialStartOverlay: Boolean = false,
) {
    val context = LocalContext.current
    var setupOpen by rememberSaveable { mutableStateOf(initialSetup) }
    var settings by remember { mutableStateOf(SettingsRepository(context).load()) }
    val liveScanRunning by LiveScanController.running.collectAsState()
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var updateDismissed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(snapshot) {
        if (snapshot == null) return@LaunchedEffect
        val store = UpdateStateStore(context)
        val now = System.currentTimeMillis()
        if (!store.isDue(now)) return@LaunchedEffect
        try {
            val latest = AppUpdates.checker.latest()
            store.markChecked(now)
            if (latest != null) availableUpdate = latest
        } catch (_: Exception) {
            // Offline or rate-limited: try again on a later launch.
        }
    }
    LaunchedEffect(initialStartOverlay) {
        if (initialStartOverlay && !OverlayController.start(context)) {
            setupOpen = true
        }
    }
    if (setupOpen) {
        BackHandler { setupOpen = false }
        OverlaySetupScreen(onDone = { setupOpen = false }, modifier = modifier)
        return
    }
    val startOverlay = {
        if (!OverlayController.start(context)) setupOpen = true
    }
    val launchGame = {
        if (!OverlayController.start(context)) {
            setupOpen = true
        } else {
            GameLauncher.launch(context)
        }
    }
    if (snapshot == null) {
        if (loadError == null) {
            RiftSenseApp(modifier = modifier)
        } else {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(LocalRiftSpacing.current.lg),
            ) {
                RiftErrorState(
                    message = stringResource(R.string.data_load_error),
                    retryLabel = stringResource(R.string.retry),
                    onRetry = onRetry,
                )
            }
        }
        return
    }

    val catalog = remember(snapshot) { ChampionCatalog(snapshot) }
    val destinations = listOf(
        RiftDestination(stringResource(R.string.nav_home), RiftIcons.Home),
        RiftDestination(stringResource(R.string.nav_draft), RiftIcons.Bolt),
        RiftDestination(stringResource(R.string.nav_champions), RiftIcons.Person),
        RiftDestination(stringResource(R.string.nav_tier_list), RiftIcons.TrendUp),
        RiftDestination(stringResource(R.string.settings_title), RiftIcons.Settings),
    )
    var tabName by rememberSaveable { mutableStateOf(initialTab.name) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailRole by rememberSaveable { mutableStateOf<String?>(null) }
    var detailReturnTab by rememberSaveable { mutableStateOf(AppTab.Champions.name) }

    if (detailId != null) {
        BackHandler {
            detailId = null
            tabName = detailReturnTab
        }
        ChampionDetailScreen(
            catalog = catalog,
            championId = detailId.orEmpty(),
            initialRole = detailRole,
            onBack = {
                detailId = null
                tabName = detailReturnTab
            },
            modifier = modifier,
        )
        return
    }

    BackHandler(enabled = tabName != AppTab.Home.name) {
        tabName = AppTab.Home.name
    }

    val tab = AppTab.valueOf(tabName)
    RiftNavigationSuite(
        modifier = modifier.fillMaxSize(),
        destinations = destinations,
        selected = destinations[tab.ordinal],
        onSelect = { destination ->
            tabName = AppTab.entries[destinations.indexOf(destination)].name
        },
    ) {
        when (tab) {
            AppTab.Home -> RiftSenseApp(
                dataStatus = snapshot.toStatus(),
                onOpenDraft = { tabName = AppTab.Draft.name },
                onOpenChampions = { tabName = AppTab.Champions.name },
                onOpenTierList = { tabName = AppTab.TierList.name },
                onStartOverlay = { startOverlay() },
                onLaunchGame = { launchGame() },
                update = availableUpdate.takeIf { !updateDismissed },
                onDownloadUpdate = {
                    availableUpdate?.let { UrlOpener.open(context, it.releaseUrl) }
                },
                onDismissUpdate = { updateDismissed = true },
            )

            AppTab.Draft -> DraftScreen(
                snapshot = snapshot,
                catalog = catalog,
                defaultRole = settings.mainRole,
                initialPool = settings.championPool,
            )

            AppTab.Champions -> ChampionListScreen(
                catalog = catalog,
                onChampionClick = { championId ->
                    detailId = championId
                    detailRole = null
                    detailReturnTab = AppTab.Champions.name
                },
            )

            AppTab.TierList -> TierListScreen(
                catalog = catalog,
                onChampionClick = { championId, role ->
                    detailId = championId
                    detailRole = role
                    detailReturnTab = AppTab.TierList.name
                },
            )

            AppTab.Settings -> SettingsScreen(
                settings = settings,
                catalog = catalog,
                patch = snapshot.patch,
                onSettingsChange = { updated ->
                    val normalized = updated.normalized()
                    val refreshChanged = settings.refreshMode != normalized.refreshMode
                    val languageChanged = settings.language != normalized.language
                    SettingsRepository(context).save(normalized)
                    settings = normalized
                    if (refreshChanged) SyncScheduler.schedule(context)
                    if (languageChanged) (context as? Activity)?.recreate()
                },
                onReset = {
                    SettingsRepository(context).reset()
                    context.getSharedPreferences("riftsense_overlay", Context.MODE_PRIVATE)
                        .edit { clear() }
                    File(context.filesDir, "rift-data").deleteRecursively()
                    CrashReporter.clear(context)
                    UpdateStateStore(context).reset()
                    LiveScanController.stop(context)
                    OverlayController.stop(context)
                    runCatching { SyncScheduler.schedule(context) }
                    settings = AppSettings()
                    (context as? Activity)?.recreate()
                },
                onRefresh = { SyncScheduler.syncNow(context) },
                liveScanRunning = liveScanRunning,
                onStartLiveScan = {
                    if (!OverlayController.start(context)) {
                        setupOpen = true
                    } else {
                        runCatching {
                            context.startActivity(
                                Intent(context, LiveScanPermissionActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    }
                },
                onStopLiveScan = { LiveScanController.stop(context) },
            )
        }
    }
}
