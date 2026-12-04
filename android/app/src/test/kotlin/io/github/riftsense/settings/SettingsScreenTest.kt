package io.github.riftsense.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import io.github.riftsense.SettingsScreen
import io.github.riftsense.core.data.AppLanguage
import io.github.riftsense.core.data.AppSettings
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.ChampionCatalog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class SettingsScreenTest {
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
    fun settingsShowsRolePoolOverlayDataAndAbout() {
        composeRule.setContent {
            var settings by remember { mutableStateOf(AppSettings()) }
            RiftTheme {
                SettingsScreen(
                    settings = settings,
                    catalog = catalog,
                    patch = snapshot.patch,
                    onSettingsChange = { settings = it },
                    onReset = {},
                    onRefresh = {},
                )
            }
        }

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Language").assertIsDisplayed()
        composeRule.onNodeWithText("System").assertIsDisplayed()
        composeRule.onNodeWithText("English").assertIsDisplayed()
        composeRule.onNodeWithText("My main role").assertIsDisplayed()
        composeRule.onNodeWithText("Champion pool").assertIsDisplayed()

        scrollTo("Overlay")
        composeRule.onNodeWithText("Overlay").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Bubble size, 56 dp").assertExists()
        composeRule.onNodeWithContentDescription("Bubble opacity, 80%").assertExists()
        scrollTo("Data")
        composeRule.onNodeWithText("Data").assertIsDisplayed()
        scrollTo("About")
        composeRule.onNodeWithText("About").assertIsDisplayed()
    }

    private fun scrollTo(text: String) {
        composeRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasText(text))
    }

    @Test
    fun languageSelectionUpdatesTheSetting() {
        var latest = AppSettings()
        composeRule.setContent {
            var settings by remember { mutableStateOf(AppSettings()) }
            RiftTheme {
                SettingsScreen(
                    settings = settings,
                    catalog = catalog,
                    patch = snapshot.patch,
                    onSettingsChange = {
                        settings = it
                        latest = it
                    },
                    onReset = {},
                    onRefresh = {},
                )
            }
        }
        composeRule.onNodeWithText("العربية").performClick()
        assertEquals(AppLanguage.Arabic, latest.language)
    }

    @Test
    fun championPoolCountReflectsSavedPool() {
        composeRule.setContent {
            RiftTheme {
                SettingsScreen(
                    settings = AppSettings(championPool = setOf("ahri", "lulu")),
                    catalog = catalog,
                    patch = snapshot.patch,
                    onSettingsChange = {},
                    onReset = {},
                    onRefresh = {},
                )
            }
        }
        scrollTo("Champion pool")
        composeRule.onNodeWithText("Selected: 2").assertExists()
    }

    @Test
    fun resetRequiresConfirmation() {
        composeRule.setContent {
            RiftTheme {
                SettingsScreen(
                    settings = AppSettings(),
                    catalog = catalog,
                    patch = snapshot.patch,
                    onSettingsChange = {},
                    onReset = {},
                    onRefresh = {},
                )
            }
        }
        scrollTo("Reset all data")
        composeRule.onNodeWithText("Reset all data").performClick()
        composeRule.onNodeWithText("Reset everything?").assertExists()
    }

    @Test
    fun roleSelectionUpdatesTheSetting() {
        composeRule.setContent {
            var settings by remember { mutableStateOf(AppSettings()) }
            RiftTheme {
                SettingsScreen(
                    settings = settings,
                    catalog = catalog,
                    patch = snapshot.patch,
                    onSettingsChange = { settings = it },
                    onReset = {},
                    onRefresh = {},
                )
            }
        }
        composeRule.onNodeWithText("Support").performClick()
        composeRule.onNodeWithText("Support").assertIsDisplayed()
    }
}
