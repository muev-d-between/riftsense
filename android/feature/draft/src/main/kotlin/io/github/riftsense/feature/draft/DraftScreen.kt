package io.github.riftsense.feature.draft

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftEmptyState
import io.github.riftsense.core.designsystem.component.RiftFilterChip
import io.github.riftsense.core.designsystem.component.RiftPortrait
import io.github.riftsense.core.designsystem.component.RiftPortraitSize
import io.github.riftsense.core.designsystem.component.RiftReasonChip
import io.github.riftsense.core.designsystem.component.RiftScoreBar
import io.github.riftsense.core.designsystem.component.RiftSearchField
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftTeam
import io.github.riftsense.core.designsystem.component.RiftTeamSlot
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftExtendedColors
import io.github.riftsense.core.designsystem.theme.LocalRiftShapes
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.engine.AdaptiveBuildEngine
import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.CompWarning
import io.github.riftsense.core.engine.CounterPick
import io.github.riftsense.core.engine.DraftAnalysis
import io.github.riftsense.core.engine.DraftEngine
import io.github.riftsense.core.engine.DraftTarget
import io.github.riftsense.core.engine.DraftReason
import io.github.riftsense.core.engine.PickRecommendation
import io.github.riftsense.core.engine.ReasonRenderer
import io.github.riftsense.core.engine.TeamCompReport
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.RiftSnapshot
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DraftScreen(
    snapshot: RiftSnapshot,
    catalog: ChampionCatalog,
    modifier: Modifier = Modifier,
    initialBoard: DraftBoard = DraftBoard(),
    initialFirstVisibleItemIndex: Int = 0,
    defaultRole: String = "mid",
    initialPool: Set<String> = emptySet(),
) {
    val spacing = LocalRiftSpacing.current
    val language = LocalConfiguration.current.locales[0].language
    val engine = remember(snapshot) { DraftEngine(snapshot) }
    val adaptive = remember(snapshot) { AdaptiveBuildEngine(snapshot) }
    var board by remember {
        mutableStateOf(
            if (initialBoard == DraftBoard()) {
                DraftBoard(myRole = defaultRole, championPool = initialPool)
            } else {
                initialBoard
            },
        )
    }
    var pickerTarget by remember { mutableStateOf<DraftTarget?>(null) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex)
    val analysis = remember(board) { engine.analyze(board.toEngineState()) }
    val enemyChampions = remember(board.enemies) {
        board.enemies.mapNotNull { it.championId }
            .mapNotNull { catalog.champion(it) }
    }

    pickerTarget?.let { target ->
        ChampionPickerSheet(
            catalog = catalog,
            language = language,
            target = target,
            role = board.slot(target)?.role,
            currentChampion = board.championAt(target),
            pool = board.championPool,
            onSelect = { championId ->
                board = board.select(target, championId)
                pickerTarget = null
            },
            onClear = {
                board = board.clear(target)
                pickerTarget = null
            },
            onTogglePool = { championId -> board = board.togglePool(championId) },
            onDismiss = { pickerTarget = null },
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("draft_list"),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.md,
            bottom = spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.draft_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = {
                        board = DraftBoard(
                            myRole = board.myRole,
                            championPool = board.championPool,
                        )
                    },
                ) {
                    Text(stringResource(R.string.reset))
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.my_role),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(
                modifier = Modifier.padding(top = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(DraftBoard.ROLE_ORDER) { role ->
                    RiftFilterChip(
                        text = roleLabel(role),
                        selected = board.myRole == role,
                        onClick = { board = board.withRole(role) },
                        modifier = Modifier.testTag("draft_role_$role"),
                    )
                }
            }
        }
        item {
            RiftSectionHeader(title = stringResource(R.string.allies))
        }
        itemsIndexed(board.allies, key = { _, slot -> "ally-${slot.role}" }) { index, slot ->
            val championId = slot.championId
            RiftTeamSlot(
                name = championId?.let { catalog.championName(it, language) },
                role = roleLabel(slot.role),
                team = RiftTeam.Ally,
                onClick = { pickerTarget = DraftTarget.Ally(index) },
                isYou = slot.role == board.myRole,
                isYouLabel = stringResource(R.string.you),
                modifier = Modifier.testTag("ally_slot_$index"),
                imagePath = championId?.let { catalog.champion(it)?.image },
            )
        }
        item {
            RiftSectionHeader(title = stringResource(R.string.enemies))
        }
        itemsIndexed(board.enemies, key = { _, slot -> "enemy-${slot.role}" }) { index, slot ->
            val championId = slot.championId
            RiftTeamSlot(
                name = championId?.let { catalog.championName(it, language) },
                role = roleLabel(slot.role),
                team = RiftTeam.Enemy,
                onClick = { pickerTarget = DraftTarget.Enemy(index) },
                modifier = Modifier.testTag("enemy_slot_$index"),
                imagePath = championId?.let { catalog.champion(it)?.image },
            )
        }
        item {
            RiftSectionHeader(title = stringResource(R.string.bans))
            FlowRow(
                modifier = Modifier.padding(top = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                board.bans.forEachIndexed { index, championId ->
                    BanTile(
                        index = index,
                        championId = championId,
                        catalog = catalog,
                        language = language,
                        onClick = { pickerTarget = DraftTarget.Ban(index) },
                    )
                }
            }
        }
        item {
            EstimateCard(analysis)
        }
        item {
            RiftSectionHeader(title = stringResource(R.string.recommended_picks))
        }
        itemsIndexed(analysis.recommendations, key = { _, item -> item.championId }) { index, recommendation ->
            RecommendationCard(
                rank = index + 1,
                catalog = catalog,
                language = language,
                recommendation = recommendation,
            )
        }
        if (analysis.counters.isNotEmpty()) {
            item {
                CountersCard(catalog, language, analysis.counters)
            }
        }
        item {
            TeamCompCard(
                titleRes = R.string.ally_comp,
                report = analysis.allyComp,
            )
        }
        item {
            TeamCompCard(
                titleRes = R.string.enemy_comp,
                report = analysis.enemyComp,
            )
        }
        item {
            YourBuildCard(
                snapshot = snapshot,
                catalog = catalog,
                language = language,
                board = board,
                enemyChampions = enemyChampions,
                adaptive = adaptive,
            )
        }
        item {
            Text(
                text = stringResource(R.string.patch_footer, snapshot.patch),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.sm),
            )
        }
    }
}

@Composable
private fun BanTile(
    index: Int,
    championId: String?,
    catalog: ChampionCatalog,
    language: String,
    onClick: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    Box(
        modifier = Modifier
            .size(spacing.xxxl)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .testTag("ban_slot_$index"),
        contentAlignment = Alignment.Center,
    ) {
        if (championId == null) {
            Icon(
                painter = painterResource(RiftIcons.Add),
                contentDescription = stringResource(R.string.ban_slot, index + 1),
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

@Composable
private fun EstimateCard(analysis: DraftAnalysis) {
    val spacing = LocalRiftSpacing.current
    val extended = LocalRiftExtendedColors.current
    val ally = (analysis.estimate.value * 100).roundToInt().coerceIn(35, 65)
    val enemy = 100 - ally
    RiftCard {
        RiftSectionHeader(
            title = stringResource(R.string.draft_estimate),
            supportingText = stringResource(R.string.draft_estimate_note),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.sm)
                .clip(LocalRiftShapes.current.full)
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
            text = stringResource(R.string.estimate_split, ally, enemy),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RecommendationCard(
    rank: Int,
    catalog: ChampionCatalog,
    language: String,
    recommendation: PickRecommendation,
) {
    var expanded by rememberSaveable(recommendation.championId) { mutableStateOf(false) }
    val spacing = LocalRiftSpacing.current
    RiftCard(
        modifier = Modifier.testTag("recommendation_${recommendation.championId}"),
        onClick = { expanded = !expanded },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            RiftPortrait(
                painter = null,
                contentDescription = catalog.championName(recommendation.championId, language),
                size = RiftPortraitSize.Picker,
                imagePath = catalog.champion(recommendation.championId)?.image,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = catalog.championName(recommendation.championId, language) ?: recommendation.championId,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = roleLabel(recommendation.role),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = recommendation.score.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        RiftScoreBar(score = recommendation.score)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            recommendation.reasons.take(3).forEach { reason ->
                RiftReasonChip(
                    text = ReasonRenderer.render(reason, language) { id ->
                        catalog.championName(id, language) ?: id
                    },
                    positive = reason.code != io.github.riftsense.core.engine.ReasonCode.MetaWeak,
                )
            }
        }
        if (expanded) {
            BreakdownRow(stringResource(R.string.breakdown_meta), recommendation.breakdown.meta)
            BreakdownRow(stringResource(R.string.breakdown_lane), recommendation.breakdown.lane)
            BreakdownRow(stringResource(R.string.breakdown_team), recommendation.breakdown.team)
            BreakdownRow(stringResource(R.string.breakdown_synergy), recommendation.breakdown.synergy)
            BreakdownRow(stringResource(R.string.breakdown_comp), recommendation.breakdown.compFit)
            BreakdownRow(stringResource(R.string.breakdown_pool), recommendation.breakdown.pool)
        }
    }
}


@Composable
private fun BreakdownRow(label: String, value: Double) {
    val spacing = LocalRiftSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                text = String.format(Locale.US, "%+.2f", value),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { ((value + 1.0) / 2.0).coerceIn(0.0, 1.0).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.xs),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
    }
}

@Composable
private fun CountersCard(
    catalog: ChampionCatalog,
    language: String,
    counters: List<CounterPick>,
) {
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.counter_picks))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(LocalRiftSpacing.current.sm)) {
            items(counters, key = { it.championId }) { counter ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(max = LocalRiftSpacing.current.xxxl + LocalRiftSpacing.current.xl),
                ) {
                    RiftPortrait(
                        painter = null,
                        contentDescription = catalog.championName(counter.championId, language),
                        size = RiftPortraitSize.Picker,
                        imagePath = catalog.champion(counter.championId)?.image,
                    )
                    Text(
                        text = catalog.championName(counter.championId, language) ?: counter.championId,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = String.format(Locale.US, "+%.1f%%", counter.delta * 100),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamCompCard(titleRes: Int, report: TeamCompReport) {
    val spacing = LocalRiftSpacing.current
    RiftCard {
        RiftSectionHeader(title = stringResource(titleRes))
        if (report.profile.championCount == 0) {
            Text(
                text = stringResource(R.string.no_champions_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@RiftCard
        }
        Text(
            text = stringResource(
                R.string.ap_ad_format,
                (report.profile.apShare * 100).roundToInt(),
                (100 - report.profile.apShare * 100).roundToInt(),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        StatRow(stringResource(R.string.frontline), report.profile.frontline)
        StatRow(stringResource(R.string.engage), report.profile.engage)
        StatRow(stringResource(R.string.cc), report.profile.cc)
        StatRow(stringResource(R.string.peel), report.profile.peel)
        StatRow(stringResource(R.string.waveclear), report.profile.waveclear)
        if (report.warnings.isNotEmpty()) {
            Text(
                text = stringResource(R.string.warnings),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = spacing.xs),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                report.warnings.forEach { warning ->
                    RiftStatusBadge(
                        text = stringResource(warningLabelRes(warning)),
                        tone = RiftTone.Warning,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(
            text = value.roundToInt().toString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun YourBuildCard(
    snapshot: RiftSnapshot,
    catalog: ChampionCatalog,
    language: String,
    board: DraftBoard,
    enemyChampions: List<Champion>,
    adaptive: AdaptiveBuildEngine,
) {
    val championId = board.myChampion()
    val spacing = LocalRiftSpacing.current
    if (championId == null) {
        RiftCard {
            RiftSectionHeader(title = stringResource(R.string.your_build))
            Text(
                text = stringResource(R.string.pick_you_for_build),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    val champion = catalog.champion(championId) ?: return
    val base = snapshot.builds["$championId:${board.myRole}"]
    if (base == null) {
        RiftCard {
            RiftSectionHeader(title = stringResource(R.string.your_build))
            Text(
                text = stringResource(R.string.no_build_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    val adapted = remember(championId, board.myRole, board.enemies) {
        adaptive.adapt(base, champion, enemyChampions)
    }
    RiftCard(modifier = Modifier.testTag("your_build_card")) {
        RiftSectionHeader(
            title = stringResource(R.string.your_build),
            supportingText = catalog.championName(championId, language),
        )
        RiftStatusBadge(
            text = stringResource(
                if (adapted.adjustments.isEmpty()) R.string.base_build else R.string.adjusted,
            ),
            tone = if (adapted.adjustments.isEmpty()) RiftTone.Neutral else RiftTone.Info,
        )
        Text(
            text = stringResource(R.string.build_runes) + ": " +
                catalog.runeName(adapted.build.runes.keystone, language),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = stringResource(R.string.build_core) + ": " +
                adapted.build.items.core.joinToString(", ") { catalog.itemName(it, language) },
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = stringResource(R.string.build_boots) + ": " +
                (adapted.build.items.boots?.let { catalog.itemName(it, language) } ?: "-"),
            style = MaterialTheme.typography.bodySmall,
        )
        if (adapted.build.items.situational.isNotEmpty()) {
            Text(
                text = stringResource(R.string.build_situational) + ": " +
                    adapted.build.items.situational.joinToString(", ") { catalog.itemName(it, language) },
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(
            text = stringResource(R.string.build_spells) + ": " +
                adapted.build.spells.joinToString(" + ") { catalog.spellName(it, language) },
            style = MaterialTheme.typography.bodySmall,
        )
        adapted.adjustments.forEach { adjustment ->
            Text(
                text = "• " + catalog.localized(adjustment.reason, language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = spacing.xxs),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChampionPickerSheet(
    catalog: ChampionCatalog,
    language: String,
    target: DraftTarget,
    role: String?,
    currentChampion: String?,
    pool: Set<String>,
    onSelect: (String) -> Unit,
    onClear: () -> Unit,
    onTogglePool: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    var query by rememberSaveable { mutableStateOf("") }
    var filterRole by rememberSaveable { mutableStateOf(role) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val results = catalog.search(query, filterRole, null)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.78f)
                .padding(horizontal = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.pick_champion),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    role?.let {
                        Text(
                            text = stringResource(R.string.pick_for_role, roleLabel(it)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (currentChampion != null) {
                    TextButton(onClick = onClear) {
                        Text(stringResource(R.string.remove))
                    }
                }
            }
            RiftSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.search_champions),
                modifier = Modifier.testTag("draft_picker_search"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                item {
                    RiftFilterChip(
                        text = stringResource(R.string.all),
                        selected = filterRole == null,
                        onClick = { filterRole = null },
                        modifier = Modifier.testTag("draft_picker_role_all"),
                    )
                }
                items(DraftBoard.ROLE_ORDER) { option ->
                    RiftFilterChip(
                        text = roleLabel(option),
                        selected = filterRole == option,
                        onClick = { filterRole = option },
                        modifier = Modifier.testTag("draft_picker_role_$option"),
                    )
                }
            }
            if (results.isEmpty()) {
                RiftEmptyState(
                    title = stringResource(R.string.search_no_results),
                    message = stringResource(R.string.empty_draft_message),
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
                        PickerChampionTile(
                            champion = champion,
                            catalog = catalog,
                            language = language,
                            inPool = champion.id in pool,
                            onClick = { onSelect(champion.id) },
                            onTogglePool = { onTogglePool(champion.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerChampionTile(
    champion: Champion,
    catalog: ChampionCatalog,
    language: String,
    inPool: Boolean,
    onClick: () -> Unit,
    onTogglePool: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(spacing.xxs)
                .testTag("picker_champion_${champion.id}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
            RiftPortrait(
                painter = null,
                contentDescription = catalog.championName(champion.id, language),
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
        IconButton(
            onClick = onTogglePool,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(spacing.xl),
        ) {
            Icon(
                painter = painterResource(RiftIcons.Star),
                contentDescription = stringResource(R.string.pool),
                tint = if (inPool) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(spacing.lg),
            )
        }
    }
}
