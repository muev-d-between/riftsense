package io.github.riftsense.champions

import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.feature.champions.ChampionCatalog
import io.github.riftsense.feature.champions.ChampionDetailScreen
import io.github.riftsense.feature.champions.ChampionListScreen
import io.github.riftsense.feature.champions.TierListScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-mdpi")
class ChampionsScreenshotTest {

    private val roborazziOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.0001f),
    )

    private val snapshot by lazy {
        SnapshotStore.loadBundled(
            ApplicationProvider.getApplicationContext(),
            "rift-data",
        )
    }

    private val catalog by lazy { ChampionCatalog(snapshot) }

    @Test
    fun championsEnglishCompact() {
        capture("p2_champions_en.png") {
            ChampionListScreen(catalog = catalog, onChampionClick = {})
        }
    }

    @Test
    fun championDetailEnglishCompact() {
        capture("p2_champion_detail_en.png") {
            ChampionDetailScreen(
                catalog = catalog,
                championId = "ahri",
                initialRole = "mid",
                onBack = {},
            )
        }
    }

    @Test
    fun tierListEnglishCompact() {
        capture("p2_tier_list_en.png") {
            TierListScreen(catalog = catalog, onChampionClick = { _, _ -> })
        }
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h800dp-mdpi")
    fun championsArabicCompact() {
        capture("p2_champions_ar.png") {
            ChampionListScreen(catalog = catalog, onChampionClick = {})
        }
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h800dp-mdpi")
    fun championDetailArabicCompact() {
        capture("p2_champion_detail_ar.png") {
            ChampionDetailScreen(
                catalog = catalog,
                championId = "ahri",
                initialRole = "mid",
                onBack = {},
            )
        }
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h800dp-mdpi")
    fun tierListArabicCompact() {
        capture("p2_tier_list_ar.png") {
            TierListScreen(catalog = catalog, onChampionClick = { _, _ -> })
        }
    }

    private fun capture(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        captureRoboImage(name, roborazziOptions = roborazziOptions) {
            RiftTheme(content = content)
        }
    }
}
