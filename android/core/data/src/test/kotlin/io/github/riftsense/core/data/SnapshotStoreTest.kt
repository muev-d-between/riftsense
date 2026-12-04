package io.github.riftsense.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SnapshotStoreTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun installsAndLoadsSnapshotAtomically() {
        val root = temporaryFolder.newFolder("data")
        val store = SnapshotStore(root)
        val files = TestSnapshot.files()
        val manifest = TestSnapshot.manifestBytes(files)

        val installed = store.install(manifest, files)

        assertEquals("7.2d", installed.patch)
        assertEquals(1, installed.champions.champions.size)
        assertEquals("آري", installed.champions.champions.single().arabicName)
        assertEquals("ahri:mid", installed.builds.keys.single())
        assertEquals("mid:ahri", installed.matchups.keys.single())
        assertEquals("7.2d", store.loadActive()?.patch)
    }

    @Test
    fun hashMismatchLeavesActiveSnapshotUntouched() {
        val root = temporaryFolder.newFolder("data")
        val store = SnapshotStore(root)
        val files = TestSnapshot.files()
        val manifest = TestSnapshot.manifestBytes(files)
        val first = store.install(manifest, files)

        val corrupted = files.toMutableMap()
        corrupted["champions.json"] = "corrupted".encodeToByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            store.install(manifest, corrupted)
        }

        val active = store.loadActive()
        assertEquals(first.patch, active?.patch)
        assertEquals("ahri", active?.champions?.champions?.single()?.id)
    }

    @Test
    fun malformedManifestIsRejected() {
        val store = SnapshotStore(temporaryFolder.newFolder("data"))
        assertThrows(Exception::class.java) {
            store.install("{not-json".encodeToByteArray(), emptyMap())
        }
        assertNull(store.loadActive())
    }
}
