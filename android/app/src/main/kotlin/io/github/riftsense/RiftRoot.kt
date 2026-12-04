package io.github.riftsense

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
import io.github.riftsense.feature.overlay.OverlayController

private enum class AppTab {
    Home,
    Draft,
    Champions,
    TierList,
}

enum class RiftStartTab {
    Home,
    Draft,
    Champions,
    TierList,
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
            )

            AppTab.Draft -> DraftScreen(
                snapshot = snapshot,
                catalog = catalog,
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
        }
    }
}
