package io.github.riftsense.core.engine

import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.BuildRule
import io.github.riftsense.core.model.BuildRules
import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.RuleAction
import io.github.riftsense.core.model.RuleCondition

class AdaptiveBuildEngine(
    private val snapshot: RiftSnapshot,
    private val rules: BuildRules = snapshot.buildRules,
) {
    fun adapt(
        base: Build,
        champion: Champion,
        enemies: List<Champion>,
    ): AdaptiveBuildResult {
        var current = base
        val adjustments = mutableListOf<BuildAdjustment>()
        val ordered = rules.rules.sortedWith(compareByDescending<BuildRule> { it.priority }.thenBy { it.id })
        for (rule in ordered) {
            if (!matches(rule.condition, champion, enemies)) continue
            val result = apply(rule.action, current)
            if (result.changed) {
                current = result.build
                adjustments += BuildAdjustment(
                    ruleId = rule.id,
                    slot = rule.action.slot,
                    added = result.added,
                    removed = result.removed,
                    reason = rule.reason,
                )
            }
        }
        return AdaptiveBuildResult(base = base, build = current, adjustments = adjustments)
    }

    private fun matches(condition: RuleCondition, champion: Champion, enemies: List<Champion>): Boolean {
        if (enemies.isEmpty() && hasEnemyCondition(condition)) return false
        val total = enemies.size.toDouble()
        condition.enemyMagicShareGte?.let { threshold ->
            val share = enemies.sumOf { damagePoints(it, "AP") } / total
            if (share < threshold) return false
        }
        condition.enemyPhysicalShareGte?.let { threshold ->
            val share = enemies.sumOf { damagePoints(it, "AD") } / total
            if (share < threshold) return false
        }
        condition.enemyHealingChampionsGte?.let { threshold ->
            if (enemies.count { (it.tags?.healing ?: 0) >= 1 } < threshold) return false
        }
        condition.enemyTanksGte?.let { threshold ->
            val tanks = enemies.count {
                (it.tags?.frontline ?: 0) >= 2 || (it.tags?.tankiness ?: 0) >= 2
            }
            if (tanks < threshold) return false
        }
        condition.enemyCritChampionsGte?.let { threshold ->
            if (enemies.count { "marksman" in it.classes } < threshold) return false
        }
        condition.enemyHeavyCcChampionsGte?.let { threshold ->
            if (enemies.count { (it.tags?.cc ?: 0) >= 2 } < threshold) return false
        }
        condition.myDamage?.let { damage ->
            if (champion.tags?.damage != damage) return false
        }
        return true
    }

    private fun damagePoints(champion: Champion, type: String): Double =
        when (champion.tags?.damage) {
            type -> 1.0
            "Mixed" -> 0.5
            else -> 0.0
        }

    private fun hasEnemyCondition(condition: RuleCondition): Boolean =
        condition.enemyMagicShareGte != null ||
            condition.enemyPhysicalShareGte != null ||
            condition.enemyHealingChampionsGte != null ||
            condition.enemyTanksGte != null ||
            condition.enemyCritChampionsGte != null ||
            condition.enemyHeavyCcChampionsGte != null

    private fun apply(action: RuleAction, build: Build): Applied {
        val items = build.items
        val existing = (items.core + items.situational + listOfNotNull(items.boots, items.enchant)).toSet()
        return when (action.slot) {
            "boots" -> {
                val target = action.add.firstOrNull() ?: return Applied(build, false)
                if (target == items.boots || target in existing) return Applied(build, false)
                if (action.replace.isNotEmpty() && items.boots !in action.replace) {
                    return Applied(build, false)
                }
                Applied(
                    build.copy(items = items.copy(boots = target)),
                    changed = true,
                    added = listOf(target),
                    removed = listOfNotNull(items.boots),
                )
            }

            "situational" -> {
                val additions = action.add.filter { it !in existing }
                val removals = action.replace.filter { it in items.situational }
                if (additions.isEmpty() && removals.isEmpty()) return Applied(build, false)
                val updated = items.situational.filter { it !in removals } + additions
                Applied(
                    build.copy(items = items.copy(situational = updated)),
                    changed = true,
                    added = additions,
                    removed = removals,
                )
            }

            else -> Applied(build, false)
        }
    }

    private data class Applied(
        val build: Build,
        val changed: Boolean,
        val added: List<String> = emptyList(),
        val removed: List<String> = emptyList(),
    )
}
