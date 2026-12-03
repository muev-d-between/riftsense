package io.github.riftsense.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.riftsense.R
import io.github.riftsense.core.designsystem.R as DesignR
import io.github.riftsense.core.designsystem.component.RiftButton
import io.github.riftsense.core.designsystem.component.RiftButtonVariant
import io.github.riftsense.core.designsystem.component.RiftCard
import io.github.riftsense.core.designsystem.component.RiftDataFooter
import io.github.riftsense.core.designsystem.component.RiftDestination
import io.github.riftsense.core.designsystem.component.RiftEmptyState
import io.github.riftsense.core.designsystem.component.RiftErrorState
import io.github.riftsense.core.designsystem.component.RiftFilterChip
import io.github.riftsense.core.designsystem.component.RiftNavigationSuite
import io.github.riftsense.core.designsystem.component.RiftOfflineBanner
import io.github.riftsense.core.designsystem.component.RiftPortrait
import io.github.riftsense.core.designsystem.component.RiftPortraitSize
import io.github.riftsense.core.designsystem.component.RiftRadioRow
import io.github.riftsense.core.designsystem.component.RiftReasonChip
import io.github.riftsense.core.designsystem.component.RiftScoreBar
import io.github.riftsense.core.designsystem.component.RiftSearchField
import io.github.riftsense.core.designsystem.component.RiftSectionHeader
import io.github.riftsense.core.designsystem.component.RiftSegmentedSelector
import io.github.riftsense.core.designsystem.component.RiftSkeleton
import io.github.riftsense.core.designsystem.component.RiftSnackbar
import io.github.riftsense.core.designsystem.component.RiftStatusBadge
import io.github.riftsense.core.designsystem.component.RiftSwitchRow
import io.github.riftsense.core.designsystem.component.RiftTabs
import io.github.riftsense.core.designsystem.component.RiftTeam
import io.github.riftsense.core.designsystem.component.RiftTeamSlot
import io.github.riftsense.core.designsystem.component.RiftTier
import io.github.riftsense.core.designsystem.component.RiftTierBadge
import io.github.riftsense.core.designsystem.component.RiftTone
import io.github.riftsense.core.designsystem.theme.LocalRiftExtendedColors
import io.github.riftsense.core.designsystem.theme.LocalRiftShapes
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.designsystem.theme.RiftOverlay
import io.github.riftsense.core.designsystem.theme.RiftRadii

@Composable
fun DesignCatalogScreen(
    section: CatalogSection,
    language: CatalogLanguage,
    fontScale: Float,
    modifier: Modifier = Modifier,
    controls: @Composable () -> Unit = {},
) {
    CatalogLocale(language = language, fontScale = fontScale) {
        val spacing = LocalRiftSpacing.current
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = spacing.lg,
                        vertical = spacing.md,
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = stringResource(R.string.catalog_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(section.titleRes),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    controls()
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = spacing.lg,
                            vertical = spacing.sm,
                        ),
                    verticalArrangement = Arrangement.spacedBy(spacing.lg),
                ) {
                    CatalogSectionContent(section)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignCatalogControls(
    section: CatalogSection,
    language: CatalogLanguage,
    fontScale: Float,
    onSectionChange: (CatalogSection) -> Unit,
    onLanguageChange: (CatalogLanguage) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalRiftSpacing.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            RiftFilterChip(
                text = stringResource(R.string.catalog_language_english),
                selected = language == CatalogLanguage.English,
                onClick = { onLanguageChange(CatalogLanguage.English) },
            )
            RiftFilterChip(
                text = stringResource(R.string.catalog_language_arabic),
                selected = language == CatalogLanguage.Arabic,
                onClick = { onLanguageChange(CatalogLanguage.Arabic) },
            )
            RiftFilterChip(
                text = stringResource(R.string.catalog_scale_100),
                selected = fontScale == 1f,
                onClick = { onFontScaleChange(1f) },
            )
            RiftFilterChip(
                text = stringResource(R.string.catalog_scale_130),
                selected = fontScale == 1.3f,
                onClick = { onFontScaleChange(1.3f) },
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            CatalogSection.entries.forEach { catalogSection ->
                RiftFilterChip(
                    text = stringResource(catalogSection.labelRes),
                    selected = section == catalogSection,
                    onClick = { onSectionChange(catalogSection) },
                )
            }
        }
    }
}

@Composable
private fun CatalogSectionContent(section: CatalogSection) {
    when (section) {
        CatalogSection.Foundations -> FoundationsSection()
        CatalogSection.Actions -> ActionsSection()
        CatalogSection.Inputs -> InputsSection()
        CatalogSection.DataDisplay -> DataSection()
        CatalogSection.States -> StatesSection()
        CatalogSection.Overlay -> OverlaySection()
    }
}

@Composable
private fun CatalogGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    val spacing = LocalRiftSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@Composable
private fun FoundationsSection() {
    val spacing = LocalRiftSpacing.current
    val extended = LocalRiftExtendedColors.current
    CatalogGroup(stringResource(R.string.catalog_colors_title)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            ColorSwatch(stringResource(R.string.catalog_primary), MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
            ColorSwatch(stringResource(R.string.catalog_secondary), MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
            ColorSwatch(stringResource(R.string.catalog_tertiary), MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
            ColorSwatch(stringResource(R.string.catalog_surface), MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurface)
            ColorSwatch(stringResource(R.string.catalog_positive), extended.positive.color, extended.positive.onColor)
            ColorSwatch(stringResource(R.string.catalog_warning), extended.warning.color, extended.warning.onColor)
        }
    }
    CatalogGroup(stringResource(R.string.catalog_typography_title)) {
        Text("RiftSense", style = MaterialTheme.typography.displaySmall)
        Text(stringResource(R.string.catalog_type_sample), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.catalog_card_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.catalog_card_body), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.catalog_badge_patch), style = MaterialTheme.typography.labelSmall)
    }
    CatalogGroup(stringResource(R.string.catalog_spacing_title)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.Bottom,
        ) {
            listOf(spacing.xs, spacing.sm, spacing.md, spacing.lg, spacing.xl, spacing.xxl).forEach { size ->
                Box(
                    Modifier
                        .width(size)
                        .height(spacing.lg)
                        .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.extraSmall),
                )
            }
        }
    }
    CatalogGroup(stringResource(R.string.catalog_shapes_title)) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            listOf(
                MaterialTheme.shapes.extraSmall,
                MaterialTheme.shapes.small,
                MaterialTheme.shapes.medium,
                MaterialTheme.shapes.large,
                LocalRiftShapes.current.largeIncreased,
                MaterialTheme.shapes.extraLarge,
            ).forEach { shape ->
                Box(
                    Modifier
                        .size(spacing.xxl)
                        .background(MaterialTheme.colorScheme.primaryContainer, shape),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActionsSection() {
    val spacing = LocalRiftSpacing.current
    val portrait = painterResource(R.drawable.ic_launcher_foreground)
    CatalogGroup(stringResource(R.string.catalog_start_overlay)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            RiftButton(stringResource(R.string.catalog_start_overlay), {})
            RiftButton(stringResource(R.string.catalog_launch_game), {}, variant = RiftButtonVariant.Tonal)
            RiftButton(stringResource(R.string.catalog_analyze), {}, variant = RiftButtonVariant.Outlined)
            RiftButton(stringResource(R.string.catalog_disabled), {}, enabled = false)
        }
    }
    RiftCard {
        RiftSectionHeader(
            title = stringResource(R.string.catalog_card_title),
            supportingText = stringResource(R.string.catalog_card_body),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            RiftStatusBadge(stringResource(R.string.catalog_badge_community), RiftTone.Info)
            RiftStatusBadge(stringResource(R.string.catalog_badge_patch), RiftTone.Neutral)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            RiftReasonChip(stringResource(R.string.catalog_reason_positive), positive = true)
            RiftReasonChip(stringResource(R.string.catalog_reason_negative), positive = false)
        }
    }
    CatalogGroup(stringResource(R.string.catalog_filter_mid)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            RiftFilterChip(stringResource(R.string.catalog_filter_baron), false, {})
            RiftFilterChip(stringResource(R.string.catalog_filter_mid), true, {})
            RiftFilterChip(stringResource(R.string.catalog_filter_support), false, {})
        }
    }
    CatalogGroup(stringResource(R.string.catalog_tier_title)) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            RiftTier.entries.forEach { RiftTierBadge(it) }
        }
    }
    CatalogGroup(stringResource(R.string.catalog_score_title)) {
        RiftScoreBar(score = 75)
    }
    CatalogGroup(stringResource(R.string.catalog_champion_ahri)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RiftPortrait(portrait, stringResource(R.string.catalog_champion_ahri), RiftPortraitSize.Picker)
            RiftPortrait(null, null, RiftPortraitSize.Detail)
            RiftTeamSlot(
                name = stringResource(R.string.catalog_champion_ahri),
                role = stringResource(R.string.catalog_role_mid),
                team = RiftTeam.Ally,
                isYou = true,
                portrait = portrait,
                isYouLabel = stringResource(R.string.catalog_you),
                onClick = {},
                modifier = Modifier.weight(1f),
            )
        }
        RiftTeamSlot(
            name = stringResource(R.string.catalog_champion_yasuo),
            role = stringResource(R.string.catalog_role_mid),
            team = RiftTeam.Enemy,
            portrait = portrait,
            onClick = {},
        )
        RiftTeamSlot(
            name = null,
            role = stringResource(R.string.catalog_empty_slot),
            team = RiftTeam.Ally,
            onClick = {},
        )
    }
}

@Composable
private fun InputsSection() {
    val spacing = LocalRiftSpacing.current
    var query by remember { mutableStateOf("") }
    var roleIndex by remember { mutableIntStateOf(1) }
    var wifi by remember { mutableStateOf(true) }
    var arabic by remember { mutableStateOf(false) }
    var tabIndex by remember { mutableIntStateOf(0) }
    val destinations = listOf(
        RiftDestination(stringResource(R.string.catalog_nav_home), RiftIcons.Home),
        RiftDestination(stringResource(R.string.catalog_nav_champions), RiftIcons.Grid),
        RiftDestination(stringResource(R.string.catalog_nav_draft), RiftIcons.Layers),
        RiftDestination(stringResource(R.string.catalog_nav_settings), RiftIcons.Settings),
    )

    CatalogGroup(stringResource(R.string.catalog_search_placeholder)) {
        RiftSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(R.string.catalog_search_placeholder),
        )
    }
    CatalogGroup(stringResource(R.string.catalog_role_selector)) {
        RiftSegmentedSelector(
            options = listOf(
                stringResource(R.string.catalog_filter_baron),
                stringResource(R.string.catalog_filter_mid),
                stringResource(R.string.catalog_filter_support),
            ),
            selectedIndex = roleIndex,
            onSelect = { roleIndex = it },
        )
    }
    RiftSwitchRow(
        title = stringResource(R.string.catalog_wifi),
        checked = wifi,
        onCheckedChange = { wifi = it },
    )
    RiftRadioRow(
        title = stringResource(R.string.catalog_language_setting),
        selected = arabic,
        onClick = { arabic = !arabic },
    )
    CatalogGroup(stringResource(R.string.catalog_tab_draft)) {
        RiftTabs(
            tabs = listOf(
                stringResource(R.string.catalog_tab_draft),
                stringResource(R.string.catalog_tab_picks),
                stringResource(R.string.catalog_tab_build),
                stringResource(R.string.catalog_tab_matchup),
            ),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
            secondary = true,
        )
    }
    CatalogGroup(stringResource(R.string.catalog_nav_home)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.xxxl * 2),
        ) {
            RiftNavigationSuite(
                destinations = destinations,
                selected = destinations.first(),
                onSelect = {},
            ) {
                Spacer(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun DataSection() {
    val spacing = LocalRiftSpacing.current
    val portrait = painterResource(R.drawable.ic_launcher_foreground)
    RiftSectionHeader(
        title = stringResource(R.string.catalog_section_header),
        supportingText = stringResource(R.string.catalog_section_supporting),
        trailing = {
            RiftStatusBadge(stringResource(R.string.catalog_badge_patch), RiftTone.Neutral)
        },
    )
    RiftCard {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            RiftPortrait(portrait, stringResource(R.string.catalog_champion_ahri), RiftPortraitSize.Picker)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.catalog_champion_ahri), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.catalog_matchup_good), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RiftTierBadge(RiftTier.S)
        }
        RiftScoreBar(92)
        RiftReasonChip(stringResource(R.string.catalog_reason_positive), true)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
        RiftStatusBadge(stringResource(R.string.catalog_matchup_good), RiftTone.Success)
        RiftStatusBadge(stringResource(R.string.catalog_matchup_bad), RiftTone.Error)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md), verticalAlignment = Alignment.CenterVertically) {
        RiftPortrait(portrait, null, RiftPortraitSize.Inline)
        RiftPortrait(portrait, null, RiftPortraitSize.List)
        RiftPortrait(portrait, null, RiftPortraitSize.Picker)
        RiftPortrait(portrait, null, RiftPortraitSize.Detail)
        RiftPortrait(portrait, null, RiftPortraitSize.Hero)
    }
    RiftDataFooter(stringResource(R.string.catalog_data_source))
}

@Composable
private fun StatesSection() {
    val spacing = LocalRiftSpacing.current
    CatalogGroup(stringResource(R.string.catalog_loading)) {
        RiftSkeleton(Modifier.fillMaxWidth().height(spacing.xl), shimmer = false)
        RiftSkeleton(Modifier.fillMaxWidth(0.65f).height(spacing.lg), shimmer = false)
    }
    RiftEmptyState(
        title = stringResource(R.string.catalog_empty_title),
        message = stringResource(R.string.catalog_empty_message),
        icon = painterResource(RiftIcons.Search),
        actionLabel = stringResource(R.string.catalog_clear_search),
        onAction = {},
    )
    RiftOfflineBanner(
        message = stringResource(R.string.catalog_offline_message),
        retryLabel = stringResource(R.string.catalog_retry),
        onRetry = {},
    )
    RiftErrorState(
        message = stringResource(R.string.catalog_error_message),
        retryLabel = stringResource(R.string.catalog_retry),
        onRetry = {},
    )
    RiftSnackbar(
        message = stringResource(R.string.catalog_snackbar_message),
        actionLabel = stringResource(R.string.catalog_snackbar_action),
        onAction = {},
    )
    RiftDataFooter(stringResource(R.string.catalog_data_source))
}

@Composable
private fun OverlaySection() {
    val spacing = LocalRiftSpacing.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(spacing.xxxl * 8),
        contentAlignment = Alignment.CenterEnd,
    ) {
        OverlayPanelBody(
            modifier = Modifier
                .width(RiftOverlay.panelMinWidth)
                .fillMaxHeight(),
        )
    }
}

@Composable
fun OverlayPanelSpecimen(
    language: CatalogLanguage,
    fontScale: Float,
    modifier: Modifier = Modifier,
) {
    CatalogLocale(language = language, fontScale = fontScale) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surfaceDim,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(LocalRiftSpacing.current.lg),
                contentAlignment = Alignment.CenterEnd,
            ) {
                OverlayPanelBody(
                    modifier = Modifier
                        .width(RiftOverlay.panelMinWidth)
                        .fillMaxHeight(RiftOverlay.panelMaxHeightFraction),
                )
            }
        }
    }
}

@Composable
private fun OverlayPanelBody(modifier: Modifier = Modifier) {
    val spacing = LocalRiftSpacing.current
    var tabIndex by remember { mutableIntStateOf(1) }
    val portrait = painterResource(R.drawable.ic_launcher_foreground)
    val shape = MaterialTheme.shapes.large

    Surface(
        modifier = modifier
            .shadow(6.dp, shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = shape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.heightIn(spacing.xxxl),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RiftTabs(
                    tabs = listOf(
                        stringResource(R.string.catalog_tab_draft),
                        stringResource(R.string.catalog_tab_picks),
                        stringResource(R.string.catalog_tab_build),
                        stringResource(R.string.catalog_tab_matchup),
                    ),
                    selectedIndex = tabIndex,
                    onSelect = { tabIndex = it },
                    modifier = Modifier.weight(1f),
                    secondary = true,
                )
                IconButton(onClick = {}) {
                    Icon(painterResource(RiftIcons.More), contentDescription = stringResource(R.string.catalog_overlay_new_game))
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                RiftStatusBadge(
                    text = stringResource(R.string.catalog_overlay_bans),
                    tone = RiftTone.Warning,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    repeat(10) {
                        RiftPortrait(
                            painter = null,
                            contentDescription = null,
                            size = RiftPortraitSize.Ban,
                            modifier = Modifier.size(RiftOverlay.banPortraitSize),
                        )
                    }
                }
                RiftCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        RiftPortrait(portrait, stringResource(R.string.catalog_champion_ahri), RiftPortraitSize.Picker)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.catalog_champion_ahri), style = MaterialTheme.typography.titleSmall)
                            Text(
                                stringResource(R.string.catalog_overlay_tip),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text("92", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    }
                    RiftScoreBar(92)
                }
                RiftCard {
                    Text(
                        text = stringResource(R.string.catalog_overlay_build),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatch(label: String, color: Color, contentColor: Color) {
    val spacing = LocalRiftSpacing.current
    Surface(
        color = color,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = spacing.md,
                vertical = spacing.sm,
            ),
        )
    }
}
