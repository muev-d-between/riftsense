package io.github.riftsense.core.engine

import io.github.riftsense.core.model.ArabicNamesFile
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionStats
import io.github.riftsense.core.model.ChampionTags
import io.github.riftsense.core.model.ChampionsFile
import io.github.riftsense.core.model.EngineConfig
import io.github.riftsense.core.model.ItemSelection
import io.github.riftsense.core.model.ItemsFile
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.MatchupEntry
import io.github.riftsense.core.model.MatchupFile
import io.github.riftsense.core.model.MatchupStats
import io.github.riftsense.core.model.NamedEntity
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.RuneSelection
import io.github.riftsense.core.model.RunesFile
import io.github.riftsense.core.model.SkillOrder
import io.github.riftsense.core.model.SpellsFile
import io.github.riftsense.core.model.TierFile

object EngineFixtures {
    const val PATCH = "7.3g"
    const val GENERATED_AT = "2026-12-04T17:30:00Z"

    fun champion(
        id: String,
        roles: List<String> = listOf("mid"),
        classes: List<String> = listOf("mage"),
        damage: String = "AP",
        frontline: Int = 0,
        engage: Int = 0,
        cc: Int = 1,
        peel: Int = 0,
        waveclear: Int = 2,
        healing: Int = 0,
        tankiness: Int = 0,
    ) = Champion(
        id = id,
        name = id.replaceFirstChar { it.uppercase() },
        arabicName = id,
        roles = roles,
        classes = classes,
        aliases = listOf(id),
        tags = ChampionTags(
            damage = damage,
            cc = cc,
            frontline = frontline,
            engage = engage,
            peel = peel,
            waveclear = waveclear,
            mobility = 1,
            range = if ("marksman" in classes || "mage" in classes) "ranged" else "melee",
            scaling = "mid",
            healing = healing,
            tankiness = tankiness,
        ),
    )

    fun baseSnapshot(
        champions: List<Champion> = defaultChampions(),
        stats: StatsProvider? = null,
    ): RiftSnapshot = RiftSnapshot(
        patch = PATCH,
        generatedAt = GENERATED_AT,
        champions = ChampionsFile(PATCH, champions),
        items = ItemsFile(
            PATCH,
            listOf(
                NamedEntity("ludens-echo", LocalizedName("Luden's Echo", "صدى لودن")),
                NamedEntity("sunfire-aegis", LocalizedName("Sunfire Aegis", "درع الشمس")),
                NamedEntity("mercurys-treads", LocalizedName("Mercury's Treads", "أحذية عطارد")),
                NamedEntity("plated-steelcaps", LocalizedName("Plated Steelcaps", "أحذية فولاذية")),
                NamedEntity("morellonomicon", LocalizedName("Morellonomicon", "موريلونوميكون")),
                NamedEntity("chempunk-chainsword", LocalizedName("Chempunk Chainsword", "سيف السلسلة")),
                NamedEntity("thornmail", LocalizedName("Thornmail", "درع الأشواك")),
                NamedEntity("void-staff", LocalizedName("Void Staff", "عصا الفراغ")),
                NamedEntity("lord-dominiks-regards", LocalizedName("Lord Dominik's Regards", "نظرة دومينيك")),
                NamedEntity("randuins-omen", LocalizedName("Randuin's Omen", "فأل راندوين")),
                NamedEntity("spirit-visage", LocalizedName("Spirit Visage", "وجه الروح")),
            ),
        ),
        runes = RunesFile(PATCH, listOf(NamedEntity("electrocute", LocalizedName("Electrocute", "الصعقة")))),
        spells = SpellsFile(PATCH, listOf(NamedEntity("flash", LocalizedName("Flash", "وميض")))),
        builds = mapOf(
            "ahri:mid" to build("ahri", "mid", "ludens-echo"),
            "yasuo:mid" to build("yasuo", "mid", "ludens-echo"),
            "lux:mid" to build("lux", "mid", "ludens-echo"),
            "vex:mid" to build("vex", "mid", "ludens-echo"),
            "garen:baron" to build("garen", "baron", "sunfire-aegis"),
            "leona:support" to build("leona", "support", "sunfire-aegis"),
            "jinx:dragon" to build("jinx", "dragon", "ludens-echo"),
        ),
        matchups = defaultMatchups(),
        tiers = mapOf(
            "mid" to TierFile(
                PATCH,
                "mid",
                mapOf("S+" to listOf("ahri"), "A" to listOf("yasuo"), "B" to listOf("lux", "vex")),
            ),
            "baron" to TierFile(PATCH, "baron", mapOf("A" to listOf("garen"))),
            "support" to TierFile(PATCH, "support", mapOf("A" to listOf("leona"))),
            "dragon" to TierFile(PATCH, "dragon", mapOf("A" to listOf("jinx"))),
        ),
        arabicNames = ArabicNamesFile(PATCH, emptyMap()),
        engineConfig = EngineConfig(),
    )

    fun defaultChampions() = listOf(
        champion("ahri", listOf("mid"), listOf("mage", "assassin"), damage = "AP", frontline = 0, engage = 1, cc = 2),
        champion("yasuo", listOf("mid", "baron"), listOf("fighter", "assassin"), damage = "AD", frontline = 1, engage = 1, cc = 1),
        champion("lux", listOf("mid", "support"), listOf("mage", "support"), damage = "AP", cc = 2, waveclear = 3),
        champion("vex", listOf("mid"), listOf("mage"), damage = "AP", cc = 2, waveclear = 3),
        champion("garen", listOf("baron"), listOf("fighter", "tank"), damage = "AD", frontline = 3, engage = 1, cc = 1, tankiness = 3),
        champion("leona", listOf("support"), listOf("tank", "support"), damage = "AP", frontline = 3, engage = 3, cc = 3, peel = 2, tankiness = 3),
        champion("jinx", listOf("dragon"), listOf("marksman"), damage = "AD", frontline = 0, engage = 0, cc = 1, waveclear = 3),
    )

    fun defaultMatchups(): Map<String, MatchupFile> = mapOf(
        "mid:ahri" to matchup(
            "ahri",
            "mid",
            vs = listOf(
                MatchupEntry("yasuo", 2),
                MatchupEntry("lux", 1),
                MatchupEntry("vex", -1),
            ),
            synergy = listOf(MatchupEntry("leona", 2)),
        ),
        "mid:yasuo" to matchup(
            "yasuo",
            "mid",
            vs = listOf(MatchupEntry("ahri", -2), MatchupEntry("lux", 1)),
        ),
        "mid:lux" to matchup(
            "lux",
            "mid",
            vs = listOf(MatchupEntry("ahri", -1), MatchupEntry("yasuo", -1)),
        ),
    )

    fun matchup(
        id: String,
        role: String,
        vs: List<MatchupEntry> = emptyList(),
        synergy: List<MatchupEntry> = emptyList(),
    ) = MatchupFile(PATCH, role, PATCH, vs, synergy)

    fun build(id: String, role: String, core: String) = Build(
        id = id,
        role = role,
        patch = PATCH,
        runes = RuneSelection("electrocute", emptyList()),
        spells = listOf("flash"),
        items = ItemSelection(core = listOf(core), boots = "mercurys-treads", enchant = ""),
        skillOrder = SkillOrder(listOf("Q", "E", "W"), listOf("Q", "E", "W")),
    )

    class FakeStats(
        private val championStats: Map<String, ChampionStats> = emptyMap(),
        private val matchups: Map<Pair<String, String>, MatchupStats> = emptyMap(),
    ) : StatsProvider {
        override fun championStats(championId: String) = championStats[championId]

        override fun matchupStats(championId: String, opponentId: String) =
            matchups[championId to opponentId]
    }
}
