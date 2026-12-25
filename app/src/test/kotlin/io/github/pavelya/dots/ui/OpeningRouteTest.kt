package io.github.pavelya.dots.ui

import dots.campaign.Campaign
import dots.campaign.Progress
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.game.levelGame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Where the app opens after loading (docs/design/flows.md, First launch and Returning player). */
class OpeningRouteTest {
    private val level1 = Campaign.levels[0]
    private val level2 = Campaign.levels[1]
    private val passed = Progress(mapOf(level1.code to 2))
    private val level1Game = levelGame(level1, threatHighlight = true, now = 0)
    private val level2Game = levelGame(level2, threatHighlight = true, now = 0)

    @Test
    fun `until Level 1 is passed, its board opens, new or saved`() {
        val level1Board = Routes.game(GameMode.CAMPAIGN)
        assertEquals(level1Board, openingRoute(Progress.NONE, saved = null))
        assertEquals(level1Board, openingRoute(Progress.NONE, saved = level1Game))
    }

    @Test
    fun `the title page comes only before a new Level 1, and only once`() {
        assertTrue(titleComesFirst(Progress.NONE, saved = null, shown = false))
        assertFalse("shown before", titleComesFirst(Progress.NONE, saved = null, shown = true))
        assertFalse("Level 1 is saved", titleComesFirst(Progress.NONE, saved = level1Game, shown = false))
        assertFalse("another level is saved", titleComesFirst(Progress.NONE, saved = level2Game, shown = false))
        assertFalse("past Level 1", titleComesFirst(passed, saved = null, shown = false))
    }

    @Test
    fun `another saved level is not replaced, and the map opens`() {
        assertEquals(Routes.MAP, openingRoute(Progress.NONE, saved = level2Game))
    }

    @Test
    fun `after Level 1 is passed, the map opens, whatever is saved`() {
        assertEquals(Routes.MAP, openingRoute(passed, saved = null))
        assertEquals(Routes.MAP, openingRoute(passed, saved = level1Game))
        assertEquals(Routes.MAP, openingRoute(passed, saved = level2Game))
    }
}
