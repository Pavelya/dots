package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso
import dots.ai.Ai
import dots.campaign.Campaign
import dots.daily.Daily
import dots.daily.Day
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Notation
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.dailyGame
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.board.BoardGeometry
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The level note (A-36; game-screens.md, "The level note"): a tap on the mission note opens the
 * level's rules over the board, in a level and in the daily puzzle; Resume, Back or a tap around it
 * close it, and that tap places no dot. For a player who skipped the guided steps, the opening's line
 * on it shows from 1-4 until the note is first opened; the others get LevelNoteStepTest's step. The
 * game waiting while it is open is LevelNoteHoldTest's.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class LevelNoteTest {
    @get:Rule
    val compose = createComposeRule()

    private val firstFreePoint = object : Ai {
        override fun choose(state: GameState): Action = Action.Place(state.legalMoves().first())
    }

    private val fenceLine = Campaign.level(2, 5)

    private fun fenceGame() = GameViewModel(
        start = levelGame(fenceLine, threatHighlight = false, now = 0),
        nextGame = { levelGame(fenceLine, threatHighlight = false, now = 0) },
        computerFor = { firstFreePoint },
        computerDispatcher = Dispatchers.Unconfined,
        replyDelayMillis = 0,
    )

    /** The mission note, a button once the mission shows in the corner. */
    private val missionNote = hasContentDescription("Mission. ", substring = true) and hasClickAction()

    private val resume = hasText("Resume")

    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun gone(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isEmpty() }

    private fun openNote() {
        waitFor(missionNote)
        compose.onNode(missionNote).performClick()
        waitFor(resume)
    }

    @Test
    fun `a tap on the mission note opens the level note, and Resume, Back and a tap around it close it`() {
        val vm = fenceGame()
        var opened = 0
        compose.setContent { DotsTheme { GameScreen(vm, onToMap = {}, onRules = {}, levelNoteOpened = false, onLevelNoteOpened = { opened++ }) } }
        compose.runOnUiThread { repeat(2) { vm.onTap(Notation.parse("b3")!!) } }
        waitFor(missionNote)
        val board = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().boundsInRoot

        openNote()
        assertEquals("the first opening is saved", 1, opened)
        compose.onNodeWithText("Fence Line").assertExists()
        compose.onNodeWithText("World 2 · Level 5").assertExists()
        compose.onNode(hasContentDescription("2 of 3 stars: Using 4 dots or fewer")).assertExists()
        compose.onNode(resume).performClick()
        gone(resume)
        waitFor(missionNote)

        // Back closes it first; the next Back opens Pause.
        openNote()
        Espresso.pressBack()
        gone(resume)
        compose.onNodeWithText("Paused").assertDoesNotExist()
        Espresso.pressBack()
        waitFor(hasText("Paused"))
        Espresso.pressBack()
        gone(hasText("Paused"))

        // A tap on the board around it, on its top row above the note, closes it and places no dot.
        openNote()
        val noteTop = compose.onNodeWithText("Fence Line").fetchSemanticsNode().boundsInRoot.top
        assertTrue("the point is above the note", pointAt(board, 4, 0).y < noteTop - 20f)
        val placed = vm.ui.value.state.moveCount
        tapAt(board, 4, 0)
        gone(resume)
        assertEquals("no dot placed", placed, vm.ui.value.state.moveCount)
        assertNull("nothing chosen", vm.ui.value.preview)
        tapAt(board, 4, 0)
        compose.waitUntil(timeoutMillis = 5_000) { vm.ui.value.preview != null }
    }

    /** Taps the board's point ([x], [y]) where the board lies on the screen, whatever covers it. */
    private fun tapAt(board: Rect, x: Int, y: Int) {
        val point = pointAt(board, x, y)
        compose.onRoot().performTouchInput { click(point) }
    }

    /** Where the board's point ([x], [y]) is on the screen. */
    private fun pointAt(board: Rect, x: Int, y: Int): Offset =
        board.topLeft + BoardGeometry(fenceLine.map.width, fenceLine.map.height, board.width, board.height).center(x, y)

    @Test
    fun `TalkBack reads the mission note as a button that shows the level's rules, and the note as a pane`() {
        compose.setContent { DotsTheme { GameScreen(fenceGame(), onToMap = {}, onRules = {}) } }
        waitFor(missionNote)
        val action = compose.onNode(missionNote).fetchSemanticsNode().config[SemanticsActions.OnClick]
        assertEquals("Show the level’s rules", action.label)

        openNote()
        compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Fence Line, the level’s rules")).assertExists()
        compose.onNode(missionNote).assertDoesNotExist() // the board behind is out of reach
    }

    @Test
    fun `the daily puzzle's note opens it too, with no stars`() {
        val puzzle = Daily.puzzle(Day(2027, 1, 5))!!
        val vm = GameViewModel(
            start = dailyGame(puzzle, threatHighlight = false, now = 0),
            nextGame = { dailyGame(puzzle, threatHighlight = false, now = 1) },
            computerFor = { firstFreePoint },
            computerDispatcher = Dispatchers.Unconfined,
            replyDelayMillis = 0,
        )
        compose.setContent { DotsTheme { GameScreen(vm, onToMap = {}, onRules = {}) } }
        openNote()
        compose.onNodeWithText("Today’s puzzle").assertExists()
        compose.onNodeWithText("No. ${puzzle.number}").assertExists()
        compose.onNode(hasContentDescription("of 3 stars", substring = true)).assertDoesNotExist()
    }

    @Test
    fun `after Skip the opening says where the rules go until the note is first opened, and never after`() {
        val vm = fenceGame()
        var opened by mutableStateOf(false)
        val line = hasText("Tap the mission note to see this again.")
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DotsTheme { GameScreen(vm, onToMap = {}, onRules = {}, guidesSkipped = true, levelNoteOpened = opened, onLevelNoteOpened = { opened = true }) }
        }
        compose.mainClock.advanceTimeBy(100)
        compose.onNode(line).assertExists()
        compose.mainClock.autoAdvance = true

        openNote()
        assertTrue(opened)
        compose.onNode(resume).performClick()
        gone(resume)

        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { vm.playAgain() }
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithText("World 2 · Level 5").assertExists() // the next opening
        compose.onNode(line).assertDoesNotExist()
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun `the line and the step show from 1-4, the first level after the tutorial, one or the other`() {
        val teaching = Campaign.levels.filter { teachesLevelNote(it, opened = false, skipped = true) }.map { it.code }
        assertEquals("1-4", teaching.first())
        assertEquals(Campaign.levels.size - 3, teaching.size)
        val stepping = Campaign.levels.filter { stepTeachesLevelNote(it, opened = false, skipped = false) }.map { it.code }
        assertEquals(teaching, stepping)
        for (skipped in listOf(false, true)) {
            assertFalse(Campaign.levels.any { teachesLevelNote(it, opened = true, skipped) || stepTeachesLevelNote(it, opened = true, skipped) })
        }
        assertFalse(Campaign.levels.any { teachesLevelNote(it, opened = false, skipped = false) })
        assertFalse(Campaign.levels.any { stepTeachesLevelNote(it, opened = false, skipped = true) })
    }
}
