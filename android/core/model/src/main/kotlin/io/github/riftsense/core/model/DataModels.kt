package io.github.riftsense.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocalizedName(
    val en: String,
    val ar: String,
)

@Serializable
data class ChampionTags(
    @SerialName("damage") val damage: String? = null,
    @SerialName("cc") val cc: Int? = null,
    @SerialName("frontline") val frontline: Int? = null,
    @SerialName("engage") val engage: Int? = null,
    @SerialName("peel") val peel: Int? = null,
    @SerialName("waveclear") val waveclear: Int? = null,
    @SerialName("mobility") val mobility: Int? = null,
    @SerialName("range") val range: String? = null,
    @SerialName("scaling") val scaling: String? = null,
    @SerialName("healing") val healing: Int? = null,
    @SerialName("tankiness") val tankiness: Int? = null,
)

@Serializable
data class Champion(
    val id: String,
    val name: String,
    val arabicName: String,
    val roles: List<String> = emptyList(),
    val classes: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    val image: String? = null,
    val verified: Boolean = false,
    val source: String = "seed",
    val tags: ChampionTags? = null,
)

@Serializable
data class ChampionsFile(
    val patch: String,
    val champions: List<Champion>,
)

@Serializable
data class NamedEntity(
    val id: String,
    val name: LocalizedName,
    val verified: Boolean = false,
    val source: String = "seed",
)

@Serializable
data class ItemsFile(
    val patch: String,
    val items: List<NamedEntity>,
)

@Serializable
data class RunesFile(
    val patch: String,
    val runes: List<NamedEntity>,
)

@Serializable
data class SpellsFile(
    val patch: String,
    val spells: List<NamedEntity>,
)

@Serializable
data class RuneSelection(
    val keystone: String,
    val secondary: List<String> = emptyList(),
)

@Serializable
data class ItemSelection(
    val core: List<String> = emptyList(),
    val boots: String? = null,
    val enchant: String? = null,
    val situational: List<String> = emptyList(),
)

@Serializable
data class SkillOrder(
    val first3: List<String>,
    val max: List<String>,
)

@Serializable
data class Build(
    val id: String,
    val role: String,
    val patch: String,
    val runes: RuneSelection,
    val spells: List<String> = emptyList(),
    val items: ItemSelection,
    val skillOrder: SkillOrder,
    val verified: Boolean = false,
    val source: String = "seed",
)

@Serializable
data class MatchupEntry(
    val id: String,
    val rating: Int,
    val note: LocalizedName? = null,
)

@Serializable
data class MatchupFile(
    val id: String,
    val role: String,
    val patch: String,
    val vs: List<MatchupEntry> = emptyList(),
    val synergy: List<MatchupEntry> = emptyList(),
)

@Serializable
data class TierFile(
    val patch: String,
    val role: String,
    val tiers: Map<String, List<String>>,
)

@Serializable
data class ArabicNamesFile(
    val patch: String,
    val names: Map<String, String>,
)

@Serializable
data class ManifestFile(
    val path: String,
    val sha256: String,
    val bytes: Long,
)

@Serializable
data class DataManifest(
    val schemaVersion: Int,
    val patch: String,
    val generatedAt: String,
    val files: List<ManifestFile>,
)

data class RiftSnapshot(
    val patch: String,
    val generatedAt: String,
    val champions: ChampionsFile,
    val items: ItemsFile,
    val runes: RunesFile,
    val spells: SpellsFile,
    val builds: Map<String, Build>,
    val matchups: Map<String, MatchupFile>,
    val tiers: Map<String, TierFile>,
    val arabicNames: ArabicNamesFile,
    val engineConfig: EngineConfig = EngineConfig(),
    val buildRules: BuildRules = BuildRules(),
)

data class DataStatus(
    val patch: String,
    val championCount: Int,
    val generatedAt: String? = null,
)
