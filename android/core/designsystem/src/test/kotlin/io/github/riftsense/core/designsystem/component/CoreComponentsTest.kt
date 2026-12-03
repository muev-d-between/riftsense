package io.github.riftsense.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.theme.RiftTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class CoreComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun primaryButtonInvokesClick() {
        var clicks = 0
        composeRule.setContent {
            RiftTheme {
                RiftButton(text = "Start", onClick = { clicks += 1 })
            }
        }

        composeRule.onNodeWithText("Start").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun disabledButtonDoesNotInvokeClick() {
        var clicks = 0
        composeRule.setContent {
            RiftTheme {
                RiftButton(text = "Start", onClick = { clicks += 1 }, enabled = false)
            }
        }

        composeRule.onNodeWithText("Start").performClick()

        assertEquals(0, clicks)
    }

    @Test
    fun filterChipTogglesSelectedSemantics() {
        composeRule.setContent {
            RiftTheme {
                var selected by remember { mutableStateOf(false) }
                RiftFilterChip(
                    text = "Baron",
                    selected = selected,
                    onClick = { selected = !selected },
                )
            }
        }

        composeRule.onNodeWithText("Baron").assertIsNotSelected()
        composeRule.onNodeWithText("Baron").performClick()
        composeRule.onNodeWithText("Baron").assertIsSelected()
    }

    @Test
    fun reasonChipRetainsTextMeaningBeyondColor() {
        composeRule.setContent {
            RiftTheme {
                RiftReasonChip(text = "Strong lane", positive = true)
            }
        }

        composeRule.onNodeWithText("Strong lane").assertExists()
    }

    @Test
    fun tierBadgeExposesTierAsText() {
        composeRule.setContent {
            RiftTheme {
                RiftTierBadge(tier = RiftTier.SPlus)
            }
        }

        composeRule.onNodeWithText("S+").assertExists()
    }

    @Test
    fun scoreBarShowsTheNumericScore() {
        composeRule.setContent {
            RiftTheme {
                RiftScoreBar(score = 75)
            }
        }

        composeRule.onNodeWithText("75").assertExists()
    }

    @Test
    fun teamSlotKeepsA48DpTouchTarget() {
        composeRule.setContent {
            RiftTheme {
                RiftTeamSlot(
                    name = "Ahri",
                    role = "Mid",
                    team = RiftTeam.Ally,
                    onClick = {},
                )
            }
        }

        composeRule.onNodeWithText("Ahri").assertHeightIsAtLeast(48.dp)
    }
}
