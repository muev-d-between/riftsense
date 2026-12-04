package io.github.riftsense.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.riftsense.core.data.SnapshotStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BundledSnapshotTest {

    @Test
    fun bundledSnapshotProvidesRealChampionsOffline() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = SnapshotStore.loadBundled(context, "rift-data")

        assertEquals("7.3g", snapshot.patch)
        assertTrue(snapshot.champions.champions.size >= 140)
        assertTrue(snapshot.champions.champions.all { it.arabicName.isNotBlank() })
        assertTrue(snapshot.builds.isNotEmpty())
        assertEquals(1, snapshot.engineConfig.version)
        assertTrue(snapshot.engineConfig.weights.lane > 0)
        assertTrue(snapshot.buildRules.rules.isNotEmpty())
        assertTrue(snapshot.buildRules.rules.any { it.id == "antiheal-ap" })
    }
}
