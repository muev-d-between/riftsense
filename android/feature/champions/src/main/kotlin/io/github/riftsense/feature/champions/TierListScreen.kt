package io.github.riftsense.feature.champions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.riftsense.core.designsystem.component.RiftEmptyState
import io.github.riftsense.core.designsystem.component.RiftFilterChip
import io.github.riftsense.core.designsystem.component.RiftPortrait
import io.github.riftsense.core.designsystem.component.RiftPortraitSize
import io.github.riftsense.core.designsystem.component.RiftTierBadge
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.core.model.Champion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TierListScreen(
    catalog: ChampionCatalog,
    onChampionClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var role by rememberSaveable { mutableStateOf("baron") }
    val spacing = LocalRiftSpacing.current
    val language = LocalConfiguration.current.locales[0].language
    val sections = catalog.tierSections(role)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.md,
            bottom = spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item {
            Text(
                text = stringResource(R.string.tier_list_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(vertical = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(ChampionCatalog.ROLE_ORDER) { option ->
                    RiftFilterChip(
                        text = roleLabel(option),
                        selected = role == option,
                        onClick = { role = option },
                        modifier = Modifier.testTag("tier_role_$option"),
                    )
                }
            }
        }
        if (sections.isEmpty()) {
            item {
                RiftEmptyState(
                    title = stringResource(R.string.no_champions_title),
                    message = stringResource(R.string.no_champions_message),
                    icon = painterResource(RiftIcons.Grid),
                )
            }
        } else {
            sections.forEach { section ->
                item(key = "header-${section.label}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tierFromLabel(section.label)?.let { RiftTierBadge(tier = it) }
                    }
                }
                item(key = "tier-${section.label}") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        section.champions.forEach { champion ->
                            TierChampionTile(
                                catalog = catalog,
                                champion = champion,
                                role = role,
                                language = language,
                                onClick = { onChampionClick(champion.id, role) },
                            )
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.tier_list_footer, catalog.patch, catalog.generatedAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.md),
            )
        }
    }
}

@Composable
private fun TierChampionTile(
    catalog: ChampionCatalog,
    champion: Champion,
    role: String,
    language: String,
    onClick: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    Column(
        modifier = Modifier
            .width(spacing.xxxl + spacing.xl)
            .testTag("tier_champion_${champion.id}_$role")
            .clickable(onClick = onClick)
            .padding(spacing.xs),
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
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
