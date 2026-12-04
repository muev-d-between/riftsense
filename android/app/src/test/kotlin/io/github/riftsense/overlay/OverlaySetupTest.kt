package io.github.riftsense.overlay

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.riftsense.OverlaySetupScreen
import io.github.riftsense.core.designsystem.theme.RiftTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class OverlaySetupTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun setupStartsWithExplanationAndAdvances() {
        composeRule.setContent {
            RiftTheme {
                OverlaySetupScreen(onDone = {})
            }
        }
        composeRule.onNodeWithText("Overlay setup").assertIsDisplayed()
        composeRule.onNodeWithText("A draft helper over your game").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()
        composeRule.onNodeWithText("Allow display over other apps").assertIsDisplayed()
    }
}
