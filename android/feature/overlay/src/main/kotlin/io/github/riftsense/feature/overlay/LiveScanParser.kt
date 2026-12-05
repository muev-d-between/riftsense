package io.github.riftsense.feature.overlay

import io.github.riftsense.core.model.Champion
import java.text.Normalizer

data class ScanLine(
    val text: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val centerX: Int get() = (left + right) / 2
}

data class LiveScanResult(
    val allies: List<String?>,
    val enemies: List<String?>,
    val myRole: String? = null,
) {
    val detectedCount: Int get() = allies.count { it != null } + enemies.count { it != null }
    val isEmpty: Boolean get() = detectedCount == 0
}

private val ROLE_ORDER = listOf("baron", "jungle", "mid", "dragon", "support")
private val ROLE_LABELS = mapOf(
    "baron" to 0,
    "jungle" to 1,
    "mid" to 2,
    "dragon" to 3,
    "support" to 4,
    "البارون" to 0,
    "الغابة" to 1,
    "الوسط" to 2,
    "التنانين" to 3,
    "الدعم" to 4,
)

fun parseLiveScan(
    lines: List<ScanLine>,
    champions: List<Champion>,
    contentWidth: Int,
): LiveScanResult {
    val matches = lines.mapNotNull { line ->
        val champion = matchChampion(line.text, champions) ?: return@mapNotNull null
        line to champion.id
    }.distinctBy { it.second }

    if (matches.isEmpty()) return LiveScanResult(List(5) { null }, List(5) { null })

    val split = contentWidth / 2
    val left = matches.filter { it.first.centerX < split }.sortedBy { it.first.top }
    val right = matches.filter { it.first.centerX >= split }.sortedBy { it.first.top }
    val columnResult = LiveScanResult(
        allies = left.map { it.second }.take(5).padToFive(),
        enemies = right.map { it.second }.take(5).padToFive(),
    )
    val allyRoles = roleSlots(lines, split, leftSide = true)
    val enemyRoles = roleSlots(lines, split, leftSide = false)
    val byRole = LiveScanResult(
        allies = assignByRole(left, allyRoles),
        enemies = assignByRole(right, enemyRoles),
        myRole = detectMyRole(lines, split, allyRoles),
    )
    if (byRole.detectedCount >= left.size + right.size && byRole.detectedCount > 0) {
        return byRole
    }
    if (left.isNotEmpty() && right.isNotEmpty()) return columnResult

    // Some clients expose a single vertical list of names. Preserve OCR order
    // and split it into the two teams; manual correction remains available.
    val ordered = matches.sortedBy { it.first.top }
    return LiveScanResult(
        allies = ordered.take(5).map { it.second }.padToFive(),
        enemies = ordered.drop(5).take(5).map { it.second }.padToFive(),
    )
}

private fun roleSlots(lines: List<ScanLine>, split: Int, leftSide: Boolean): Map<Int, ScanLine> =
    lines.mapNotNull { line ->
        val role = ROLE_LABELS[normalize(line.text)] ?: return@mapNotNull null
        val onLeft = line.centerX < split
        if (onLeft != leftSide) return@mapNotNull null
        role to line
    }.toMap()

private fun assignByRole(
    matches: List<Pair<ScanLine, String>>,
    roles: Map<Int, ScanLine>,
): List<String?> {
    if (matches.isEmpty()) return List(5) { null }
    if (roles.size < 3) return matches.sortedBy { it.first.top }.map { it.second }.take(5).padToFive()
    val slots = MutableList<String?>(5) { null }
    matches.forEach { (line, championId) ->
        val role = roles.minByOrNull { (_, roleLine) ->
            kotlin.math.abs(roleLine.centerX - line.centerX) +
                kotlin.math.abs(roleLine.top - line.top)
        }?.key ?: return@forEach
        if (slots[role] == null) slots[role] = championId
    }
    return slots
}

private fun detectMyRole(
    lines: List<ScanLine>,
    split: Int,
    allyRoles: Map<Int, ScanLine>,
): String? {
    val marker = lines.firstOrNull { normalize(it.text) in setOf("you", "انت") } ?: return null
    if (marker.centerX >= split) return null
    if (allyRoles.isNotEmpty()) {
        return allyRoles.minByOrNull { (_, line) ->
            kotlin.math.abs(line.top - marker.top)
        }?.key?.let { ROLE_ORDER.getOrNull(it) }
    }
    val row = lines.filter { it.centerX < split }
        .sortedBy { it.top }
        .indexOfFirst { it.top >= marker.top }
    return ROLE_ORDER.getOrNull(if (row < 0) 4 else row)
}

private fun matchChampion(text: String, champions: List<Champion>): Champion? {
    val normalized = normalize(text)
    if (normalized.length < 2) return null
    return champions
        .asSequence()
        .flatMap { champion ->
            sequenceOf(champion.name, champion.arabicName) + champion.aliases.asSequence()
        }
        .map { normalize(it) to it }
        .filter { (name, _) -> name.length >= 2 && normalized.contains(name) }
        .maxByOrNull { (name, _) -> name.length }
        ?.let { (_, name) ->
            champions.firstOrNull { champion ->
                champion.name == name || champion.arabicName == name || name in champion.aliases
            }
        }
}

private fun normalize(value: String): String =
    Normalizer.normalize(value, Normalizer.Form.NFKD)
        .lowercase()
        .replace(Regex("[^\\p{L}\\p{N}]"), "")

private fun List<String>.padToFive(): List<String?> =
    take(5).map { it as String? } + List((5 - size).coerceAtLeast(0)) { null }
