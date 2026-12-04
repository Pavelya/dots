package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dots.ai.Ai
import dots.campaign.Campaign
import dots.campaign.Level
import dots.campaign.Strength
import dots.daily.Daily
import dots.daily.Day
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Pos
import dots.log.GameLogEntry
import io.github.pavelya.dots.data.FreeSetup
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.dailyGame
import io.github.pavelya.dots.game.freeGame
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The step that teaches the tap on the mission note (A-38; game-screens.md, "The step that teaches
 * the tap"): from 1-4, on a level's first turn, until the level note is first opened, unless the
 * guided steps are skipped. Placing a dot ends it for that game; Skip is the tutorial's. Players who
 * skipped get the opening's line instead. Its look is LevelNoteScreenshotTest's.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class LevelNoteStepTest {
    @get:Rule
    val compose = createComposeRule()

    private val firstFreePoint = object : Ai {
        override fun choose(state: GameState): Action = Action.Place(state.legalMoves().first())
    }

    private val door = Campaign.level(1, 4)

    private fun game(start: GameLogEntry, next: GameLogEntry = start, computer: Ai? = firstFreePoint) = GameViewModel(
        start = start,
        nextGame = { next },
        computerFor = { computer },
        computerDispatcher = Dispatchers.Unconfined,
        replyDelayMillis = 0,
    )

    private fun level(level: Level, next: Level = level) =
        game(levelGame(level, threatHighlight = false, now = 0), levelGame(next, threatHighlight = false, now = 0))

    // What the app saves, passed in as DotsApp does.
    private var opened by mutableStateOf(false)
    private var skipped by mutableStateOf(false)

    private fun show(vm: GameViewModel) = compose.setContent {
        DotsTheme {
            GameScreen(
                vm,
                onToMap = {},
                onRules = {},
                guidesSkipped = skipped,
                onSkipGuides = { skipped = true },
                levelNoteOpened = opened,
                onLevelNoteOpened = { opened = true },
            )
        }
    }

    private val step = hasText("Tap the mission note to see the rules again.")
    private val label = hasText("ONE MORE STEP · THE RULES")
    private val line = hasText("Tap the mission note to see this again.")
    private val missionNote = hasContentDescription("Mission. ", substring = true) and hasClickAction()
    private val undo = hasContentDescription("Undo, ", substring = true)
    private val resume = hasText("Resume")

    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun gone(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isEmpty() }

    /** Lets the level opening, and any note's motion, play out. */
    private fun settle() {
        compose.mainClock.advanceTimeBy(3_000)
        compose.waitForIdle()
    }

    /** Plays [vm]'s next game, level [number] of World 1, and checks its opening for the opening's line. */
    private fun nextOpening(vm: GameViewModel, number: Int, showsLine: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { vm.playAgain() }
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithText("World 1 · Level $number").assertExists()
        if (showsLine) compose.onNode(line).assertExists() else compose.onNode(line).assertDoesNotExist()
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun `on 1-4's first turn the step points at the mission note, and the tap opens the level note and ends it for good`() {
        val vm = level(door, next = Campaign.level(1, 5))
        show(vm)
        waitFor(step)
        compose.onNode(label).assertExists()
        // The tool bar slides away under the step note.
        gone(undo)
        // TalkBack reads the sentence when it appears.
        val live = compose.onNode(step).fetchSemanticsNode().config[SemanticsProperties.LiveRegion]
        assertEquals(LiveRegionMode.Polite, live)

        compose.onNode(missionNote).performClick()
        waitFor(resume)
        assertTrue("opening the note is saved", opened)
        gone(step)
        compose.onNodeWithText("Door").assertExists()
        compose.onNode(resume).performClick()
        gone(resume)
        settle()
        compose.onNode(step).assertDoesNotExist()
        waitFor(undo) // the tool bar is back

        // 1-5: no step, and no line in its opening.
        nextOpening(vm, 5, showsLine = false)
        settle()
        compose.onNode(step).assertDoesNotExist()
    }

    @Test
    fun `placing a dot ends the step for that game, and the next level's first turn shows it again`() {
        val vm = level(door, next = Campaign.level(1, 5))
        show(vm)
        waitFor(step)
        compose.runOnUiThread { repeat(2) { vm.onTap(Pos(0, 0)) } }
        gone(step)
        compose.waitUntil(timeoutMillis = 5_000) { !vm.ui.value.thinking }
        settle()
        compose.onNode(step).assertDoesNotExist()
        waitFor(undo)
        assertFalse(opened)

        nextOpening(vm, 5, showsLine = false)
        waitFor(step)
    }

    @Test
    fun `Skip hides the step for good, and later openings end with the opening's line until the note is opened`() {
        val vm = level(door)
        show(vm)
        waitFor(step)
        compose.onNodeWithText("Skip").performClick()
        assertTrue("Skip is the tutorial's", skipped)
        gone(step)
        waitFor(undo)

        nextOpening(vm, 4, showsLine = true)
        settle()
        compose.onNode(step).assertDoesNotExist()

        waitFor(missionNote)
        compose.onNode(missionNote).performClick()
        waitFor(resume)
        compose.onNode(resume).performClick()
        gone(resume)
        nextOpening(vm, 4, showsLine = false)
    }

    @Test
    fun `without Skip no opening shows the line`() {
        compose.mainClock.autoAdvance = false
        show(level(door))
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithText("World 1 · Level 4").assertExists()
        compose.onNode(line).assertDoesNotExist()
        compose.mainClock.autoAdvance = true
        waitFor(step)
    }

    @Test
    fun `the tutorial's levels have their own steps, not this one`() {
        show(level(Campaign.level(1, 1)))
        waitFor(hasText("STEP 1 OF 3", substring = true))
        settle()
        compose.onNode(step).assertDoesNotExist()
        compose.onNode(label).assertDoesNotExist()
    }

    @Test
    fun `no step in the daily puzzle`() {
        show(game(dailyGame(Daily.puzzle(Day(2027, 1, 5))!!, threatHighlight = false, now = 0)))
        waitFor(missionNote)
        settle()
        compose.onNode(step).assertDoesNotExist()
    }

    @Test
    fun `no step in free play`() {
        show(game(freeGame(FreeSetup(), threatHighlight = false, strength = Strength.EASY, now = 0, seed = 1)))
        settle()
        compose.onNode(step).assertDoesNotExist()
    }

    @Test
    fun `no step between two players`() {
        show(game(freeGame(FreeSetup(), threatHighlight = false, strength = null, now = 0, seed = 1), computer = null))
        settle()
        compose.onNodeWithText("Two players").assertExists()
        compose.onNode(step).assertDoesNotExist()
    }
}
