package io.github.riftsense.core.data

import io.github.riftsense.core.model.ArabicNamesFile
import io.github.riftsense.core.model.ChampionsFile
import io.github.riftsense.core.model.ItemsFile
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.RunesFile
import io.github.riftsense.core.model.SpellsFile
import org.junit.Assert.assertSame
import org.junit.Test

class SnapshotSelectionTest {

    @Test
    fun missingActiveSnapshotUsesBundled() {
        val bundled = snapshot("2026-12-04T00:00:00Z")
        assertSame(bundled, selectSnapshot(null, null) { bundled })
    }

    @Test
    fun newerBundledSnapshotWinsOverStaleActive() {
        val active = snapshot("2026-12-01T00:00:00Z")
        val bundled = snapshot("2026-12-04T00:00:00Z")
        assertSame(
            bundled,
            selectSnapshot(active, bundled.generatedAt) { bundled },
        )
    }

    @Test
    fun newerActiveSnapshotWinsOverBundled() {
        val active = snapshot("2026-12-05T00:00:00Z")
        val bundled = snapshot("2026-12-04T00:00:00Z")
        assertSame(
            active,
            selectSnapshot(active, bundled.generatedAt) { bundled },
        )
    }

    @Test
    fun brokenBundledSnapshotKeepsActive() {
        val active = snapshot("2026-12-01T00:00:00Z")
        assertSame(
            active,
            selectSnapshot(active, "2026-12-04T00:00:00Z") {
                error("broken assets")
            },
        )
    }

    private fun snapshot(generatedAt: String) = RiftSnapshot(
        patch = "7.3g",
        generatedAt = generatedAt,
        champions = ChampionsFile("7.3g", emptyList()),
        items = ItemsFile("7.3g", emptyList()),
        runes = RunesFile("7.3g", emptyList()),
        spells = SpellsFile("7.3g", emptyList()),
        builds = emptyMap(),
        matchups = emptyMap(),
        tiers = emptyMap(),
        arabicNames = ArabicNamesFile("7.3g", emptyMap()),
    )
}
