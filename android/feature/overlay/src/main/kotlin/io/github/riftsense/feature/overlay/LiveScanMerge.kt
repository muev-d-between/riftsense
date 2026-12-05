package io.github.riftsense.feature.overlay

import io.github.riftsense.core.engine.DraftBoard
import io.github.riftsense.core.engine.DraftTarget

fun mergeLiveScan(
    board: DraftBoard,
    update: LiveScanResult,
    manualTargets: Set<DraftTarget>,
): DraftBoard {
    var merged = if (update.myRole != null) board.copy(myRole = update.myRole) else board
    fun fill(target: DraftTarget, championId: String?) {
        if (championId == null || target in manualTargets) return
        if (merged.championAt(target) != null) return
        if (merged.allies.any { it.championId == championId } ||
            merged.enemies.any { it.championId == championId }
        ) {
            return
        }
        merged = merged.select(target, championId)
    }
    update.allies.forEachIndexed { index, id -> fill(DraftTarget.Ally(index), id) }
    update.enemies.forEachIndexed { index, id -> fill(DraftTarget.Enemy(index), id) }
    return merged
}
