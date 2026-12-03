package io.github.riftsense.catalog

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import io.github.riftsense.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en-rUS")
class DesignCatalogTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun eachCatalogSectionRendersItsTitle() {
        var section by mutableStateOf(CatalogSection.Foundations)
        composeRule.setContent {
            DesignCatalogScreen(
                section = section,
                language = CatalogLanguage.English,
                fontScale = 1f,
            )
        }

        val expected = mapOf(
            CatalogSection.Foundations to "Design foundations",
            CatalogSection.Actions to "Actions and content",
            CatalogSection.Inputs to "Inputs and navigation",
            CatalogSection.DataDisplay to "Data display",
            CatalogSection.States to "States",
            CatalogSection.Overlay to "Overlay panel",
        )

        expected.forEach { (catalogSection, title) ->
            composeRule.runOnUiThread { section = catalogSection }
            composeRule.waitForIdle()
            composeRule.onNodeWithText(title).assertExists()
        }
    }

    @Test
    fun arabicCatalogUsesArabicCopyAndRtl() {
        var direction: LayoutDirection? = null
        composeRule.setContent {
            CatalogLocale(
                language = CatalogLanguage.Arabic,
                fontScale = 1f,
            ) {
                direction = LocalLayoutDirection.current
                Text(stringResource(R.string.catalog_title))
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("دليل التصميم").assertExists()
        assertEquals(LayoutDirection.Rtl, direction)
    }

    @Test
    fun catalogCanRenderAt130PercentFontScale() {
        var fontScale = 0f
        composeRule.setContent {
            CatalogLocale(
                language = CatalogLanguage.English,
                fontScale = 1.3f,
            ) {
                fontScale = LocalDensity.current.fontScale
                Text(stringResource(R.string.catalog_title))
            }
        }

        composeRule.waitForIdle()
        assertEquals(1.3f, fontScale)
    }

    @Test
    fun catalogControlsExposeLanguageScaleAndSections() {
        composeRule.setContent {
            CatalogLocale(
                language = CatalogLanguage.English,
                fontScale = 1f,
            ) {
                DesignCatalogControls(
                    section = CatalogSection.Foundations,
                    language = CatalogLanguage.English,
                    fontScale = 1f,
                    onSectionChange = {},
                    onLanguageChange = {},
                    onFontScaleChange = {},
                )
            }
        }

        composeRule.onNodeWithText("English").assertExists()
        composeRule.onNodeWithText("100%").assertExists()
        composeRule.onNodeWithText("Foundations").assertExists()
    }
}
