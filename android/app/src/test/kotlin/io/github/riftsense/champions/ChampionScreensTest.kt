package io.github.riftsense.champions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import io.github.riftsense.RiftRoot
import io.github.riftsense.RiftStartTab
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.feature.champions.ChampionCatalog
import io.github.riftsense.feature.champions.ChampionDetailScreen
import io.github.riftsense.feature.champions.ChampionListScreen
import io.github.riftsense.feature.champions.TierListScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class ChampionScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val snapshot = ChampionFixture.snapshot()
    private val catalog = ChampionCatalog(snapshot)

    @Test
    fun searchFindsChampionByArabicName() {
        composeRule.setContent {
            RiftTheme {
                ChampionListScreen(catalog = catalog, onChampionClick = {})
            }
        }

        composeRule.onNodeWithTag("champion_search").performTextInput("آري")
        composeRule.onNodeWithText("Ahri").assertIsDisplayed()
        composeRule.onNodeWithText("Jinx").assertDoesNotExist()
    }

    @Test
    fun roleFilterNarrowsTheList() {
        composeRule.setContent {
            RiftTheme {
                ChampionListScreen(catalog = catalog, onChampionClick = {})
            }
        }

        composeRule.onNodeWithTag("role_filter_dragon").performClick()
        composeRule.onNodeWithText("Jinx").assertIsDisplayed()
        composeRule.onNodeWithText("Ahri").assertDoesNotExist()
    }

    @Test
    fun detailShowsBuildSectionsAndMatchups() {
        composeRule.setContent {
            RiftTheme {
                ChampionDetailScreen(
                    catalog = catalog,
                    championId = "ahri",
                    initialRole = "mid",
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Build").assertIsDisplayed()
        composeRule.onNodeWithTag("champion_detail_list")
            .performScrollToNode(hasText("Luden's Echo", substring = true))
        composeRule.onNodeWithText("Luden's Echo", substring = true).assertExists()
        composeRule.onNodeWithText("Matchups").performClick()
        composeRule.onNodeWithText("Strong against").assertIsDisplayed()
        composeRule.onAllNodesWithText("Yasuo").onFirst().assertIsDisplayed()
    }

    @Test
    fun detailRoleSwitchChangesBuild() {
        composeRule.setContent {
            RiftTheme {
                ChampionDetailScreen(
                    catalog = catalog,
                    championId = "lux",
                    initialRole = "mid",
                    onBack = {},
                )
            }
        }

        composeRule.onAllNodesWithText("Support").onLast().performClick()
        composeRule.onNodeWithTag("champion_detail_list")
            .performScrollToNode(hasText("Ardent Censer", substring = true))
        composeRule.onNodeWithText("Ardent Censer", substring = true).assertExists()
    }

    @Test
    fun detailShowsHonestEmptyStateWhenBuildIsMissing() {
        composeRule.setContent {
            RiftTheme {
                ChampionDetailScreen(
                    catalog = catalog,
                    championId = "yasuo",
                    initialRole = "mid",
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("No build yet").assertIsDisplayed()
    }

    @Test
    fun tierListShowsRoleSections() {
        composeRule.setContent {
            RiftTheme {
                TierListScreen(catalog = catalog, onChampionClick = { _, _ -> })
            }
        }

        composeRule.onNodeWithTag("tier_role_mid").performClick()
        composeRule.onNodeWithText("S+").assertIsDisplayed()
        composeRule.onNodeWithText("Ahri").assertIsDisplayed()
        composeRule.onNodeWithTag("tier_role_support").performClick()
        composeRule.onNodeWithText("Lux").assertIsDisplayed()
    }

    @Test
    fun navigationOpensChampionDetailAndBackReturnsToList() {
        composeRule.setContent {
            RiftRoot(
                snapshot = snapshot,
                loadError = null,
                onRetry = {},
                initialTab = RiftStartTab.Champions,
            )
        }

        composeRule.onNodeWithTag("champion_ahri").performClick()
        composeRule.onNodeWithText("Build").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithTag("champion_search").assertIsDisplayed()
    }
}
