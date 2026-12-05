package io.github.riftsense.feature.champions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftEmptyState
import io.github.riftsense.core.designsystem.component.RiftPortrait
import io.github.riftsense.core.designsystem.component.RiftPortraitSize
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.component.RiftSegmentedSelector
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftTierBadge
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.MatchupEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChampionDetailScreen(
    catalog: ChampionCatalog,
    championId: String,
    initialRole: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val champion = catalog.champion(championId)
    val spacing = LocalRiftSpacing.current
    val language = LocalConfiguration.current.locales[0].language

    if (champion == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(spacing.xl),
            verticalArrangement = Arrangement.Center,
        ) {
            RiftEmptyState(
                title = stringResource(R.string.no_champions_title),
                message = stringResource(R.string.no_champions_message),
                icon = painterResource(RiftIcons.Search),
            )
        }
        return
    }

    var role by rememberSaveable(championId) {
        mutableStateOf(initialRole?.takeIf { it in champion.roles } ?: champion.roles.firstOrNull() ?: "mid")
    }
    var tab by rememberSaveable(championId) { mutableIntStateOf(0) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.champion_detail_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(RiftIcons.Back),
                            contentDescription = stringResource(R.string.back_description),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("champion_detail_list"),
            contentPadding = PaddingValues(
                start = spacing.lg,
                end = spacing.lg,
                top = spacing.md,
                bottom = spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            item {
                ChampionHeader(
                    champion = champion,
                    catalog = catalog,
                    role = role,
                    language = language,
                )
            }
            if (champion.roles.size > 1) {
                item {
                    RiftSegmentedSelector(
                        options = champion.roles.map { roleLabel(it) },
                        selectedIndex = champion.roles.indexOf(role).coerceAtLeast(0),
                        onSelect = { role = champion.roles[it] },
                    )
                }
            }
            item {
                PrimaryTabRow(
                    selectedTabIndex = tab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    listOf(
                        stringResource(R.string.build_tab),
                        stringResource(R.string.matchups_tab),
                        stringResource(R.string.tips_tab),
                    ).forEachIndexed { index, label ->
                        Tab(
                            selected = tab == index,
                            onClick = { tab = index },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                        )
                    }
                }
            }
            when (tab) {
                0 -> buildItems(catalog, champion, role, language)
                1 -> matchupItems(catalog, champion, role, language)
                else -> item {
                    RiftEmptyState(
                        title = stringResource(R.string.no_tips_title),
                        message = stringResource(R.string.no_tips_message),
                        icon = painterResource(RiftIcons.Info),
                    )
                }
            }
            item {
                Text(
                    text = stringResource(R.string.tier_list_footer, catalog.patch, catalog.generatedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = spacing.sm),
                )
            }
        }
    }
}

@Composable
private fun ChampionHeader(
    champion: Champion,
    catalog: ChampionCatalog,
    role: String,
    language: String,
) {
    val spacing = LocalRiftSpacing.current
    val tier = catalog.tierFor(champion.id, role)?.let(::tierFromLabel)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RiftPortrait(
            painter = null,
            contentDescription = catalog.localized(
                LocalizedName(champion.name, champion.arabicName),
                language,
            ),
            size = RiftPortraitSize.Hero,
            ringColor = MaterialTheme.colorScheme.primary,
            imagePath = champion.image,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = catalog.localized(LocalizedName(champion.name, champion.arabicName), language),
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = (champion.roles.map { roleLabel(it) } + champion.classes.map { classLabel(it) })
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                if (tier != null) {
                    RiftTierBadge(tier = tier)
                }
                RiftStatusBadge(
                    text = stringResource(R.string.champion_unverified),
                    tone = RiftTone.Neutral,
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.buildItems(
    catalog: ChampionCatalog,
    champion: Champion,
    role: String,
    language: String,
) {
    val build = catalog.buildFor(champion.id, role)
    if (build == null) {
        item {
            RiftEmptyState(
                title = stringResource(R.string.no_build_title),
                message = stringResource(R.string.no_build_message),
                icon = painterResource(RiftIcons.Layers),
            )
        }
        return
    }

    item { RunesCard(catalog, build, language) }
    item { CoreItemsCard(catalog, build, language) }
    item { BootsCard(catalog, build, language) }
    item { SituationalCard(catalog, build, language) }
    item { SkillOrderCard(catalog, build, language) }
    item { SpellsCard(catalog, build, language) }
}

@Composable
private fun RunesCard(catalog: ChampionCatalog, build: Build, language: String) {
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.section_runes))
        Text(
            text = stringResource(
                R.string.runes_value,
                catalog.runeName(build.runes.keystone, language),
                build.runes.secondary.joinToString(" · ") { catalog.runeName(it, language) },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CoreItemsCard(catalog: ChampionCatalog, build: Build, language: String) {
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.section_core_items))
        build.items.core.forEachIndexed { index, itemId ->
            Text(
                text = stringResource(
                    R.string.core_item_format,
                    index + 1,
                    catalog.itemName(itemId, language),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun BootsCard(catalog: ChampionCatalog, build: Build, language: String) {
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.section_boots_enchant))
        Text(
            text = stringResource(
                R.string.boots_format,
                build.items.boots?.let { catalog.itemName(it, language) }
                    ?: stringResource(R.string.no_data_label),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = build.items.enchant?.takeIf { it.isNotBlank() }?.let {
                stringResource(R.string.enchant_format, catalog.itemName(it, language))
            } ?: stringResource(R.string.enchant_none),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SituationalCard(catalog: ChampionCatalog, build: Build, language: String) {
    if (build.items.situational.isEmpty()) return
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.section_situational))
        build.items.situational.forEach { itemId ->
            Text(
                text = catalog.itemName(itemId, language),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun SkillOrderCard(catalog: ChampionCatalog, build: Build, language: String) {
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.section_skill_order))
        Text(
            text = stringResource(
                R.string.first_three_format,
                build.skillOrder.first3.joinToString(" > "),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(
                R.string.max_order_format,
                build.skillOrder.max.joinToString(" > "),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SpellsCard(catalog: ChampionCatalog, build: Build, language: String) {
    RiftCard {
        RiftSectionHeader(title = stringResource(R.string.section_spells))
        Text(
            text = build.spells.joinToString(" + ") { catalog.spellName(it, language) },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.matchupItems(
    catalog: ChampionCatalog,
    champion: Champion,
    role: String,
    language: String,
) {
    val best = catalog.bestMatchups(champion.id, role)
    val worst = catalog.worstMatchups(champion.id, role)
    if (best.isEmpty() && worst.isEmpty()) {
        item {
            RiftEmptyState(
                title = stringResource(R.string.no_matchups_title),
                message = stringResource(R.string.no_matchups_message),
                icon = painterResource(RiftIcons.TrendDown),
            )
        }
        return
    }
    if (best.isNotEmpty()) {
        item {
            RiftCard {
                RiftSectionHeader(title = stringResource(R.string.best_against))
                best.forEach { entry ->
                    MatchupRow(catalog, entry, language)
                }
            }
        }
    }
    if (worst.isNotEmpty()) {
        item {
            RiftCard {
                RiftSectionHeader(title = stringResource(R.string.worst_against))
                worst.forEach { entry ->
                    MatchupRow(catalog, entry, language)
                }
            }
        }
    }
}

@Composable
private fun MatchupRow(catalog: ChampionCatalog, entry: MatchupEntry, language: String) {
    val spacing = LocalRiftSpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RiftPortrait(
            painter = null,
            contentDescription = catalog.championName(entry.id, language),
            size = RiftPortraitSize.List,
            imagePath = catalog.champion(entry.id)?.image,
        )
        Text(
            text = catalog.championName(entry.id, language) ?: entry.id,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        RiftStatusBadge(
            text = stringResource(ratingLabel(entry.rating)),
            tone = ratingTone(entry.rating),
        )
    }
}

private fun ratingLabel(rating: Int): Int = when {
    rating >= 2 -> R.string.rating_strong
    rating == 1 -> R.string.rating_favored
    rating == 0 -> R.string.rating_even
    rating == -1 -> R.string.rating_hard
    else -> R.string.rating_very_hard
}

private fun ratingTone(rating: Int): RiftTone = when {
    rating > 0 -> RiftTone.Success
    rating < 0 -> RiftTone.Error
    else -> RiftTone.Neutral
}
