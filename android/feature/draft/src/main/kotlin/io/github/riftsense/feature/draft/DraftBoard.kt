package io.github.riftsense.feature.draft

import io.github.riftsense.core.engine.DraftPick
import io.github.riftsense.core.engine.DraftState

data class DraftSlot(
    val role: String,
    val championId: String? = null,
)

sealed interface DraftTarget {
    data class Ally(val index: Int) : DraftTarget
    data class Enemy(val index: Int) : DraftTarget
    data class Ban(val index: Int) : DraftTarget
}

data class DraftBoard(
    val myRole: String = "mid",
    val allies: List<DraftSlot> = defaultSlots(),
    val enemies: List<DraftSlot> = defaultSlots(),
    val bans: List<String?> = List(10) { null },
    val championPool: Set<String> = emptySet(),
) {
    fun slot(target: DraftTarget): DraftSlot? = when (target) {
        is DraftTarget.Ally -> allies.getOrNull(target.index)
        is DraftTarget.Enemy -> enemies.getOrNull(target.index)
        is DraftTarget.Ban -> null
    }

    fun championAt(target: DraftTarget): String? = when (target) {
        is DraftTarget.Ally -> allies.getOrNull(target.index)?.championId
        is DraftTarget.Enemy -> enemies.getOrNull(target.index)?.championId
        is DraftTarget.Ban -> bans.getOrNull(target.index)
    }

    fun select(target: DraftTarget, championId: String): DraftBoard {
        val cleanedAllies = allies.map { slot ->
            if (slot.championId == championId) slot.copy(championId = null) else slot
        }
        val cleanedEnemies = enemies.map { slot ->
            if (slot.championId == championId) slot.copy(championId = null) else slot
        }
        val cleanedBans = bans.map { if (it == championId) null else it }
        return when (target) {
            is DraftTarget.Ally -> copy(
                allies = cleanedAllies.mapIndexed { index, slot ->
                    if (index == target.index) slot.copy(championId = championId) else slot
                },
                enemies = cleanedEnemies,
                bans = cleanedBans,
            )

            is DraftTarget.Enemy -> copy(
                allies = cleanedAllies,
                enemies = cleanedEnemies.mapIndexed { index, slot ->
                    if (index == target.index) slot.copy(championId = championId) else slot
                },
                bans = cleanedBans,
            )

            is DraftTarget.Ban -> copy(
                allies = cleanedAllies,
                enemies = cleanedEnemies,
                bans = cleanedBans.mapIndexed { index, existing ->
                    if (index == target.index) championId else existing
                },
            )
        }
    }

    fun clear(target: DraftTarget): DraftBoard = when (target) {
        is DraftTarget.Ally -> copy(
            allies = allies.mapIndexed { index, slot ->
                if (index == target.index) slot.copy(championId = null) else slot
            },
        )

        is DraftTarget.Enemy -> copy(
            enemies = enemies.mapIndexed { index, slot ->
                if (index == target.index) slot.copy(championId = null) else slot
            },
        )

        is DraftTarget.Ban -> copy(
            bans = bans.mapIndexed { index, existing ->
                if (index == target.index) null else existing
            },
        )
    }

    fun withRole(role: String): DraftBoard =
        if (role in ROLE_ORDER) copy(myRole = role) else this

    fun togglePool(championId: String): DraftBoard =
        if (championId in championPool) {
            copy(championPool = championPool - championId)
        } else {
            copy(championPool = championPool + championId)
        }

    fun myChampion(): String? =
        allies.firstOrNull { it.role == myRole }?.championId

    fun toEngineState(): DraftState = DraftState(
        myRole = myRole,
        allies = allies
            .filter { it.role != myRole }
            .mapNotNull { slot -> slot.championId?.let { DraftPick(it, slot.role) } },
        enemies = enemies.mapNotNull { slot ->
            slot.championId?.let { DraftPick(it, slot.role) }
        },
        bans = bans.filterNotNull().toSet(),
        championPool = championPool,
        myChampion = myChampion(),
    )

    companion object {
        val ROLE_ORDER = listOf("baron", "jungle", "mid", "dragon", "support")

        fun defaultSlots(): List<DraftSlot> = ROLE_ORDER.map { DraftSlot(role = it) }
    }
}
