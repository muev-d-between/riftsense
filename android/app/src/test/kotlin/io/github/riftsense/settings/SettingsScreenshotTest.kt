package io.github.riftsense.settings

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.riftsense.SettingsScreen
import io.github.riftsense.core.data.AppSettings
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.ChampionCatalog
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-mdpi")
class SettingsScreenshotTest {

    private val roborazziOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.0001f),
    )

    private val snapshot by lazy {
        SnapshotStore.loadBundled(
            ApplicationProvider.getApplicationContext<Context>(),
            "rift-data",
        )
    }
    private val catalog by lazy { ChampionCatalog(snapshot) }

    @Test
    fun settingsEnglishCompact() {
        capture("p6_settings_en.png")
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h800dp-mdpi")
    fun settingsArabicCompact() {
        capture("p6_settings_ar.png")
    }

    @Test
    fun settingsEnglishLargeText() {
        capture("p6_settings_en_130.png", fontScale = 1.3f)
    }

    @Test
    fun settingsEnglishAccessibleText() {
        capture("p6_settings_en_200.png", fontScale = 2f)
    }

    private fun capture(name: String, fontScale: Float = 1f) {
        captureRoboImage(name, roborazziOptions = roborazziOptions) {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale),
            ) {
                RiftTheme {
                    SettingsScreen(
                        settings = AppSettings(
                            mainRole = "support",
                            championPool = setOf("thresh", "lulu"),
                            bubbleSizeDp = 64,
                            bubbleOpacity = 0.7f,
                        ),
                        catalog = catalog,
                        patch = snapshot.patch,
                        onSettingsChange = {},
                        onReset = {},
                        onRefresh = {},
                    )
                }
            }
        }
    }
}
