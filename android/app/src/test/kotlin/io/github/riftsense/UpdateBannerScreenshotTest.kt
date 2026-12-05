package io.github.riftsense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.riftsense.core.data.AppUpdate
import io.github.riftsense.core.designsystem.theme.RiftTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-mdpi")
class UpdateBannerScreenshotTest {
    private val roborazziOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.0001f),
    )

    private val update = AppUpdate(
        versionName = "1.1.0",
        releaseUrl = "https://github.com/muev-d-between/riftsense/releases/tag/v1.1.0",
        notes = "Faster draft analysis, a calmer overlay, and a fix for launch detection.",
    )

    @Test
    fun bannerEnglishCompact() {
        capture("p7_update_en.png")
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h800dp-mdpi")
    fun bannerArabicCompact() {
        capture("p7_update_ar.png")
    }

    private fun capture(name: String) {
        captureRoboImage(name, roborazziOptions = roborazziOptions) {
            RiftTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                ) {
                    UpdateBanner(
                        update = update,
                        onDownload = {},
                        onDismiss = {},
                    )
                }
            }
        }
    }
}
