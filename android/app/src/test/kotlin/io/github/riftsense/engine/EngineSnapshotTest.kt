package io.github.riftsense.engine

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.riftsense.core.data.SnapshotStore
import io.github.riftsense.core.engine.AdaptiveBuildEngine
import io.github.riftsense.core.engine.DraftEngine
import io.github.riftsense.core.engine.DraftPick
import io.github.riftsense.core.engine.DraftState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EngineSnapshotTest {

    @Test
    fun realSnapshotProducesDraftAnalysisAndAdaptiveBuild() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = SnapshotStore.loadBundled(context, "rift-data")
        val engine = DraftEngine(snapshot)
        val analysis = engine.analyze(
            DraftState(
                myRole = "mid",
                enemies = listOf(DraftPick("yasuo", "mid"), DraftPick("garen", "baron")),
                allies = listOf(DraftPick("leona", "support")),
                championPool = setOf("ahri"),
            ),
        )
        assertTrue(analysis.recommendations.isNotEmpty())
        assertTrue(analysis.recommendations.all { it.championId !in setOf("yasuo", "garen", "leona") })
        assertTrue(analysis.estimate.value in 0.35..0.65)

        val ahri = snapshot.champions.champions.first { it.id == "ahri" }
        val base = snapshot.builds.getValue("ahri:mid")
        val adaptive = AdaptiveBuildEngine(snapshot).adapt(
            base = base,
            champion = ahri,
            enemies = listOf(
                snapshot.champions.champions.first { it.id == "garen" },
                snapshot.champions.champions.first { it.id == "yasuo" },
            ),
        )
        assertTrue(adaptive.build.items.core.isNotEmpty())
        assertFalse(adaptive.build.items.core.any { it.isBlank() })
    }
}
