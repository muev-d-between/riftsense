package io.github.riftsense.champions

import io.github.riftsense.core.model.ArabicNamesFile
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionTags
import io.github.riftsense.core.model.ChampionsFile
import io.github.riftsense.core.model.ItemSelection
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.MatchupEntry
import io.github.riftsense.core.model.MatchupFile
import io.github.riftsense.core.model.NamedEntity
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.RuneSelection
import io.github.riftsense.core.model.SkillOrder
import io.github.riftsense.core.model.SpellsFile
import io.github.riftsense.core.model.RunesFile
import io.github.riftsense.core.model.TierFile

object ChampionFixture {
    const val PATCH = "7.3g"
    const val GENERATED_AT = "2026-12-04T00:00:00Z"

    fun snapshot(): RiftSnapshot {
        val ahri = champion("ahri", "Ahri", "آري", listOf("mid"), listOf("mage", "assassin"))
        val lux = champion("lux", "Lux", "لوكس", listOf("mid", "support"), listOf("mage", "support"))
        val yasuo = champion("yasuo", "Yasuo", "ياسو", listOf("mid"), listOf("fighter", "assassin"))
        val jinx = champion("jinx", "Jinx", "جينكس", listOf("dragon"), listOf("marksman"))
        return RiftSnapshot(
            patch = PATCH,
            generatedAt = GENERATED_AT,
            champions = ChampionsFile(PATCH, listOf(ahri, jinx, lux, yasuo)),
            items = io.github.riftsense.core.model.ItemsFile(
                PATCH,
                listOf(
                    NamedEntity("ludens-echo", LocalizedName("Luden's Echo", "صدى لودن")),
                    NamedEntity("rabadons-deathcap", LocalizedName("Rabadon's Deathcap", "قبعة رابادون")),
                    NamedEntity("ardent-censer", LocalizedName("Ardent Censer", "مبخرة الغيرة")),
                    NamedEntity("sorcerers-shoes", LocalizedName("Sorcerer's Shoes", "حذاء الساحر")),
                    NamedEntity("ionian-boots-of-lucidity", LocalizedName("Ionian Boots of Lucidity", "حذاء أيونيا")),
                ),
            ),
            runes = RunesFile(
                PATCH,
                listOf(
                    NamedEntity("electrocute", LocalizedName("Electrocute", "الصعقة")),
                    NamedEntity("aery", LocalizedName("Summon Aery", "استدعاء إيري")),
                    NamedEntity("brutal", LocalizedName("Brutal", "وحشي")),
                ),
            ),
            spells = SpellsFile(
                PATCH,
                listOf(
                    NamedEntity("flash", LocalizedName("Flash", "وميض")),
                    NamedEntity("ignite", LocalizedName("Ignite", "إشعال")),
                ),
            ),
            builds = mapOf(
                "ahri:mid" to build("ahri", "mid", "sorcerers-shoes", "ludens-echo", "rabadons-deathcap"),
                "lux:mid" to build("lux", "mid", "sorcerers-shoes", "ludens-echo", "rabadons-deathcap"),
                "lux:support" to build("lux", "support", "ionian-boots-of-lucidity", "ardent-censer", "ludens-echo"),
                "jinx:dragon" to build("jinx", "dragon", "sorcerers-shoes", "ludens-echo", "rabadons-deathcap"),
            ),
            matchups = mapOf(
                "mid:ahri" to MatchupFile(
                    id = "ahri",
                    role = "mid",
                    patch = PATCH,
                    vs = listOf(
                        MatchupEntry("yasuo", 1),
                        MatchupEntry("lux", -1),
                    ),
                ),
            ),
            tiers = mapOf(
                "mid" to TierFile(
                    patch = PATCH,
                    role = "mid",
                    tiers = mapOf("S+" to listOf("ahri"), "A" to listOf("lux"), "B" to listOf("yasuo")),
                ),
                "support" to TierFile(
                    patch = PATCH,
                    role = "support",
                    tiers = mapOf("A" to listOf("lux")),
                ),
                "dragon" to TierFile(
                    patch = PATCH,
                    role = "dragon",
                    tiers = mapOf("S+" to listOf("jinx")),
                ),
                "baron" to TierFile(PATCH, "baron", mapOf("B" to emptyList())),
                "jungle" to TierFile(PATCH, "jungle", mapOf("B" to emptyList())),
            ),
            arabicNames = ArabicNamesFile(PATCH, emptyMap()),
        )
    }

    private fun champion(
        id: String,
        name: String,
        arabicName: String,
        roles: List<String>,
        classes: List<String>,
    ) = Champion(
        id = id,
        name = name,
        arabicName = arabicName,
        roles = roles,
        classes = classes,
        aliases = listOf(id),
        tags = ChampionTags(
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
        ),
    )

    private fun build(id: String, role: String, boots: String, core: String, second: String) = Build(
        id = id,
        role = role,
        patch = PATCH,
        runes = RuneSelection("electrocute", listOf("brutal")),
        spells = listOf("flash", "ignite"),
        items = ItemSelection(
            core = listOf(core, second),
            boots = boots,
            situational = listOf("ardent-censer"),
        ),
        skillOrder = SkillOrder(listOf("Q", "E", "W"), listOf("Q", "W", "E")),
    )
}
