package io.github.riftsense.overlay

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.DraftTarget
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.overlay.OverlayPanel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class OverlayPanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val snapshot by lazy {
        SnapshotStore.loadBundled(
            ApplicationProvider.getApplicationContext<Context>(),
            "rift-data",
        )
    }
    private val catalog by lazy { ChampionCatalog(snapshot) }
    private val board = DraftBoard()
        .select(DraftTarget.Ally(2), "ahri")
        .select(DraftTarget.Enemy(2), "yasuo")
        .select(DraftTarget.Enemy(4), "leona")

    @Test
    fun draftTabShowsBothTeamsAndBans() {
        setPanel()
        composeRule.onNodeWithText("Allies").assertIsDisplayed()
        composeRule.onNodeWithText("Enemies").assertIsDisplayed()
        composeRule.onNodeWithText("Bans").assertIsDisplayed()
    }

    @Test
    fun tabsSwitchToPicksBuildAndMatchup() {
        setPanel()
        composeRule.onNodeWithText("Picks").performClick()
        composeRule.onNodeWithText("Estimate").assertIsDisplayed()
        composeRule.onNodeWithText("Ally composition").assertIsDisplayed()
        composeRule.onNodeWithText("Enemy composition").assertIsDisplayed()
        composeRule.onNodeWithText("Build").performClick()
        composeRule.onNodeWithText("Runes").assertIsDisplayed()
        composeRule.onNodeWithText("Matchup").performClick()
        composeRule.onNodeWithText("VS").assertIsDisplayed()
    }

    private fun setPanel() {
        composeRule.setContent {
            RiftTheme {
                OverlayPanel(
                    snapshot = snapshot,
                    catalog = catalog,
                    board = board,
                    onBoardChange = {},
                    onClose = {},
                    onNewGame = {},
                    onFocusChange = {},
                    modifier = Modifier.size(360.dp, 560.dp),
                )
            }
        }
    }
}
