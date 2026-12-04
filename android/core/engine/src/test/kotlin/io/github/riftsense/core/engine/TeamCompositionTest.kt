package io.github.riftsense.core.engine

import io.github.riftsense.core.model.Champion
import io.github.riftsense.core.model.ChampionTags
import io.github.riftsense.core.model.EngineConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamCompositionTest {
    private val config = EngineConfig()

    @Test
    fun profileSumsTagsAndCountsMixedDamageAsHalf() {
        val team = listOf(
            champion("ap", damage = "AP", frontline = 1, engage = 1, cc = 2, peel = 1, waveclear = 3),
            champion("mixed", damage = "Mixed", frontline = 2, engage = 2, cc = 3, peel = 0, waveclear = 2),
            champion("ad", damage = "AD", frontline = 0, engage = 0, cc = 1, peel = 0, waveclear = 1),
        )
        val profile = TeamComposition.profile(team, config)
        assertEquals(3, profile.championCount)
        assertEquals(1.5 / 3.0, profile.apShare, 0.0001)
        assertEquals(3.0, profile.frontline, 0.0001)
        assertEquals(3.0, profile.engage, 0.0001)
        assertEquals(6.0, profile.cc, 0.0001)
        assertEquals(1.0, profile.peel, 0.0001)
        assertEquals(6.0, profile.waveclear, 0.0001)
    }

    @Test
    fun emptyTeamHasZeroChampionCount() {
        assertEquals(0, TeamComposition.profile(emptyList(), config).championCount)
    }

    @Test
    fun warningsFlagFullAdAndMissingTools() {
        val team = listOf(
            champion("one", damage = "AD", frontline = 0, engage = 0, cc = 1),
            champion("two", damage = "AD", frontline = 0, engage = 0, cc = 1),
            champion("three", damage = "AD", frontline = 1, engage = 0, cc = 0),
        )
        val report = TeamComposition.report(team, config)
        assertEquals(
            listOf(CompWarning.FullAd, CompWarning.NoFrontline, CompWarning.NoEngage, CompWarning.LowCc),
            report.warnings,
        )
    }

    @Test
    fun warningsFlagFullAp() {
        val team = listOf(
            champion("one", damage = "AP", frontline = 2, engage = 1, cc = 3),
            champion("two", damage = "AP", frontline = 2, engage = 1, cc = 3),
        )
        assertEquals(listOf(CompWarning.FullAp), TeamComposition.report(team, config).warnings)
    }

    @Test
    fun fitRewardsFrontlineForADTeam() {
        val team = listOf(champion("ad", damage = "AD", cc = 4, engage = 2, frontline = 0))
        val tank = champion("tank", damage = "AD", frontline = 3, cc = 2, engage = 2)
        assertTrue(TeamComposition.fitScore(tank, team, config) >= config.composition.frontlineFix)
    }

    @Test
    fun fitRewardsMagicDamageIntoOneSidedADTeam() {
        val team = listOf(champion("ad", damage = "AD", frontline = 2, engage = 2, cc = 4))
        val mage = champion("mage", damage = "AP", frontline = 0, engage = 1, cc = 2)
        assertTrue(TeamComposition.fitScore(mage, team, config) >= config.composition.damageFix)
    }

    @Test
    fun fitRewardsEngageAndCcIntoPassiveTeam() {
        val team = listOf(champion("passive", damage = "AP", frontline = 2, engage = 0, cc = 0))
        val engager = champion("engager", damage = "AD", frontline = 2, engage = 3, cc = 3)
        assertTrue(TeamComposition.fitScore(engager, team, config) >= config.composition.engageFix + config.composition.ccFix)
    }

    @Test
    fun fitPenalizesReinforcingOneSidedDamage() {
        val team = listOf(champion("ad", damage = "AD", frontline = 2, engage = 2, cc = 4))
        val anotherAd = champion("ad2", damage = "AD", frontline = 2, engage = 2, cc = 3)
        assertTrue(TeamComposition.fitScore(anotherAd, team, config) < 0)
    }

    @Test
    fun fitIsClampedToOne() {
        val empty = emptyList<Champion>()
        val perfect = champion("perfect", damage = "AP", frontline = 3, engage = 3, cc = 3)
        val fit = TeamComposition.fitScore(perfect, empty, config)
        assertTrue(fit <= 1.0)
        assertEquals(0.7, fit, 0.0001)
    }

    @Test
    fun balancedTeamHasHigherTeamFitThanEmptyTeam() {
        val balanced = listOf(
            champion("front", damage = "AD", frontline = 3, engage = 3, cc = 3),
            champion("mage", damage = "AP", frontline = 1, engage = 2, cc = 2),
            champion("enchanter", damage = "AP", frontline = 0, engage = 1, cc = 2, peel = 3),
        )
        assertTrue(TeamComposition.teamFit(balanced, config) > TeamComposition.teamFit(emptyList(), config))
    }

    private fun champion(
        id: String,
        damage: String = "AD",
        frontline: Int = 0,
        engage: Int = 0,
        cc: Int = 0,
        peel: Int = 0,
        waveclear: Int = 0,
    ) = Champion(
        id = id,
        name = id,
        arabicName = id,
        roles = listOf("mid"),
        classes = listOf("mage"),
        tags = ChampionTags(
            damage = damage,
            frontline = frontline,
            engage = engage,
            cc = cc,
            peel = peel,
            waveclear = waveclear,
            range = "melee",
            scaling = "mid",
            healing = 0,
            tankiness = 0,
            mobility = 0,
        ),
    )
}
