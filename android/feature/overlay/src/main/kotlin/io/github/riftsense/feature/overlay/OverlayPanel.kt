package io.github.riftsense.feature.overlay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.component.RiftEmptyState
import io.github.riftsense.core.designsystem.component.RiftFilterChip
import io.github.riftsense.core.designsystem.component.RiftPortrait
import io.github.riftsense.core.designsystem.component.RiftPortraitSize
import io.github.riftsense.core.designsystem.component.RiftReasonChip
import io.github.riftsense.core.designsystem.component.RiftScoreBar
import io.github.riftsense.core.designsystem.component.RiftSearchField
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftTabs
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftExtendedColors
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.engine.AdaptiveBuildEngine
import io.github.riftsense.core.engine.CompWarning
import io.github.riftsense.core.engine.DraftAnalysis
import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.DraftEngine
import io.github.riftsense.core.engine.DraftTarget
import io.github.riftsense.core.engine.PickRecommendation
import io.github.riftsense.core.engine.ReasonRenderer
import io.github.riftsense.core.engine.TeamCompReport
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.core.model.RiftSnapshot
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OverlayPanel(
    snapshot: RiftSnapshot?,
    catalog: ChampionCatalog?,
    board: DraftBoard,
    onBoardChange: (DraftBoard) -> Unit,
    onClose: () -> Unit,
    onNewGame: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0,
    liveScanRunning: Boolean = false,
    onLiveScanToggle: () -> Unit = {},
) {
    val spacing = LocalRiftSpacing.current
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    var pickerTarget by remember { mutableStateOf<DraftTarget?>(null) }
    val tabs = listOf(
        stringResource(R.string.overlay_tab_draft),
        stringResource(R.string.overlay_tab_picks),
        stringResource(R.string.overlay_tab_build),
        stringResource(R.string.overlay_tab_matchup),
    )
    LaunchedEffect(pickerTarget) {
        onFocusChange(pickerTarget != null)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RiftTabs(
                    tabs = tabs,
                    selectedIndex = tab,
                    onSelect = {
                        tab = it
                        pickerTarget = null
                        onFocusChange(false)
                    },
                    modifier = Modifier.weight(1f),
                    secondary = true,
                )
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(RiftIcons.Close),
                        contentDescription = stringResource(R.string.overlay_close_description),
                    )
                }
            }
            when {
                snapshot == null || catalog == null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.overlay_loading),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                pickerTarget != null -> {
                    OverlayPicker(
                        catalog = catalog,
                        role = board.slot(pickerTarget!!)?.role,
                        currentChampion = board.championAt(pickerTarget!!),
                        onFocusChange = onFocusChange,
                        onSelect = {
                            onBoardChange(board.select(pickerTarget!!, it))
                            pickerTarget = null
                            onFocusChange(false)
                        },
                        onClear = {
                            onBoardChange(board.clear(pickerTarget!!))
                            pickerTarget = null
                            onFocusChange(false)
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    val language = LocalConfiguration.current.locales[0].language
                    val engine = remember(snapshot) { DraftEngine(snapshot) }
                    val adaptive = remember(snapshot) { AdaptiveBuildEngine(snapshot) }
                    val analysis = remember(board) { engine.analyze(board.toEngineState()) }
                    when (tab) {
                        0 -> OverlayDraftTab(
                            catalog = catalog,
                            board = board,
                            onTarget = { pickerTarget = it },
                            onNewGame = onNewGame,
                            liveScanRunning = liveScanRunning,
                            onLiveScanToggle = onLiveScanToggle,
                        )

                        1 -> OverlayPicksTab(catalog, language, analysis)
                        2 -> OverlayBuildTab(snapshot, catalog, language, board, adaptive)
                        else -> OverlayMatchupTab(snapshot, catalog, language, board)
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayDraftTab(
    catalog: ChampionCatalog,
    board: DraftBoard,
    onTarget: (DraftTarget) -> Unit,
    onNewGame: () -> Unit,
    liveScanRunning: Boolean,
    onLiveScanToggle: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    val language = LocalConfiguration.current.locales[0].language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.sm, vertical = spacing.xs),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.overlay_allies),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                board.allies.forEachIndexed { index, slot ->
                    OverlayTeamSlot(
                        championId = slot.championId,
                        role = slot.role,
                        isYou = slot.role == board.myRole,
                        catalog = catalog,
                        language = language,
                        onClick = { onTarget(DraftTarget.Ally(index)) },
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.overlay_enemies),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                board.enemies.forEachIndexed { index, slot ->
                    OverlayTeamSlot(
                        championId = slot.championId,
                        role = slot.role,
                        isYou = false,
                        catalog = catalog,
                        language = language,
                        onClick = { onTarget(DraftTarget.Enemy(index)) },
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.overlay_bans),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            board.bans.forEachIndexed { index, championId ->
                Box(
                    modifier = Modifier
                        .size(spacing.xxxl)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { onTarget(DraftTarget.Ban(index)) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (championId == null) {
                        Icon(
                            painter = painterResource(RiftIcons.Add),
                            contentDescription = stringResource(R.string.overlay_add_ban),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(spacing.lg),
                        )
                    } else {
                        RiftPortrait(
                            painter = null,
                            contentDescription = catalog.championName(championId, language),
                            size = RiftPortraitSize.Ban,
                            imagePath = catalog.champion(championId)?.image,
                        )
                    }
                }
            }
        }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onNewGame) {
                Text(stringResource(R.string.overlay_new_game))
            }
            TextButton(onClick = onLiveScanToggle) {
                Text(
                    stringResource(
                        if (liveScanRunning) {
                            R.string.overlay_live_scan_on
                        } else {
                            R.string.overlay_live_scan
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun OverlayTeamSlot(
    championId: String?,
    role: String,
    isYou: Boolean,
    catalog: ChampionCatalog,
    language: String,
    onClick: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    val extended = LocalRiftExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(spacing.xxxl + spacing.xs)
            .clickable(onClick = onClick)
            .padding(vertical = spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RiftPortrait(
            painter = null,
            contentDescription = championId?.let { catalog.championName(it, language) },
            size = RiftPortraitSize.List,
            ringColor = if (championId != null) extended.ally.color else null,
            imagePath = championId?.let { catalog.champion(it)?.image },
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = championId?.let { catalog.championName(it, language) }
                    ?: roleLabel(role),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = roleLabel(role),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isYou) {
            RiftStatusBadge(text = stringResource(R.string.overlay_you), tone = RiftTone.Info)
        }
    }
}

@Composable
private fun OverlayPicksTab(
    catalog: ChampionCatalog,
    language: String,
    analysis: DraftAnalysis,
) {
    val spacing = LocalRiftSpacing.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item {
            OverlayDraftSummary(analysis)
        }
        itemsIndexed(analysis.recommendations, key = { _, item -> item.championId }) { index, recommendation ->
            OverlayPickCard(index + 1, catalog, language, recommendation)
        }
        item {
            OverlayCompositionSection(
                title = stringResource(R.string.overlay_ally_comp),
                report = analysis.allyComp,
            )
        }
        item {
            OverlayCompositionSection(
                title = stringResource(R.string.overlay_enemy_comp),
                report = analysis.enemyComp,
            )
        }
    }
}

@Composable
private fun OverlayDraftSummary(analysis: DraftAnalysis) {
    val spacing = LocalRiftSpacing.current
    val extended = LocalRiftExtendedColors.current
    val ally = (analysis.estimate.value * 100).roundToInt().coerceIn(35, 65)
    val enemy = 100 - ally
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.overlay_estimate),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "$ally%",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                Box(
                    modifier = Modifier
                        .weight(analysis.estimate.value.toFloat())
                        .fillMaxHeight()
                        .background(extended.ally.color),
                )
                Box(
                    modifier = Modifier
                        .weight((1.0 - analysis.estimate.value).toFloat())
                        .fillMaxHeight()
                        .background(extended.enemy.color),
                )
            }
            Text(
                text = stringResource(R.string.overlay_estimate_split, ally, enemy),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OverlayCompositionLine(
                title = stringResource(R.string.overlay_ally_comp),
                report = analysis.allyComp,
            )
            OverlayCompositionLine(
                title = stringResource(R.string.overlay_enemy_comp),
                report = analysis.enemyComp,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverlayCompositionLine(title: String, report: TeamCompReport) {
    val spacing = LocalRiftSpacing.current
    val profile = report.profile
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (profile.championCount == 0) {
            Text(
                text = stringResource(R.string.overlay_no_champions),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        Text(
            text = stringResource(
                R.string.overlay_ap_ad,
                (profile.apShare * 100).roundToInt(),
                (100 - profile.apShare * 100).roundToInt(),
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            OverlayMetric(stringResource(R.string.overlay_metric_frontline, profile.frontline.roundToInt()))
            OverlayMetric(stringResource(R.string.overlay_metric_engage, profile.engage.roundToInt()))
            OverlayMetric(stringResource(R.string.overlay_metric_cc, profile.cc.roundToInt()))
        }
        if (report.warnings.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                report.warnings.forEach { warning ->
                    RiftStatusBadge(
                        text = stringResource(overlayWarningRes(warning)),
                        tone = RiftTone.Warning,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlayMetric(text: String) {
    val spacing = LocalRiftSpacing.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
        )
    }
}

@Composable
private fun OverlayCompositionSection(title: String, report: TeamCompReport) {
    val spacing = LocalRiftSpacing.current
    val profile = report.profile
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            if (profile.championCount == 0) {
                Text(
                    text = stringResource(R.string.overlay_no_champions),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                return@Column
            }
            Text(
                text = stringResource(
                    R.string.overlay_ap_ad,
                    (profile.apShare * 100).roundToInt(),
                    (100 - profile.apShare * 100).roundToInt(),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            OverlayStatRow(stringResource(R.string.overlay_metric_frontline, profile.frontline.roundToInt()))
            OverlayStatRow(stringResource(R.string.overlay_metric_engage, profile.engage.roundToInt()))
            OverlayStatRow(stringResource(R.string.overlay_metric_cc, profile.cc.roundToInt()))
            OverlayStatRow(stringResource(R.string.overlay_metric_peel, profile.peel.roundToInt()))
            OverlayStatRow(stringResource(R.string.overlay_metric_waveclear, profile.waveclear.roundToInt()))
            if (report.warnings.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    report.warnings.forEach { warning ->
                        RiftStatusBadge(
                            text = stringResource(overlayWarningRes(warning)),
                            tone = RiftTone.Warning,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayStatRow(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun overlayWarningRes(warning: CompWarning): Int = when (warning) {
    CompWarning.FullAd -> R.string.overlay_warn_full_ad
    CompWarning.FullAp -> R.string.overlay_warn_full_ap
    CompWarning.NoFrontline -> R.string.overlay_warn_no_frontline
    CompWarning.NoEngage -> R.string.overlay_warn_no_engage
    CompWarning.LowCc -> R.string.overlay_warn_low_cc
}

@Composable
private fun OverlayPickCard(
    rank: Int,
    catalog: ChampionCatalog,
    language: String,
    recommendation: PickRecommendation,
) {
    val spacing = LocalRiftSpacing.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("#$rank", style = MaterialTheme.typography.labelMedium)
                RiftPortrait(
                    painter = null,
                    contentDescription = catalog.championName(recommendation.championId, language),
                    size = RiftPortraitSize.List,
                    imagePath = catalog.champion(recommendation.championId)?.image,
                )
                Text(
                    text = catalog.championName(recommendation.championId, language)
                        ?: recommendation.championId,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = recommendation.score.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            RiftScoreBar(score = recommendation.score)
            recommendation.reasons.take(2).forEach { reason ->
                RiftReasonChip(
                    text = ReasonRenderer.render(reason, language) { id ->
                        catalog.championName(id, language) ?: id
                    },
                    positive = true,
                )
            }
        }
    }
}

@Composable
private fun OverlayBuildTab(
    snapshot: RiftSnapshot,
    catalog: ChampionCatalog,
    language: String,
    board: DraftBoard,
    adaptive: AdaptiveBuildEngine,
) {
    val championId = board.myChampion()
    val spacing = LocalRiftSpacing.current
    if (championId == null) {
        OverlayEmpty(stringResource(R.string.overlay_no_pick))
        return
    }
    val champion = catalog.champion(championId) ?: return
    val base = snapshot.builds["$championId:${board.myRole}"]
    if (base == null) {
        OverlayEmpty(stringResource(R.string.overlay_no_pick))
        return
    }
    val enemies = board.enemies.mapNotNull { it.championId }.mapNotNull(catalog::champion)
    val adapted = remember(championId, board.enemies) { adaptive.adapt(base, champion, enemies) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        item {
            RiftSectionHeader(
                title = catalog.championName(championId, language) ?: championId,
                supportingText = roleLabel(board.myRole),
            )
            RiftStatusBadge(
                text = stringResource(
                    if (adapted.adjustments.isEmpty()) {
                        R.string.overlay_base_build
                    } else {
                        R.string.overlay_adjusted
                    },
                ),
                tone = if (adapted.adjustments.isEmpty()) RiftTone.Neutral else RiftTone.Info,
            )
        }
        item { OverlayBuildLine(stringResource(R.string.overlay_runes), catalog.runeName(adapted.build.runes.keystone, language)) }
        item {
            OverlayBuildLine(
                stringResource(R.string.overlay_core),
                adapted.build.items.core.joinToString(" → ") { catalog.itemName(it, language) },
            )
        }
        item {
            OverlayBuildLine(
                stringResource(R.string.overlay_boots),
                adapted.build.items.boots?.let { catalog.itemName(it, language) } ?: "-",
            )
        }
        if (adapted.build.items.situational.isNotEmpty()) {
            item {
                OverlayBuildLine(
                    stringResource(R.string.overlay_situational),
                    adapted.build.items.situational.joinToString(", ") { catalog.itemName(it, language) },
                )
            }
        }
        item {
            OverlayBuildLine(
                stringResource(R.string.overlay_skill_order),
                "${adapted.build.skillOrder.first3.joinToString(" > ")} · ${adapted.build.skillOrder.max.joinToString(" > ")}",
            )
        }
        item {
            OverlayBuildLine(
                stringResource(R.string.overlay_spells),
                adapted.build.spells.joinToString(" + ") { catalog.spellName(it, language) },
            )
        }
        items(adapted.adjustments) { adjustment ->
            Text(
                text = "• " + catalog.localized(adjustment.reason, language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Composable
private fun OverlayBuildLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(
                min = LocalRiftSpacing.current.xxxl + LocalRiftSpacing.current.xl,
            ),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun OverlayMatchupTab(
    snapshot: RiftSnapshot,
    catalog: ChampionCatalog,
    language: String,
    board: DraftBoard,
) {
    val myChampion = board.myChampion()
    val opponent = board.enemies.firstOrNull { it.role == board.myRole }?.championId
    if (myChampion == null || opponent == null) {
        OverlayEmpty(stringResource(R.string.overlay_no_matchup))
        return
    }
    val matchup = snapshot.matchups["${board.myRole}:$myChampion"]
        ?.vs
        ?.firstOrNull { it.id == opponent }
    val spacing = LocalRiftSpacing.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RiftPortrait(
                painter = null,
                contentDescription = catalog.championName(myChampion, language),
                size = RiftPortraitSize.Detail,
                imagePath = catalog.champion(myChampion)?.image,
            )
            Text("VS", style = MaterialTheme.typography.titleMedium)
            RiftPortrait(
                painter = null,
                contentDescription = catalog.championName(opponent, language),
                size = RiftPortraitSize.Detail,
                imagePath = catalog.champion(opponent)?.image,
            )
        }
        Text(
            text = (catalog.championName(myChampion, language) ?: myChampion) + " · " +
                (catalog.championName(opponent, language) ?: opponent),
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        matchup?.let {
            RiftStatusBadge(
                text = ratingLabel(it.rating),
                tone = when {
                    it.rating > 0 -> RiftTone.Success
                    it.rating < 0 -> RiftTone.Error
                    else -> RiftTone.Neutral
                },
            )
        }
        val enemy = catalog.champion(opponent)
        val tips = buildList {
            when {
                matchup == null || matchup.rating == 0 -> add(stringResource(R.string.overlay_tip_lane_even))
                matchup.rating > 0 -> add(stringResource(R.string.overlay_tip_lane_good))
                else -> add(stringResource(R.string.overlay_tip_lane_hard))
            }
            val tags = enemy?.tags
            if (tags != null) {
                if ((tags.cc ?: 0) >= 2) {
                    add(
                        stringResource(
                            R.string.overlay_tip_respect_cc,
                            catalog.championName(opponent, language) ?: opponent,
                        ),
                    )
                }
                if ((tags.healing ?: 0) >= 1) add(stringResource(R.string.overlay_tip_antiheal))
                when (tags.damage) {
                    "AP" -> add(stringResource(R.string.overlay_tip_magic_resist))
                    "AD" -> add(stringResource(R.string.overlay_tip_armor))
                }
            }
            if (size < 3) add(stringResource(R.string.overlay_tip_vision))
            if (size < 3) add(stringResource(R.string.overlay_tip_spikes))
        }
        Column(
            modifier = Modifier.testTag("overlay_matchup_tips"),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            tips.take(3).forEach { tip ->
                Text(
                    text = "• $tip",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun OverlayEmpty(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(LocalRiftSpacing.current.xl),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun OverlayPicker(
    catalog: ChampionCatalog,
    role: String?,
    currentChampion: String?,
    onFocusChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalRiftSpacing.current
    val language = LocalConfiguration.current.locales[0].language
    var query by rememberSaveable { mutableStateOf("") }
    var filterRole by rememberSaveable { mutableStateOf(role) }
    val results = catalog.search(query, filterRole, null)
    Column(
        modifier = modifier.padding(horizontal = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.overlay_pick_champion),
                style = MaterialTheme.typography.titleSmall,
            )
            if (currentChampion != null) {
                TextButton(onClick = onClear) {
                    Text(stringResource(R.string.overlay_clear))
                }
            }
        }
        RiftSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(R.string.overlay_search),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { onFocusChange(it.isFocused) },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            item {
                RiftFilterChip(
                    text = stringResource(R.string.overlay_all),
                    selected = filterRole == null,
                    onClick = { filterRole = null },
                )
            }
            items(DraftBoard.ROLE_ORDER) { option ->
                RiftFilterChip(
                    text = roleLabel(option),
                    selected = filterRole == option,
                    onClick = { filterRole = option },
                )
            }
        }
        if (results.isEmpty()) {
            RiftEmptyState(
                title = stringResource(R.string.overlay_no_pick),
                message = stringResource(R.string.overlay_search),
                icon = painterResource(RiftIcons.Search),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                gridItems(results, key = { it.id }) { champion ->
                    Column(
                        modifier = Modifier
                            .clickable { onSelect(champion.id) }
                            .padding(spacing.xxs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        RiftPortrait(
                            painter = null,
                            contentDescription = null,
                            size = RiftPortraitSize.Picker,
                            imagePath = champion.image,
                        )
                        Text(
                            text = catalog.championName(champion.id, language) ?: champion.name,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun roleLabel(role: String): String = stringResource(
    when (role) {
        "baron" -> R.string.role_baron
        "jungle" -> R.string.role_jungle
        "mid" -> R.string.role_mid
        "dragon" -> R.string.role_dragon
        "support" -> R.string.role_support
        else -> R.string.overlay_all
    },
)

@Composable
private fun ratingLabel(rating: Int): String = stringResource(
    when {
        rating >= 2 -> R.string.overlay_rating_strong
        rating == 1 -> R.string.overlay_rating_favored
        rating == 0 -> R.string.overlay_rating_even
        rating == -1 -> R.string.overlay_rating_hard
        else -> R.string.overlay_rating_very_hard
    },
)
