package io.github.riftsense.core.engine

import io.github.riftsense.core.model.BuildRule
import io.github.riftsense.core.model.BuildRules
import io.github.riftsense.core.model.LocalizedName
import io.github.riftsense.core.model.RuleAction
import io.github.riftsense.core.model.RuleCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveBuildEngineTest {
    private val snapshot = EngineFixtures.baseSnapshot()
    private val apChampion = snapshot.champions.champions.first { it.id == "ahri" }
    private val adChampion = snapshot.champions.champions.first { it.id == "yasuo" }

    @Test
    fun heavyMagicTeamReplacesBootsAndAddsMrItem() {
        val engine = AdaptiveBuildEngine(snapshot, rules = heavyMagicRules())
        val result = engine.adapt(baseBuild(), apChampion, listOf(apEnemy("e1"), apEnemy("e2")))
        assertEquals("mercurys-treads", result.build.items.boots)
        assertTrue("spirit-visage" in result.build.items.situational)
        assertEquals(2, result.adjustments.size)
        assertEquals("mr-boots", result.adjustments[0].ruleId)
    }

    @Test
    fun heavyPhysicalTeamReplacesBootsAndAddsArmorItem() {
        val engine = AdaptiveBuildEngine(snapshot, rules = heavyPhysicalRules())
        val result = engine.adapt(baseBuild(), adChampion, listOf(adEnemy("e1"), adEnemy("e2")))
        assertEquals("plated-steelcaps", result.build.items.boots)
        assertTrue("randuins-omen" in result.build.items.situational)
    }

    @Test
    fun healingTeamAddsTheMatchingAntiHealItem() {
        val rules = antiHealRules()
        val apResult = AdaptiveBuildEngine(snapshot, rules)
            .adapt(baseBuild(), apChampion, listOf(healingEnemy("e1"), healingEnemy("e2")))
        val adResult = AdaptiveBuildEngine(snapshot, rules)
            .adapt(baseBuild(), adChampion, listOf(healingEnemy("e1"), healingEnemy("e2")))
        assertTrue("morellonomicon" in apResult.build.items.situational)
        assertTrue("chempunk-chainsword" in adResult.build.items.situational)
    }

    @Test
    fun tankTeamAddsTheMatchingPenetrationItem() {
        val rules = tankRules()
        val apResult = AdaptiveBuildEngine(snapshot, rules)
            .adapt(baseBuild(), apChampion, listOf(tankEnemy("e1"), tankEnemy("e2")))
        val adResult = AdaptiveBuildEngine(snapshot, rules)
            .adapt(baseBuild(), adChampion, listOf(tankEnemy("e1"), tankEnemy("e2")))
        assertTrue("void-staff" in apResult.build.items.situational)
        assertTrue("lord-dominiks-regards" in adResult.build.items.situational)
    }

    @Test
    fun critTeamAddsAntiCritItem() {
        val result = AdaptiveBuildEngine(snapshot, rules = critRules())
            .adapt(baseBuild(), apChampion, listOf(critEnemy("e1"), critEnemy("e2")))
        assertTrue("randuins-omen" in result.build.items.situational)
    }

    @Test
    fun noMatchingRuleLeavesBuildUntouched() {
        val result = AdaptiveBuildEngine(snapshot, rules = heavyMagicRules())
            .adapt(baseBuild(), apChampion, listOf(adEnemy("e1")))
        assertEquals(baseBuild(), result.build)
        assertTrue(result.adjustments.isEmpty())
    }

    @Test
    fun emptyEnemyTeamDoesNothing() {
        val result = AdaptiveBuildEngine(snapshot, rules = heavyMagicRules())
            .adapt(baseBuild(), apChampion, emptyList())
        assertEquals(baseBuild(), result.build)
        assertTrue(result.adjustments.isEmpty())
    }

    @Test
    fun existingItemIsNotDuplicated() {
        val base = baseBuild(situational = listOf("morellonomicon"))
        val result = AdaptiveBuildEngine(snapshot, rules = antiHealRules())
            .adapt(base, apChampion, listOf(healingEnemy("e1"), healingEnemy("e2")))
        assertEquals(1, result.build.items.situational.count { it == "morellonomicon" })
        assertTrue(result.adjustments.isEmpty())
    }

    @Test
    fun allConditionsMustMatch() {
        val rule = BuildRule(
            id = "ap-only",
            condition = RuleCondition(enemyMagicShareGte = 0.6, myDamage = "AD"),
            action = RuleAction(slot = "situational", add = listOf("morellonomicon")),
            reason = LocalizedName("AP only", "AP فقط"),
        )
        val result = AdaptiveBuildEngine(snapshot, BuildRules(rules = listOf(rule)))
            .adapt(baseBuild(), apChampion, listOf(apEnemy("e1"), apEnemy("e2")))
        assertTrue(result.adjustments.isEmpty())
    }

    @Test
    fun higherPriorityRuleRunsFirst() {
        val rules = BuildRules(
            rules = listOf(
                BuildRule(
                    id = "low",
                    priority = 1,
                    condition = RuleCondition(enemyMagicShareGte = 0.6),
                    action = RuleAction(slot = "situational", add = listOf("spirit-visage")),
                    reason = LocalizedName("low", "منخفض"),
                ),
                BuildRule(
                    id = "high",
                    priority = 10,
                    condition = RuleCondition(enemyMagicShareGte = 0.6),
                    action = RuleAction(slot = "situational", add = listOf("randuins-omen")),
                    reason = LocalizedName("high", "مرتفع"),
                ),
            ),
        )
        val result = AdaptiveBuildEngine(snapshot, rules)
            .adapt(baseBuild(), apChampion, listOf(apEnemy("e1")))
        assertEquals(listOf("high", "low"), result.adjustments.map { it.ruleId })
    }

    @Test
    fun adjustmentCarriesLocalizedReason() {
        val result = AdaptiveBuildEngine(snapshot, rules = heavyMagicRules())
            .adapt(baseBuild(), apChampion, listOf(apEnemy("e1")))
        assertTrue(result.adjustments.first().reason.en.isNotBlank())
        assertTrue(result.adjustments.first().reason.ar.isNotBlank())
    }

    @Test
    fun removedBootsAreReported() {
        val result = AdaptiveBuildEngine(snapshot, rules = heavyMagicRules())
            .adapt(baseBuild(), apChampion, listOf(apEnemy("e1")))
        assertTrue("sorcerers-shoes" in result.adjustments.first().removed)
        assertFalse("sorcerers-shoes" in result.build.items.situational)
    }

    private fun baseBuild(
        situational: List<String> = emptyList(),
    ) = EngineFixtures.build("ahri", "mid", "ludens-echo").copy(
        items = EngineFixtures.build("ahri", "mid", "ludens-echo").items.copy(
            boots = "sorcerers-shoes",
            situational = situational,
        ),
    )

    private fun heavyMagicRules() = BuildRules(
        rules = listOf(
            BuildRule(
                id = "mr-boots",
                priority = 20,
                condition = RuleCondition(enemyMagicShareGte = 0.6),
                action = RuleAction(
                    slot = "boots",
                    add = listOf("mercurys-treads"),
                    replace = listOf("sorcerers-shoes"),
                ),
                reason = LocalizedName("Enemy magic damage is heavy", "ضرر العدو السحري مرتفع"),
            ),
            BuildRule(
                id = "mr-item",
                priority = 10,
                condition = RuleCondition(enemyMagicShareGte = 0.6),
                action = RuleAction(slot = "situational", add = listOf("spirit-visage")),
                reason = LocalizedName("Add magic resist", "أضف مقاومة سحرية"),
            ),
        ),
    )

    private fun heavyPhysicalRules() = BuildRules(
        rules = listOf(
            BuildRule(
                id = "armor-boots",
                condition = RuleCondition(enemyPhysicalShareGte = 0.6),
                action = RuleAction(
                    slot = "boots",
                    add = listOf("plated-steelcaps"),
                    replace = listOf("sorcerers-shoes"),
                ),
                reason = LocalizedName("Enemy physical damage is heavy", "ضرر العدو البدني مرتفع"),
            ),
            BuildRule(
                id = "armor-item",
                condition = RuleCondition(enemyPhysicalShareGte = 0.6),
                action = RuleAction(slot = "situational", add = listOf("randuins-omen")),
                reason = LocalizedName("Add armor", "أضف دروعًا"),
            ),
        ),
    )

    private fun antiHealRules() = BuildRules(
        rules = listOf(
            BuildRule(
                id = "antiheal-ap",
                condition = RuleCondition(enemyHealingChampionsGte = 2, myDamage = "AP"),
                action = RuleAction(slot = "situational", add = listOf("morellonomicon")),
                reason = LocalizedName("Reduce healing", "قلل الشفاء"),
            ),
            BuildRule(
                id = "antiheal-ad",
                condition = RuleCondition(enemyHealingChampionsGte = 2, myDamage = "AD"),
                action = RuleAction(slot = "situational", add = listOf("chempunk-chainsword")),
                reason = LocalizedName("Reduce healing", "قلل الشفاء"),
            ),
        ),
    )

    private fun tankRules() = BuildRules(
        rules = listOf(
            BuildRule(
                id = "tank-ap",
                condition = RuleCondition(enemyTanksGte = 2, myDamage = "AP"),
                action = RuleAction(slot = "situational", add = listOf("void-staff")),
                reason = LocalizedName("Penetrate tanks", "اخترق الدروع"),
            ),
            BuildRule(
                id = "tank-ad",
                condition = RuleCondition(enemyTanksGte = 2, myDamage = "AD"),
                action = RuleAction(slot = "situational", add = listOf("lord-dominiks-regards")),
                reason = LocalizedName("Penetrate tanks", "اخترق الدروع"),
            ),
        ),
    )

    private fun critRules() = BuildRules(
        rules = listOf(
            BuildRule(
                id = "anti-crit",
                condition = RuleCondition(enemyCritChampionsGte = 2),
                action = RuleAction(slot = "situational", add = listOf("randuins-omen")),
                reason = LocalizedName("Reduce critical damage", "قلل الضرر الحرج"),
            ),
        ),
    )

    private fun apEnemy(id: String) = EngineFixtures.champion(id, damage = "AP")

    private fun adEnemy(id: String) = EngineFixtures.champion(id, damage = "AD")

    private fun healingEnemy(id: String) = EngineFixtures.champion(id, damage = "AP", healing = 2)

    private fun tankEnemy(id: String) = EngineFixtures.champion(id, damage = "AD", frontline = 3, tankiness = 3)

    private fun critEnemy(id: String) = EngineFixtures.champion(id, classes = listOf("marksman"), damage = "AD")
}
