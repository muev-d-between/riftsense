package io.github.riftsense.core.data

import io.github.riftsense.core.model.ArabicNamesFile
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionsFile
import io.github.riftsense.core.model.DataManifest
import io.github.riftsense.core.model.ItemSelection
import io.github.riftsense.core.model.ItemsFile
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.ManifestFile
import io.github.riftsense.core.model.MatchupEntry
import io.github.riftsense.core.model.MatchupFile
import io.github.riftsense.core.model.NamedEntity
import io.github.riftsense.core.model.RuneSelection
import io.github.riftsense.core.model.RunesFile
import io.github.riftsense.core.model.SkillOrder
import io.github.riftsense.core.model.SpellsFile
import io.github.riftsense.core.model.TierFile
import kotlinx.serialization.encodeToString

object TestSnapshot {
    const val PATCH = "7.3g"
    const val GENERATED_AT = "2026-12-04T00:00:00Z"

    fun files(generatedAt: String = GENERATED_AT): Map<String, ByteArray> {
        val files = linkedMapOf<String, ByteArray>()
        files["champions.json"] = SnapshotJson.encodeToString(
            ChampionsFile(
                patch = PATCH,
                champions = listOf(
                    Champion(
                        id = "ahri",
                        name = "Ahri",
                        arabicName = "آري",
                        roles = listOf("mid"),
                        classes = listOf("mage"),
                        aliases = listOf("ahri"),
                    ),
                ),
            ),
        ).encodeToByteArray()
        files["items.json"] = SnapshotJson.encodeToString(
            ItemsFile(
                patch = PATCH,
                items = listOf(
                    NamedEntity("ludens-echo", LocalizedName("Luden's Echo", "صدى لودن")),
                ),
            ),
        ).encodeToByteArray()
        files["runes.json"] = SnapshotJson.encodeToString(
            RunesFile(
                patch = PATCH,
                runes = listOf(NamedEntity("electrocute", LocalizedName("Electrocute", "الصعقة"))),
            ),
        ).encodeToByteArray()
        files["spells.json"] = SnapshotJson.encodeToString(
            SpellsFile(
                patch = PATCH,
                spells = listOf(NamedEntity("flash", LocalizedName("Flash", "وميض"))),
            ),
        ).encodeToByteArray()
        files["ar_names.json"] = SnapshotJson.encodeToString(
            ArabicNamesFile(PATCH, mapOf("ahri" to "آري")),
        ).encodeToByteArray()
        files["builds/ahri.json"] = SnapshotJson.encodeToString(
            Build(
                id = "ahri",
                role = "mid",
                patch = PATCH,
                runes = RuneSelection("electrocute", listOf("brutal")),
                spells = listOf("flash", "ignite"),
                items = ItemSelection(
                    core = listOf("ludens-echo"),
                    boots = "ionian-boots",
                    enchant = "stasis-enchant",
                ),
                skillOrder = SkillOrder(listOf("Q", "E", "W"), listOf("Q", "E", "W")),
            ),
        ).encodeToByteArray()
        files["matchups/mid/ahri.json"] = SnapshotJson.encodeToString(
            MatchupFile(
                id = "ahri",
                role = "mid",
                patch = PATCH,
                vs = listOf(MatchupEntry("yasuo", 1)),
            ),
        ).encodeToByteArray()
        files["tiers/mid.json"] = SnapshotJson.encodeToString(
            TierFile(PATCH, "mid", mapOf("S" to listOf("ahri"))),
        ).encodeToByteArray()
        return files
    }

    fun manifestBytes(
        files: Map<String, ByteArray>,
        generatedAt: String = GENERATED_AT,
    ): ByteArray = SnapshotJson.encodeToString(
        DataManifest(
            schemaVersion = SnapshotCodec.SCHEMA_VERSION,
            patch = PATCH,
            generatedAt = generatedAt,
            files = files.map { (path, bytes) ->
                ManifestFile(
                    path = path,
                    sha256 = ManifestVerifier.sha256(bytes),
                    bytes = bytes.size.toLong(),
                )
            },
        ),
    ).encodeToByteArray()
}
