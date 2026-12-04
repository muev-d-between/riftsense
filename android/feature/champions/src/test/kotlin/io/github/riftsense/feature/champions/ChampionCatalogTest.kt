package io.github.riftsense.feature.champions

import io.github.riftsense.core.model.ArabicNamesFile
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionTags
import io.github.riftsense.core.model.ChampionsFile
import io.github.riftsense.core.model.ItemSelection
import io.github.riftsense.core.model.ItemsFile
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.MatchupEntry
import io.github.riftsense.core.model.MatchupFile
import io.github.riftsense.core.model.NamedEntity
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.RuneSelection
import io.github.riftsense.core.model.RunesFile
import io.github.riftsense.core.model.SkillOrder
import io.github.riftsense.core.model.SpellsFile
import io.github.riftsense.core.model.TierFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChampionCatalogTest {
    private val champions = listOf(
        Champion(
            id = "ahri",
            name = "Ahri",
            arabicName = "آري",
            roles = listOf("mid"),
            classes = listOf("mage", "assassin"),
            aliases = listOf("ahri", "اري"),
            tags = tags(),
        ),
        Champion(
            id = "lux",
            name = "Lux",
            arabicName = "لوكس",
            roles = listOf("mid", "support"),
            classes = listOf("mage", "support"),
            aliases = listOf("lux"),
            tags = tags(),
        ),
        Champion(
            id = "yasuo",
            name = "Yasuo",
            arabicName = "ياسو",
            roles = listOf("mid"),
            classes = listOf("fighter", "assassin"),
            aliases = listOf("yasuo"),
            tags = tags(),
        ),
        Champion(
            id = "jinx",
            name = "Jinx",
            arabicName = "جينكس",
            roles = listOf("dragon"),
            classes = listOf("marksman"),
            aliases = listOf("jinx"),
            tags = tags(),
        ),
        Champion(
            id = "miss-fortune",
            name = "Miss Fortune",
            arabicName = "ميس فورتشن",
            roles = listOf("dragon"),
            classes = listOf("marksman"),
            aliases = listOf("miss-fortune", "mf"),
            tags = tags(),
        ),
    )

    private val snapshot = RiftSnapshot(
        patch = "7.3g",
        generatedAt = "2026-12-04T00:00:00Z",
        champions = ChampionsFile("7.3g", champions),
        items = ItemsFile(
            "7.3g",
            listOf(NamedEntity("ludens-echo", LocalizedName("Luden's Echo", "صدى لودن"))),
        ),
        runes = RunesFile(
            "7.3g",
            listOf(NamedEntity("electrocute", LocalizedName("Electrocute", "الصعقة"))),
        ),
        spells = SpellsFile(
            "7.3g",
            listOf(NamedEntity("flash", LocalizedName("Flash", "وميض"))),
        ),
        builds = mapOf(
            "ahri:mid" to build("ahri", "mid"),
            "lux:mid" to build("lux", "mid"),
            "lux:support" to build("lux", "support"),
        ),
        matchups = mapOf(
            "mid:ahri" to MatchupFile(
                id = "ahri",
                role = "mid",
                patch = "7.3g",
                vs = listOf(
                    MatchupEntry("yasuo", 1),
                    MatchupEntry("lux", -1),
                    MatchupEntry("jinx", 0),
                ),
            ),
        ),
        tiers = mapOf(
            "mid" to TierFile(
                patch = "7.3g",
                role = "mid",
                tiers = mapOf("S+" to listOf("ahri"), "A" to listOf("lux"), "B" to listOf("yasuo")),
            ),
            "support" to TierFile(
                patch = "7.3g",
                role = "support",
                tiers = mapOf("A" to listOf("lux")),
            ),
            "dragon" to TierFile(
                patch = "7.3g",
                role = "dragon",
                tiers = mapOf("S" to listOf("jinx"), "B" to listOf("miss-fortune")),
            ),
        ),
        arabicNames = ArabicNamesFile("7.3g", emptyMap()),
    )

    private val catalog = ChampionCatalog(snapshot)

    @Test
    fun englishArabicAndAliasSearchMatch() {
        assertEquals(listOf("ahri"), catalog.search("ahri").map { it.id })
        assertEquals(listOf("ahri"), catalog.search("آري").map { it.id })
        assertEquals(listOf("ahri"), catalog.search("أري").map { it.id })
        assertEquals(listOf("ahri"), catalog.search("اري").map { it.id })
        assertEquals(listOf("miss-fortune"), catalog.search("mf").map { it.id })
        assertEquals(listOf("lux"), catalog.search("لوكس").map { it.id })
    }

    @Test
    fun roleAndClassFiltersCombine() {
        assertEquals(listOf("jinx", "miss-fortune"), catalog.search("", role = "dragon").map { it.id })
        assertEquals(
            listOf("ahri", "yasuo"),
            catalog.search("", className = "assassin").map { it.id },
        )
        assertEquals(
            listOf("yasuo"),
            catalog.search("", role = "mid", className = "fighter").map { it.id },
        )
    }

    @Test
    fun multiRoleTierAndBuildLookupUseSelectedRole() {
        assertEquals("S+", catalog.tierFor("ahri", "mid"))
        assertEquals("A", catalog.tierFor("lux", "support"))
        assertEquals("A", catalog.tierFor("lux", "mid"))
        assertEquals("mid", catalog.buildFor("lux", "mid")?.role)
        assertEquals("support", catalog.buildFor("lux", "support")?.role)
        assertNull(catalog.buildFor("ahri", "support"))
    }

    @Test
    fun matchupOrderingPutsBestFirstAndWorstFirst() {
        assertEquals(listOf("yasuo", "jinx", "lux"), catalog.bestMatchups("ahri", "mid").map { it.id })
        assertEquals(listOf("lux", "jinx"), catalog.worstMatchups("ahri", "mid").map { it.id })
    }

    @Test
    fun tierSectionsSkipEmptyTiersAndKeepOrder() {
        val sections = catalog.tierSections("mid")
        assertEquals(listOf("S+", "A", "B"), sections.map { it.label })
        assertEquals(listOf("ahri"), sections.first().champions.map { it.id })
    }

    @Test
    fun searchManyChampionsStaysUnderFiftyMilliseconds() {
        val many = (1..150).map { index ->
            champions.first().copy(id = "ahri-$index", name = "Ahri $index", aliases = listOf("ahri-$index"))
        }
        val large = ChampionCatalog(snapshot.copy(champions = ChampionsFile("7.3g", many)))
        repeat(5) { large.search("ahri") }
        val started = System.nanoTime()
        val results = large.search("ahri")
        val elapsedMs = (System.nanoTime() - started) / 1_000_000
        assertEquals(150, results.size)
        assertTrue("search took ${elapsedMs}ms", elapsedMs < 50)
    }

    private fun build(id: String, role: String) = Build(
        id = id,
        role = role,
        patch = "7.3g",
        runes = RuneSelection("electrocute", listOf("brutal")),
        spells = listOf("flash", "ignite"),
        items = ItemSelection(core = listOf("ludens-echo"), boots = "sorcerers-shoes"),
        skillOrder = SkillOrder(listOf("Q", "E", "W"), listOf("Q", "W", "E")),
    )

    private fun tags() = ChampionTags(
        damage = "AP",
        cc = 1,
        frontline = 0,
        engage = 0,
        peel = 0,
        waveclear = 2,
        mobility = 2,
        range = "ranged",
        scaling = "mid",
        healing = 0,
        tankiness = 0,
    )
}
