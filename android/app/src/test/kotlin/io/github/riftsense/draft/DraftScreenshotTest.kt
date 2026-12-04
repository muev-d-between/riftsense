package io.github.riftsense.draft

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.designsystem.theme.RiftTheme
import io.github.riftsense.core.model.ChampionCatalog
import io.github.riftsense.feature.draft.DraftBoard
import io.github.riftsense.feature.draft.DraftScreen
import io.github.riftsense.feature.draft.DraftTarget
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-mdpi")
class DraftScreenshotTest {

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
    fun draftEmptyEnglishCompact() {
        capture("p4_draft_empty_en.png", DraftBoard())
    }

    @Test
    @Config(qualifiers = "ar-rEG-w360dp-h800dp-mdpi")
    fun draftEmptyArabicCompact() {
        capture("p4_draft_empty_ar.png", DraftBoard())
    }

    @Test
    fun draftFilledEnglishCompact() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(0), "garen")
            .select(DraftTarget.Ally(2), "ahri")
            .select(DraftTarget.Ally(3), "jinx")
            .select(DraftTarget.Enemy(2), "yasuo")
            .select(DraftTarget.Enemy(1), "lee-sin")
            .select(DraftTarget.Enemy(4), "leona")
            .select(DraftTarget.Ban(0), "lux")
        capture("p4_draft_filled_en.png", board)
    }

    @Test
    fun draftResultsEnglishCompact() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(0), "garen")
            .select(DraftTarget.Ally(2), "ahri")
            .select(DraftTarget.Ally(3), "jinx")
            .select(DraftTarget.Enemy(2), "yasuo")
            .select(DraftTarget.Enemy(1), "lee-sin")
            .select(DraftTarget.Enemy(4), "leona")
        capture("p4_draft_results_en.png", board, initialIndex = 15)
    }

    @Test
    fun draftBuildEnglishCompact() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(0), "garen")
            .select(DraftTarget.Ally(2), "ahri")
            .select(DraftTarget.Ally(3), "jinx")
            .select(DraftTarget.Enemy(2), "yasuo")
            .select(DraftTarget.Enemy(1), "lee-sin")
            .select(DraftTarget.Enemy(4), "leona")
        capture("p4_draft_build_en.png", board, initialIndex = 24)
    }

    private fun capture(name: String, board: DraftBoard, initialIndex: Int = 0) {
        captureRoboImage(name, roborazziOptions = roborazziOptions) {
            RiftTheme {
                DraftScreen(
                    snapshot = snapshot,
                    catalog = catalog,
                    initialBoard = board,
                    initialFirstVisibleItemIndex = initialIndex,
                )
            }
        }
    }
}
