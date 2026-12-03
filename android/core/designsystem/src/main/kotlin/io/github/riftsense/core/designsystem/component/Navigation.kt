package io.github.riftsense.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource

data class RiftDestination(
    val label: String,
    @DrawableRes val iconRes: Int,
)

@Composable
fun RiftTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    secondary: Boolean = false,
) {
    if (secondary) {
        SecondaryTabRow(
            selectedTabIndex = selectedIndex,
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            TabContent(tabs = tabs, selectedIndex = selectedIndex, onSelect = onSelect)
        }
    } else {
        PrimaryTabRow(
            selectedTabIndex = selectedIndex,
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            TabContent(tabs = tabs, selectedIndex = selectedIndex, onSelect = onSelect)
        }
    }
}

@Composable
private fun TabContent(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    tabs.forEachIndexed { index, label ->
        Tab(
            selected = selectedIndex == index,
            onClick = { onSelect(index) },
            text = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                )
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiftNavigationSuite(
    destinations: List<RiftDestination>,
    selected: RiftDestination,
    onSelect: (RiftDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            destinations.forEach { destination ->
                item(
                    selected = destination == selected,
                    onClick = { onSelect(destination) },
                    icon = {
                        Icon(
                            painter = painterResource(destination.iconRes),
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        content = content,
    )
}
