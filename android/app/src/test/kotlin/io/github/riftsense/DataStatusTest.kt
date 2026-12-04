package io.github.riftsense

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.DataStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class DataStatusTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun statusShowsPatchChampionCountAndSource() {
        composeRule.setContent {
            RiftTheme {
                RiftSenseApp(
                    dataStatus = DataStatus(
                        patch = "7.3g",
                        championCount = 143,
                    ),
                )
            }
        }

        composeRule.onNodeWithTag("home_list").performScrollToNode(
            hasText("Patch 7.3g · 143 champions · Community"),
        )
        composeRule.onNodeWithText(
            "Patch 7.3g · 143 champions · Community",
        ).assertIsDisplayed()
    }
}
