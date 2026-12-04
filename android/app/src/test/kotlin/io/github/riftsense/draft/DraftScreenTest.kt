package io.github.riftsense.draft

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.RiftRoot
import io.github.riftsense.RiftStartTab
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.draft.DraftBoard
import io.github.riftsense.feature.draft.DraftScreen
import io.github.riftsense.feature.draft.DraftTarget
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class DraftScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val snapshot by lazy {
        SnapshotStore.loadBundled(
            ApplicationProvider.getApplicationContext<Context>(),
            "rift-data",
        )
    }
    private val catalog by lazy { ChampionCatalog(snapshot) }

    @Test
    fun draftShowsBoardSectionsAndLiveResults() {
        composeRule.setContent {
            RiftTheme {
                DraftScreen(snapshot = snapshot, catalog = catalog)
            }
        }

        composeRule.onNodeWithText("Draft analyzer").assertIsDisplayed()
        composeRule.onNodeWithText("Allies").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_list").performScrollToNode(hasText("Enemies"))
        composeRule.onNodeWithText("Enemies").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_list").performScrollToNode(hasText("Bans"))
        composeRule.onNodeWithText("Bans").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_list").performScrollToNode(
            hasText("Draft estimate", substring = true),
        )
        composeRule.onNodeWithText("Draft estimate").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_list").performScrollToNode(
            hasText("Recommended picks", substring = true),
        )
        composeRule.onNodeWithText("Recommended picks").assertIsDisplayed()
    }

    @Test
    fun pickerSelectsMyChampionAndShowsBuild() {
        composeRule.setContent {
            RiftTheme {
                DraftScreen(snapshot = snapshot, catalog = catalog)
            }
        }

        composeRule.onNodeWithTag("ally_slot_2").performClick()
        composeRule.onNodeWithTag("draft_picker_search").performTextInput("Ahri")
        composeRule.onNodeWithTag("picker_champion_ahri").performClick()
        composeRule.onAllNodesWithText("Ahri").onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("draft_list").performScrollToNode(
            hasText("Your build", substring = true),
        )
        composeRule.onNodeWithTag("your_build_card").assertIsDisplayed()
    }

    @Test
    fun filledBoardShowsEstimateAndAdaptiveBuild() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(2), "ahri")
            .select(DraftTarget.Enemy(2), "yasuo")
        composeRule.setContent {
            RiftTheme {
                DraftScreen(snapshot = snapshot, catalog = catalog, initialBoard = board)
            }
        }

        composeRule.onNodeWithTag("draft_list").performScrollToNode(
            hasText("Draft estimate", substring = true),
        )
        composeRule.onNodeWithText("Draft estimate").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_list").performScrollToNode(
            hasText("Your build", substring = true),
        )
        composeRule.onNodeWithTag("your_build_card").assertIsDisplayed()
    }

    @Test
    fun heavyMagicEnemyTeamMarksBuildAdjusted() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(2), "ahri")
            .select(DraftTarget.Enemy(2), "lux")
            .select(DraftTarget.Enemy(4), "leona")
        composeRule.setContent {
            RiftTheme {
                DraftScreen(snapshot = snapshot, catalog = catalog, initialBoard = board)
            }
        }

        composeRule.onNodeWithTag("draft_list").performScrollToNode(
            hasText("Your build", substring = true),
        )
        composeRule.onNodeWithTag("your_build_card").assertIsDisplayed()
        composeRule.onNodeWithText("Adjusted").assertIsDisplayed()
    }

    @Test
    fun appShellOpensDraftTab() {
        composeRule.setContent {
            RiftTheme {
                RiftRoot(
                    snapshot = snapshot,
                    loadError = null,
                    onRetry = {},
                    initialTab = RiftStartTab.Draft,
                )
            }
        }

        composeRule.onNodeWithText("Draft analyzer").assertIsDisplayed()
        composeRule.onNodeWithText("Allies").assertIsDisplayed()
    }

    @Test
    fun roleChipsChangeTheYouSlot() {
        composeRule.setContent {
            RiftTheme {
                DraftScreen(snapshot = snapshot, catalog = catalog)
            }
        }

        composeRule.onNodeWithTag("draft_role_dragon").performClick()
        composeRule.onNodeWithTag("ally_slot_3").assertIsDisplayed()
    }
}
