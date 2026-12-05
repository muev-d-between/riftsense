package io.github.riftsense.overlay

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.DraftTarget
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.overlay.OverlayPanel
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h560dp-mdpi")
class OverlayPanelScreenshotTest {

    private val options = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.0001f),
    )
    private val snapshot by lazy {
        SnapshotStore.loadBundled(
            ApplicationProvider.getApplicationContext<Context>(),
            "rift-data",
        )
    }
    private val catalog by lazy { ChampionCatalog(snapshot) }
    private val board = DraftBoard()
        .select(DraftTarget.Ally(0), "garen")
        .select(DraftTarget.Ally(2), "ahri")
        .select(DraftTarget.Ally(3), "jinx")
        .select(DraftTarget.Enemy(2), "yasuo")
        .select(DraftTarget.Enemy(1), "lee-sin")
        .select(DraftTarget.Enemy(4), "leona")

    @Test
    fun overlayDraftEnglish() {
        capture("p5_overlay_draft_en.png", 0)
    }

    @Test
    fun overlayPicksEnglish() {
        capture("p5_overlay_picks_en.png", 1)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-mdpi")
    fun overlayDraftLandscape() {
        captureRoboImage("p5_overlay_draft_landscape.png", roborazziOptions = options) {
            RiftTheme {
                Box(modifier = Modifier.size(420.dp, 324.dp)) {
                    OverlayPanel(
                        snapshot = snapshot,
                        catalog = catalog,
                        board = board,
                        onBoardChange = {},
                        onClose = {},
                        onNewGame = {},
                        onFocusChange = {},
                        initialTab = 0,
                    )
                }
            }
        }
    }

    @Test
    fun overlayBuildEnglish() {
        capture("p5_overlay_build_en.png", 2)
    }

    @Test
    fun overlayMatchupEnglish() {
        capture("p5_overlay_matchup_en.png", 3)
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h560dp-mdpi")
    fun overlayDraftArabic() {
        capture("p5_overlay_draft_ar.png", 0)
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h560dp-mdpi")
    fun overlayPicksArabic() {
        capture("p5_overlay_picks_ar.png", 1)
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h560dp-mdpi")
    fun overlayMatchupArabic() {
        capture("p5_overlay_matchup_ar.png", 3)
    }

    @Test
    @Config(qualifiers = "ar-rEG-w800dp-h360dp-land-mdpi")
    fun overlayDraftLandscapeArabic() {
        captureRoboImage("p5_overlay_draft_landscape_ar.png", roborazziOptions = options) {
            RiftTheme {
                Box(modifier = Modifier.size(420.dp, 324.dp)) {
                    OverlayPanel(
                        snapshot = snapshot,
                        catalog = catalog,
                        board = board,
                        onBoardChange = {},
                        onClose = {},
                        onNewGame = {},
                        onFocusChange = {},
                        initialTab = 0,
                    )
                }
            }
        }
    }

    private fun capture(name: String, tab: Int) {
        captureRoboImage(name, roborazziOptions = options) {
            RiftTheme {
                Box(modifier = Modifier.size(360.dp, 560.dp)) {
                    OverlayPanel(
                        snapshot = snapshot,
                        catalog = catalog,
                        board = board,
                        onBoardChange = {},
                        onClose = {},
                        onNewGame = {},
                        onFocusChange = {},
                        initialTab = tab,
                    )
                }
            }
        }
    }
}
