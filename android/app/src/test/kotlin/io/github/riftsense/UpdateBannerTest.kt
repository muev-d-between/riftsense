package io.github.riftsense

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.riftsense.core.data.AppUpdate
import io.github.riftsense.core.designsystem.theme.RiftTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class UpdateBannerTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val update = AppUpdate(
        versionName = "1.1.0",
        releaseUrl = "https://github.com/o/r/releases/tag/v1.1.0",
        notes = "Faster draft analysis and overlay fixes.",
    )

    @Test
    fun showsVersionNotesAndDownload() {
        var downloaded = false
        composeRule.setContent {
            RiftTheme {
                UpdateBanner(
                    update = update,
                    onDownload = { downloaded = true },
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithText("Update available").assertIsDisplayed()
        composeRule.onNodeWithText("Version 1.1.0 is ready").assertIsDisplayed()
        composeRule.onNodeWithText("What's new").assertIsDisplayed()
        composeRule.onNodeWithText("Faster draft analysis and overlay fixes.").assertIsDisplayed()

        composeRule.onNodeWithText("Download").performClick()
        assertTrue(downloaded)
    }

    @Test
    fun laterDismissesTheBanner() {
        var dismissed = false
        composeRule.setContent {
            RiftTheme {
                UpdateBanner(
                    update = update,
                    onDownload = {},
                    onDismiss = { dismissed = true },
                )
            }
        }

        composeRule.onNodeWithText("Later").performClick()
        assertTrue(dismissed)
    }
}
