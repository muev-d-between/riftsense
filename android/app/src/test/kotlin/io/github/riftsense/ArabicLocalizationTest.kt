package io.github.riftsense

import android.view.View
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "ar-rEG")
class ArabicLocalizationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun arabicResourcesUseArabicCopyInRtlLayout() {
        assertEquals(
            "رفيق الاختيار في Wild Rift",
            composeRule.activity.getString(R.string.app_tagline),
        )
        composeRule.onNodeWithText("رفيق الاختيار في Wild Rift").assertIsDisplayed()
        assertEquals(
            View.LAYOUT_DIRECTION_RTL,
            composeRule.activity.window.decorView.layoutDirection,
        )
    }
}
