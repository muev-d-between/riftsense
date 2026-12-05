package io.github.riftsense.feature.overlay

object LiveScanGate {
    private val loadingMarkers = listOf(
        "less vulnerable to ganks",
        "baron pit",
        "pit",
        "ganks",
        "retrieving version",
        "loading",
        "vs",
    )
    private val roleAnchors = listOf(
        "baron",
        "jungle",
        "mid",
        "dragon",
        "support",
        "ban",
        "bans",
        "pick",
        "picks",
        "البارون",
        "الغابة",
        "الوسط",
        "التنانين",
        "الدعم",
        "حظر",
        "اختيار",
    )
    private val timer = Regex("""\b\d{1,2}:\d{2}\b""")

    fun isChampionSelect(text: String): Boolean {
        val lower = text.lowercase()
        if (loadingMarkers.any { lower.contains(it) }) return false
        if (timer.containsMatchIn(text)) return true
        val lines = lower.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return lines.any { line ->
            roleAnchors.any { anchor -> line == anchor || line.startsWith("$anchor ") }
        }
    }
}
