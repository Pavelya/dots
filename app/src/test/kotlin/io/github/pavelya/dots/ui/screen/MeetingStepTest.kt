package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dots.ai.Ai
import dots.campaign.Campaign
import dots.campaign.Level
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.data.FirstMeeting
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.board.HandAt
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The steps that teach rocks on 4-1 and pearls on 4-2 (A-40; rocks-and-pearls.md, "First meeting"):
 * on the first turn of every attempt until the level is passed, also for a player who skipped the
 * tutorial's steps; a dot ends it for that attempt; its Skip hides it for good; while it is due, the
 * tap's step waits for a later level. Its look is MeetingStepScreenshotTest's.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class MeetingStepTest {
    @get:Rule
    val compose = createComposeRule()

    private val firstFreePoint = object : Ai {
        override fun choose(state: GameState): Action = Action.Place(state.legalMoves().first())
    }

    private val rocks = Campaign.level(4, 1)
    private val oyster = Campaign.level(4, 2)

    private fun level(level: Level, next: Level = level) = GameViewModel(
        start = levelGame(level, threatHighlight = false, now = 0),
        nextGame = { levelGame(next, threatHighlight = false, now = 0) },
        computerFor = { firstFreePoint },
        computerDispatcher = Dispatchers.Unconfined,
        replyDelayMillis = 0,
    )

    // What the app saves and knows, passed in as DotsApp does.
    private var guidesSkipped by mutableStateOf(false)
    private var noteOpened by mutableStateOf(true)
    private var passed by mutableStateOf(false)
    private var meetingsSkipped by mutableStateOf(emptySet<FirstMeeting>())

    private fun show(vm: GameViewModel) = compose.setContent {
        DotsTheme {
            GameScreen(
                vm,
                onToMap = {},
                onRules = {},
                guidesSkipped = guidesSkipped,
                onSkipGuides = { guidesSkipped = true },
                levelNoteOpened = noteOpened,
                onLevelNoteOpened = { noteOpened = true },
                levelPassed = passed,
                meetingsSkipped = meetingsSkipped,
                onSkipMeeting = { meetingsSkipped = meetingsSkipped + it },
            )
        }
    }

    private val rockStep = hasText("No dot can go on a rock, but a ring can pass over one.")
    private val rockLabel = hasText("NEW · ROCKS")
    private val pearlStep = hasText("This dot is on a pearl: capture it and it counts as 2 dots.")
    private val pearlLabel = hasText("NEW · PEARLS")
    private val tapStep = hasText("Tap the mission note to see the rules again.")
    private val undo = hasContentDescription("Undo, ", substring = true)

    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun gone(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isEmpty() }

    /** Lets the level opening, and any note's motion, play out. */
    private fun settle() {
        compose.mainClock.advanceTimeBy(3_000)
        compose.waitForIdle()
    }

    private fun handAt(): Pos? = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().config.getOrNull(HandAt)

    /** Places the player's first dot in the top left corner, empty on both levels, and waits for the computer. */
    private fun placeADot(vm: GameViewModel) {
        compose.runOnUiThread { repeat(2) { vm.onTap(Pos(0, 0)) } }
        compose.waitUntil(timeoutMillis = 5_000) { !vm.ui.value.thinking }
    }

    @Test
    fun `4-1's first turn teaches rocks, with the hand on the rock at d6 and the tool bar away`() {
        show(level(rocks))
        waitFor(rockStep)
        compose.onNode(rockLabel).assertExists()
        gone(undo)
        assertEquals(Pos(3, 5), handAt())
        // TalkBack reads the sentence when it appears.
        assertEquals(LiveRegionMode.Polite, compose.onNode(rockStep).fetchSemanticsNode().config[SemanticsProperties.LiveRegion])
    }

    @Test
    fun `4-2's first turn teaches pearls, with the hand on the computer's dot on the pearl`() {
        val vm = level(oyster)
        show(vm)
        waitFor(pearlStep)
        compose.onNode(pearlLabel).assertExists()
        val at = handAt()
        assertEquals(Pos(3, 7), at)
        val state = vm.ui.value.state
        assertTrue("the hand's point is a pearl", state.isBonus(at!!.x, at.y))
        assertEquals(Player.BLUE, state.ownerAt(at))
    }

    @Test
    fun `a dot ends the step for that attempt, and the next attempt shows it again`() {
        val vm = level(rocks)
        show(vm)
        waitFor(rockStep)
        placeADot(vm)
        gone(rockStep)
        settle()
        compose.onNode(rockStep).assertDoesNotExist()
        assertNull(handAt())
        waitFor(undo)

        compose.runOnUiThread { vm.playAgain() }
        waitFor(rockStep)
        assertEquals(Pos(3, 5), handAt())
    }

    @Test
    fun `Skip hides the step for good, and not the tutorial's steps`() {
        val vm = level(oyster)
        show(vm)
        waitFor(pearlStep)
        compose.onNodeWithText("Skip").performClick()
        assertEquals(setOf(FirstMeeting.PEARLS), meetingsSkipped)
        assertFalse("the tutorial's steps are not skipped", guidesSkipped)
        gone(pearlStep)
        waitFor(undo)

        compose.runOnUiThread { vm.playAgain() }
        settle()
        compose.onNode(pearlStep).assertDoesNotExist()
        assertNull(handAt())
    }

    @Test
    fun `a player who skipped the tutorial's steps still sees it`() {
        guidesSkipped = true
        show(level(rocks))
        waitFor(rockStep)
    }

    @Test
    fun `once the level is passed, its step no longer shows`() {
        passed = true
        show(level(oyster))
        waitFor(undo)
        settle()
        compose.onNode(pearlStep).assertDoesNotExist()
        assertNull(handAt())
    }

    @Test
    fun `when the tap's step is due too, this step takes the turn and the tap's step waits for a level without one`() {
        noteOpened = false
        val vm = level(rocks, next = Campaign.level(4, 3))
        show(vm)
        waitFor(rockStep)
        compose.onNode(tapStep).assertDoesNotExist()
        compose.onNodeWithText("Skip").performClick()
        assertEquals(setOf(FirstMeeting.ROCKS), meetingsSkipped)
        gone(rockStep)
        settle()
        // Skipped, it gives the turn to nobody: the tap's step waits.
        compose.onNode(tapStep).assertDoesNotExist()
        assertFalse(guidesSkipped)

        compose.runOnUiThread { vm.playAgain() }
        waitFor(tapStep)
        compose.onNode(rockStep).assertDoesNotExist()
        assertNull("the tap's hand is under the mission note, not on the board", handAt())
    }

    @Test
    fun `other levels have no such step`() {
        assertNull(firstMeeting(Campaign.level(4, 3)))
        assertNull(firstMeeting(Campaign.level(1, 1)))
        assertNotNull(meetingDue(rocks, passed = false, skipped = setOf(FirstMeeting.PEARLS)))
        assertNull(meetingDue(rocks, passed = false, skipped = setOf(FirstMeeting.ROCKS)))
        assertNull(meetingDue(oyster, passed = true, skipped = emptySet()))
    }
}
