package io.github.riftsense.feature.draft

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DraftBoardTest {
    @Test
    fun defaultBoardHasFiveSlotsPerTeamAndTenBans() {
        val board = DraftBoard()
        assertEquals(5, board.allies.size)
        assertEquals(5, board.enemies.size)
        assertEquals(10, board.bans.size)
        assertEquals("mid", board.myRole)
    }

    @Test
    fun myChampionIsExtractedFromTheAllySlotForMyRole() {
        val board = DraftBoard().select(DraftTarget.Ally(2), "ahri")
        assertEquals("ahri", board.myChampion())
        val state = board.toEngineState()
        assertEquals("ahri", state.myChampion)
        assertFalse(state.allies.any { it.championId == "ahri" })
    }

    @Test
    fun allyPicksExcludeMyChampionAndCarryTheirRoles() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(0), "garen")
            .select(DraftTarget.Ally(2), "ahri")
        val state = board.toEngineState()
        assertEquals(listOf("garen"), state.allies.map { it.championId })
        assertEquals("baron", state.allies.first().role)
        assertEquals("ahri", state.myChampion)
    }

    @Test
    fun enemyPicksCarryTheirSlotRoles() {
        val board = DraftBoard()
            .select(DraftTarget.Enemy(1), "lee-sin")
            .select(DraftTarget.Enemy(3), "jinx")
        val state = board.toEngineState()
        assertEquals(listOf("lee-sin", "jinx"), state.enemies.map { it.championId })
        assertEquals(listOf("jungle", "dragon"), state.enemies.map { it.role })
    }

    @Test
    fun selectingAChampionMovesItOutOfEveryOtherSlotAndBan() {
        val board = DraftBoard()
            .select(DraftTarget.Enemy(0), "ahri")
            .select(DraftTarget.Ban(0), "ahri")
            .select(DraftTarget.Ally(2), "ahri")
        assertEquals("ahri", board.allies[2].championId)
        assertNull(board.enemies[0].championId)
        assertNull(board.bans[0])
    }

    @Test
    fun clearingASlotLeavesTheRestUntouched() {
        val board = DraftBoard()
            .select(DraftTarget.Enemy(0), "garen")
            .select(DraftTarget.Enemy(1), "lee-sin")
            .clear(DraftTarget.Enemy(0))
        assertNull(board.enemies[0].championId)
        assertEquals("lee-sin", board.enemies[1].championId)
    }

    @Test
    fun changingRoleChangesWhichAllySlotIsMine() {
        val board = DraftBoard()
            .select(DraftTarget.Ally(2), "ahri")
            .select(DraftTarget.Ally(3), "jinx")
            .withRole("dragon")
        assertEquals("jinx", board.myChampion())
        val state = board.toEngineState()
        assertEquals(listOf("ahri"), state.allies.map { it.championId })
        assertEquals("jinx", state.myChampion)
    }

    @Test
    fun bansAreCollectedAndDeduplicated() {
        val board = DraftBoard()
            .select(DraftTarget.Ban(0), "ahri")
            .select(DraftTarget.Ban(1), "garen")
        assertEquals(setOf("ahri", "garen"), board.toEngineState().bans)
    }

    @Test
    fun poolToggleAddsAndRemovesChampion() {
        val board = DraftBoard().togglePool("ahri")
        assertTrue("ahri" in board.championPool)
        assertTrue("ahri" !in board.togglePool("ahri").championPool)
    }

    @Test
    fun unknownRoleIsIgnored() {
        assertEquals("mid", DraftBoard().withRole("unknown").myRole)
    }
}
