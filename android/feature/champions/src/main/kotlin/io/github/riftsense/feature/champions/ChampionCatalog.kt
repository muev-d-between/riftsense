package io.github.riftsense.feature.champions

import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.MatchupEntry
import io.github.riftsense.core.model.MatchupFile
import io.github.riftsense.core.model.RiftSnapshot
import java.util.Locale

class ChampionCatalog(private val snapshot: RiftSnapshot) {
    private val championsById = snapshot.champions.champions.associateBy { it.id }
    private val itemsById = snapshot.items.items.associateBy { it.id }
    private val runesById = snapshot.runes.runes.associateBy { it.id }
    private val spellsById = snapshot.spells.spells.associateBy { it.id }
    private val searchIndex = championsById.mapValues { (_, champion) ->
        buildList {
            add(champion.name)
            add(champion.arabicName)
            add(champion.id)
            addAll(champion.aliases)
        }.map(::normalize)
    }

    val champions: List<Champion> = snapshot.champions.champions.sortedBy { it.name.lowercase(Locale.ROOT) }
    val patch: String = snapshot.patch
    val generatedAt: String = snapshot.generatedAt

    fun champion(id: String): Champion? = championsById[id]

    fun championName(id: String, language: String): String? {
        val champion = championsById[id] ?: return null
        return localized(LocalizedName(champion.name, champion.arabicName), language)
    }

    fun itemName(id: String, language: String): String =
        localizedName(itemsById[id]?.name, id, language)

    fun runeName(id: String, language: String): String =
        localizedName(runesById[id]?.name, id, language)

    fun spellName(id: String, language: String): String =
        localizedName(spellsById[id]?.name, id, language)

    fun localized(name: LocalizedName, language: String): String =
        if (language.startsWith("ar") && name.ar.isNotBlank()) name.ar else name.en

    fun search(query: String, role: String? = null, className: String? = null): List<Champion> {
        val normalized = normalize(query)
        return champions.filter { champion ->
            val roleMatches = role == null || role in champion.roles
            val classMatches = className == null || className in champion.classes
            if (!roleMatches || !classMatches) return@filter false
            normalized.isEmpty() || searchIndex.getValue(champion.id).any { it.contains(normalized) }
        }
    }

    fun tierFor(id: String, role: String): String? =
        snapshot.tiers[role]?.tiers?.entries?.firstOrNull { id in it.value }?.key

    fun buildFor(id: String, role: String): Build? = snapshot.builds["$id:$role"]

    fun matchupsFor(id: String, role: String): MatchupFile? = snapshot.matchups["$role:$id"]

    fun bestMatchups(id: String, role: String, limit: Int = 3): List<MatchupEntry> =
        matchupsFor(id, role)?.vs
            ?.sortedWith(compareByDescending<MatchupEntry> { it.rating }.thenBy { it.id })
            ?.take(limit)
            .orEmpty()

    fun worstMatchups(id: String, role: String, limit: Int = 2): List<MatchupEntry> =
        matchupsFor(id, role)?.vs
            ?.sortedWith(compareBy<MatchupEntry> { it.rating }.thenBy { it.id })
            ?.take(limit)
            .orEmpty()

    fun tierSections(role: String): List<TierSection> {
        val tierFile = snapshot.tiers[role] ?: return emptyList()
        return TIER_ORDER.mapNotNull { label ->
            val ids = tierFile.tiers[label].orEmpty()
            if (ids.isEmpty()) {
                null
            } else {
                TierSection(
                    label = label,
                    champions = ids.mapNotNull(championsById::get)
                        .sortedBy { it.name.lowercase(Locale.ROOT) },
                )
            }
        }
    }

    fun rolesFor(id: String): List<String> = championsById[id]?.roles.orEmpty()

    fun primaryRole(champion: Champion, selectedRole: String?): String =
        selectedRole?.takeIf { it in champion.roles } ?: champion.roles.firstOrNull() ?: "mid"

    private fun localizedName(name: LocalizedName?, fallback: String, language: String): String {
        if (name != null) return localized(name, language)
        return fallback.replace('-', ' ')
    }

    companion object {
        val TIER_ORDER = listOf("S+", "S", "A", "B", "C", "D")
        val ROLE_ORDER = listOf("baron", "jungle", "mid", "dragon", "support")
        val CLASS_ORDER = listOf("assassin", "fighter", "mage", "marksman", "support", "tank")

        fun normalize(value: String): String {
            var text = value.lowercase(Locale.ROOT)
            text = text.replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
            text = text
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ٱ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .replace("\u0640", "")
            return text.replace(Regex("\\s+"), " ").trim()
        }
    }
}

data class TierSection(
    val label: String,
    val champions: List<Champion>,
)
