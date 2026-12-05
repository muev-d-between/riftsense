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
) {
    val detectedCount: Int get() = allies.count { it != null } + enemies.count { it != null }
    val isEmpty: Boolean get() = detectedCount == 0
}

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
    if (left.isNotEmpty() && right.isNotEmpty()) return columnResult

    // Some clients expose a single vertical list of names. Preserve OCR order
    // and split it into the two teams; manual correction remains available.
    val ordered = matches.sortedBy { it.first.top }
    return LiveScanResult(
        allies = ordered.take(5).map { it.second }.padToFive(),
        enemies = ordered.drop(5).take(5).map { it.second }.padToFive(),
    )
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
