package io.github.riftsense.catalog

import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-mdpi")
class DesignCatalogScreenshotTest {

    private val roborazziOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(
            // Allow 0.01% antialiasing drift across ARM64 and x86_64 renderers.
            changeThreshold = 0.0001f,
        ),
    )

    @Test
    fun foundationsEnglishCompact() {
        captureSection("catalog_foundations_en_compact", CatalogSection.Foundations, CatalogLanguage.English)
    }

    @Test
    fun foundationsArabicCompact() {
        captureSection("catalog_foundations_ar_compact", CatalogSection.Foundations, CatalogLanguage.Arabic)
    }

    @Test
    fun actionsEnglishCompact() {
        captureSection("catalog_actions_en_compact", CatalogSection.Actions, CatalogLanguage.English)
    }

    @Test
    fun actionsArabicCompact() {
        captureSection("catalog_actions_ar_compact", CatalogSection.Actions, CatalogLanguage.Arabic)
    }

    @Test
    fun inputsEnglishCompact() {
        captureSection("catalog_inputs_en_compact", CatalogSection.Inputs, CatalogLanguage.English)
    }

    @Test
    fun inputsArabicCompact() {
        captureSection("catalog_inputs_ar_compact", CatalogSection.Inputs, CatalogLanguage.Arabic)
    }

    @Test
    fun dataEnglishCompact() {
        captureSection("catalog_data_en_compact", CatalogSection.DataDisplay, CatalogLanguage.English)
    }

    @Test
    fun dataArabicCompact() {
        captureSection("catalog_data_ar_compact", CatalogSection.DataDisplay, CatalogLanguage.Arabic)
    }

    @Test
    fun statesEnglishCompact() {
        captureSection("catalog_states_en_compact", CatalogSection.States, CatalogLanguage.English)
    }

    @Test
    fun statesArabicCompact() {
        captureSection("catalog_states_ar_compact", CatalogSection.States, CatalogLanguage.Arabic)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-mdpi")
    fun actionsEnglishLarge() {
        captureSection("catalog_actions_en_large", CatalogSection.Actions, CatalogLanguage.English)
    }

    @Test
    fun actionsArabic130Percent() {
        captureSection(
            name = "catalog_actions_ar_130",
            section = CatalogSection.Actions,
            language = CatalogLanguage.Arabic,
            fontScale = 1.3f,
        )
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-mdpi")
    fun overlayEnglish800x360() {
        captureRoboImage(
            "catalog_overlay_en_800x360.png",
            roborazziOptions = roborazziOptions,
        ) {
            OverlayPanelSpecimen(CatalogLanguage.English, fontScale = 1f)
        }
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-land-mdpi")
    fun overlayArabic915x412() {
        captureRoboImage(
            "catalog_overlay_ar_915x412.png",
            roborazziOptions = roborazziOptions,
        ) {
            OverlayPanelSpecimen(CatalogLanguage.Arabic, fontScale = 1f)
        }
    }

    private fun captureSection(
        name: String,
        section: CatalogSection,
        language: CatalogLanguage,
        fontScale: Float = 1f,
    ) {
        captureRoboImage(
            "$name.png",
            roborazziOptions = roborazziOptions,
        ) {
            DesignCatalogScreen(
                section = section,
                language = language,
                fontScale = fontScale,
            )
        }
    }
}
