package io.github.riftsense.feature.champions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.riftsense.core.designsystem.component.RiftEmptyState
import io.github.riftsense.core.designsystem.component.RiftFilterChip
import io.github.riftsense.core.designsystem.component.RiftPortrait
import io.github.riftsense.core.designsystem.component.RiftPortraitSize
import io.github.riftsense.core.designsystem.component.RiftSearchField
import io.github.riftsense.core.designsystem.component.RiftTierBadge
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.core.model.Champion

@Composable
fun ChampionListScreen(
    catalog: ChampionCatalog,
    onChampionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedRole by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedClass by rememberSaveable { mutableStateOf<String?>(null) }
    val language = LocalConfiguration.current.locales[0].language
    val spacing = LocalRiftSpacing.current
    val results = catalog.search(query, selectedRole, selectedClass)

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        RiftSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(R.string.champions_search_hint),
            modifier = Modifier
                .padding(
                    start = spacing.lg,
                    top = spacing.md,
                    end = spacing.lg,
                )
                .testTag("champion_search"),
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.sm),
            contentPadding = PaddingValues(horizontal = spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            item {
                RiftFilterChip(
                    text = stringResource(R.string.filter_all),
                    selected = selectedRole == null,
                    onClick = { selectedRole = null },
                    modifier = Modifier.testTag("role_filter_all"),
                )
            }
            items(ChampionCatalog.ROLE_ORDER) { role ->
                RiftFilterChip(
                    text = roleLabel(role),
                    selected = selectedRole == role,
                    onClick = { selectedRole = if (selectedRole == role) null else role },
                    modifier = Modifier.testTag("role_filter_$role"),
                )
            }
        }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.sm),
            contentPadding = PaddingValues(horizontal = spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            item {
                RiftFilterChip(
                    text = stringResource(R.string.filter_all),
                    selected = selectedClass == null,
                    onClick = { selectedClass = null },
                    modifier = Modifier.testTag("class_filter_all"),
                )
            }
            items(ChampionCatalog.CLASS_ORDER) { className ->
                RiftFilterChip(
                    text = classLabel(className),
                    selected = selectedClass == className,
                    onClick = { selectedClass = if (selectedClass == className) null else className },
                    modifier = Modifier.testTag("class_filter_$className"),
                )
            }
        }

        if (results.isEmpty()) {
            RiftEmptyState(
                title = stringResource(R.string.no_champions_title),
                message = stringResource(R.string.no_champions_message),
                icon = painterResource(RiftIcons.Search),
                actionLabel = stringResource(R.string.clear_filters),
                onAction = {
                    query = ""
                    selectedRole = null
                    selectedClass = null
                },
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = spacing.xl),
            ) {
                items(results, key = { it.id }) { champion ->
                    ChampionRow(
                        catalog = catalog,
                        champion = champion,
                        language = language,
                        role = selectedRole ?: champion.roles.firstOrNull(),
                        onClick = { onChampionClick(champion.id) },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = spacing.lg),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChampionRow(
    catalog: ChampionCatalog,
    champion: Champion,
    language: String,
    role: String?,
    onClick: () -> Unit,
) {
    val spacing = LocalRiftSpacing.current
    val tier = role?.let { catalog.tierFor(champion.id, it) }?.let(::tierFromLabel)
    val roleText = champion.roles.map { selected -> roleLabel(selected) }.joinToString(" · ")
    ListItem(
        modifier = Modifier
            .testTag("champion_${champion.id}")
            .clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            RiftPortrait(
                painter = null,
                contentDescription = catalog.championName(champion.id, language),
                size = RiftPortraitSize.List,
                imagePath = champion.image,
            )
        },
        headlineContent = {
            Text(
                text = catalog.localized(
                    io.github.riftsense.core.model.LocalizedName(champion.name, champion.arabicName),
                    language,
                ),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = roleText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = if (tier == null) {
            null
        } else {
            {
                RiftTierBadge(
                    tier = tier,
                    modifier = Modifier.padding(start = spacing.sm),
                )
            }
        },
    )
}
