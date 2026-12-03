package io.github.riftsense.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.designsystem.theme.RiftTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class InputsNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchFieldAcceptsText() {
        composeRule.setContent {
            RiftTheme {
                var query by remember { mutableStateOf("") }
                RiftSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search champions",
                )
            }
        }

        composeRule.onNodeWithText("Search champions").performTextInput("Ahri")
        composeRule.onNodeWithText("Ahri").assertExists()
    }

    @Test
    fun segmentedSelectorReportsTheNewIndex() {
        composeRule.setContent {
            RiftTheme {
                var selected by remember { mutableIntStateOf(0) }
                RiftSegmentedSelector(
                    options = listOf("Baron", "Mid"),
                    selectedIndex = selected,
                    onSelect = { selected = it },
                )
            }
        }

        composeRule.onNodeWithText("Mid").performClick()
        composeRule.onNodeWithText("Mid").assertIsSelected()
    }

    @Test
    fun switchRowToggles() {
        composeRule.setContent {
            RiftTheme {
                var enabled by remember { mutableStateOf(false) }
                RiftSwitchRow(
                    title = "Wi-Fi only",
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                )
            }
        }

        composeRule.onNodeWithText("Wi-Fi only").performClick()
        composeRule.onNodeWithText("Wi-Fi only").assertIsOn()
    }

    @Test
    fun tabsSelectTheRequestedTab() {
        composeRule.setContent {
            RiftTheme {
                var selected by remember { mutableIntStateOf(0) }
                RiftTabs(
                    tabs = listOf("Draft", "Picks"),
                    selectedIndex = selected,
                    onSelect = { selected = it },
                )
            }
        }

        composeRule.onNodeWithText("Picks").performClick()
        composeRule.onNodeWithText("Picks").assertIsSelected()
    }

    @Test
    fun navigationSuiteSelectsADestination() {
        val destinations = listOf(
            RiftDestination("Home", RiftIcons.Home),
            RiftDestination("Champions", RiftIcons.Grid),
        )
        var selected by mutableStateOf(destinations.first())

        composeRule.setContent {
            RiftTheme {
                RiftNavigationSuite(
                    destinations = destinations,
                    selected = selected,
                    onSelect = { selected = it },
                ) {
                    Text("Content")
                }
            }
        }

        composeRule.onNodeWithText("Champions").performClick()

        assertEquals(destinations[1], selected)
    }

    @Test
    fun emptyStateExposesItsAction() {
        var clicks = 0
        composeRule.setContent {
            RiftTheme {
                RiftEmptyState(
                    title = "No champions",
                    message = "Try another search.",
                    icon = androidx.compose.ui.res.painterResource(RiftIcons.Search),
                    actionLabel = "Clear search",
                    onAction = { clicks += 1 },
                )
            }
        }

        composeRule.onNodeWithText("Clear search").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun errorStateRetries() {
        var clicks = 0
        composeRule.setContent {
            RiftTheme {
                RiftErrorState(
                    message = "Could not load data.",
                    retryLabel = "Retry",
                    onRetry = { clicks += 1 },
                )
            }
        }

        composeRule.onNodeWithText("Retry").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun offlineBannerOffersRetry() {
        var clicks = 0
        composeRule.setContent {
            RiftTheme {
                RiftOfflineBanner(
                    message = "Offline",
                    retryLabel = "Retry",
                    onRetry = { clicks += 1 },
                )
            }
        }

        composeRule.onNodeWithText("Retry").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun skeletonIsMarkedAsLoadingWithoutPlaceholderText() {
        composeRule.setContent {
            RiftTheme {
                RiftSkeleton(
                    modifier = androidx.compose.ui.Modifier,
                    contentDescription = "Loading champions",
                )
            }
        }

        composeRule.onNodeWithContentDescription("Loading champions").assertExists()
    }
}
