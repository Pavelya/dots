package io.github.pavelya.dots.ui.screen

import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import dots.campaign.Campaign
import dots.campaign.CampaignMap
import dots.campaign.Level
import dots.campaign.LevelResult
import dots.campaign.Mission
import dots.campaign.Solver
import dots.campaign.Stars
import dots.engine.Action
import io.github.pavelya.dots.data.CampaignJournal
import io.github.pavelya.dots.data.LevelEnd
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.computerFor
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.board.BoardGeometry
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Stars for the moves or dots used (G-40, D-44): the shortest answer to a level, played in the app
 * against the level's own computer, earns three stars, and Result says how many were used.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class SpareStarsTest {
    @get:Rule
    val compose = createComposeRule()

    /** Hands each finished level to the test, as the progress store would get it. */
    private class Journal : CampaignJournal {
        val results = mutableListOf<LevelResult>()

        override suspend fun finished(level: Level, result: LevelResult): LevelEnd {
            results += result
            return LevelEnd(result, CampaignMap.Opened.NOTHING, failed = 0, next = null)
        }
    }

    /**
     * Plays the campaign's level [world]-[number] in the game screen against the computer the app
     * gives it. Each of the player's moves is the solver's: the quickest that passes the mission
     * against any defence, so the game follows a shortest answer whatever the computer replies; a
     * reply weaker than the solver's best can let it pass sooner. Then Result must show three stars
     * and the [unit]s ("dots" or "moves") used, and the mission note the three stars earned.
     */
    private fun playShortest(world: Int, number: Int, unit: String) {
        val level = Campaign.level(world, number)
        val shortest = Solver().solve(level).shortest!!
        val journal = Journal()
        val vm = GameViewModel(
            start = levelGame(level, threatHighlight = false, now = 0),
            nextGame = { levelGame(level, threatHighlight = false, now = 0) },
            computerFor = ::computerFor,
            campaign = journal,
            computerDispatcher = Dispatchers.Unconfined,
            replyDelayMillis = 0,
            clock = { 0L },
        )
        compose.setContent { DotsTheme { GameScreen(vm, onToMap = {}, onRules = {}) } }

        val solver = Solver()
        var placed = 0
        while (true) {
            compose.waitUntil(timeoutMillis = 20_000) {
                val ui = vm.ui.value
                ui.isOver || (!ui.thinking && ui.state.toMove == vm.human)
            }
            val state = vm.ui.value.state
            if (vm.ui.value.isOver) break
            val left = shortest - state.movesMade(vm.human)
            assertTrue("${level.code}: not over after the shortest answer's $shortest moves", left >= 1)
            val move = solver.lookAhead(level, state, left, Action.Pass, positionLimit = 10_000_000)
            assertNotEquals("${level.code}: the solver found no pass within $left moves", Action.Pass, move)
            val pos = (move as Action.Place).pos
            repeat(2) {
                compose.onNodeWithTag(BOARD_TAG).performTouchInput {
                    click(BoardGeometry(level.map.width, level.map.height, width.toFloat(), height.toFloat()).center(pos.x, pos.y))
                }
            }
            placed++
            compose.waitUntil(timeoutMillis = 5_000) { vm.ui.value.state.movesMade(vm.human) == placed }
        }

        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText("You won!")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("${Stars.MAX} of 3 stars").assertExists()
        assertTrue("${level.code}: $placed moves, more than the shortest answer's $shortest", placed <= shortest)
        val budget = (level.mission as? Mission.Capture)?.moves ?: level.humanDots
        val used = "$placed ${if (placed == 1) unit.removeSuffix("s") else unit} used"
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText(used, substring = true)).fetchSemanticsNodes().isNotEmpty() }
        assertTrue("no player-facing text says \"to spare\"", compose.onAllNodes(hasText("to spare", substring = true)).fetchSemanticsNodes().isEmpty())
        val result = journal.results.single()
        assertEquals(level.code, Stars.MAX, result.stars)
        assertEquals(level.code, budget - placed, result.starScore)
        // The mission note (the board's description ends "Mission done." too).
        compose.onNode(hasContentDescription("Mission done. ", substring = true)).assertExists()
        compose.onNode(hasContentDescription("Three stars earned", substring = true)).assertExists()
    }

    @Test
    fun `2-5 Fence Line, rescue in at most 3 of 5 dots, earns three stars`() = playShortest(2, 5, "dots")

    @Test
    fun `1-7 Chase, capture 2 in at most 3 of 5 moves, earns three stars`() = playShortest(1, 7, "moves")

    @Test
    fun `2-4 Ladybug, the target in at most 2 of 4 dots, earns three stars`() = playShortest(2, 4, "dots")
}
