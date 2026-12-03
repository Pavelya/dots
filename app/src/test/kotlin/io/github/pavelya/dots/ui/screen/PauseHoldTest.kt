package io.github.pavelya.dots.ui.screen

import android.os.Looper
import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dots.ai.Ai
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.game.CountGames
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * The game waits under Pause (A-37; game-screens.md, "The level note", "The game waits"): with Pause
 * open the computer places no dot, also its last dots after "Out of dots!", and a move that came due
 * lands 500 ms after Resume. Rules, opened from Pause, keeps the game waiting until Pause closes.
 * Played on 2-18, Few Seeds, as the canvas frame `count-2-18-out`: the computer answers after 500 ms,
 * and its last dots come 1000 ms apart. The game's moves wait on the main thread, whose clock is
 * Robolectric's, not the screen's: the test moves both on together and reads time on the first.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class PauseHoldTest {
    @get:Rule
    val compose = createComposeRule()

    private val played = CountGames.fewSeedsLast
    private val red = played.of(Player.RED)

    /** Plays [script] in order, then the last free point of the board, far from the play. */
    private class Scripted(script: List<Pos>) : Ai {
        private val left = ArrayDeque(script)

        override fun choose(state: GameState): Action =
            Action.Place(left.removeFirstOrNull()?.takeIf { state.isLegal(it) } ?: state.legalMoves().maxBy { it.y * 100 + it.x })
    }

    /** 2-18 against the computer of the frame, with the app's timings. */
    private fun fewSeeds() = GameViewModel(
        start = levelGame(played.level, threatHighlight = false, now = 0),
        nextGame = { levelGame(played.level, threatHighlight = false, now = 0) },
        computerFor = { Scripted(played.of(Player.BLUE)) },
        computerDispatcher = Dispatchers.Unconfined,
        clock = { 0L },
    )

    /** The mission note, a button once the level's opening has gone. */
    private val missionNote = hasContentDescription("Mission. ", substring = true) and hasClickAction()

    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun GameViewModel.computerDots(): Int = ui.value.state.dotsPlaced(Player.BLUE)

    /** Places the player's [pos] as two taps do, and checks it landed. */
    private fun GameViewModel.place(pos: Pos) {
        val before = ui.value.state.dotsPlaced(Player.RED)
        compose.runOnUiThread { repeat(2) { onTap(pos) } }
        assertEquals("the player's dot at $pos", before + 1, ui.value.state.dotsPlaced(Player.RED))
    }

    /** The main thread's clock, Robolectric's: the game's moves wait by it, not by the screen's clock. */
    private fun now(): Long = SystemClock.uptimeMillis()

    /** A frame on the screen's clock and on the main thread's; drawing a frame can move the second on as well. */
    private fun frame() {
        compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(FRAME))
    }

    /** Moves the main thread's clock on by at least [millis], a frame at a time, once what a tap changed has reached the screen. */
    private fun advance(millis: Long) {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        val end = now() + millis
        while (now() < end) frame()
    }

    /** Moves both clocks on until [done], for at most 10 s. */
    private fun advanceUntil(what: String, done: () -> Boolean) {
        val end = now() + 10_000
        while (!done() && now() < end) frame()
        assertTrue(what, done())
    }

    private fun pause() {
        compose.onNodeWithContentDescription("Pause").performClick()
        advance(100)
        compose.onNodeWithText("Paused").assertExists()
    }

    /** Resume: the computer's move that came due under Pause lands 500 ms later, not sooner. */
    private fun resumeAndLand(vm: GameViewModel) {
        val before = vm.computerDots()
        compose.onNodeWithText("Resume").performClick()
        val resumed = now()
        advanceUntil("the move lands after Resume") { vm.computerDots() > before }
        val after = now() - resumed
        // 500 ms, and a few frames: for Resume to reach the game, and for the step the dot lands in.
        assertTrue("500 ms after Resume, not $after ms", after in 500..580)
        assertEquals("one dot", before + 1, vm.computerDots())
    }

    @Test
    fun `with Pause open the computer places no dot, also after Out of dots, and a move that came due lands 500 ms after Resume`() {
        val vm = fewSeeds()
        compose.setContent { DotsTheme { GameScreen(vm, onToMap = {}, onRules = {}) } }
        waitFor(missionNote)
        compose.mainClock.autoAdvance = false

        // The computer's answer to the player's first dot is due 500 ms after it; Pause opens first.
        vm.place(red[0])
        pause()
        advance(10_000)
        assertEquals("no answer under Pause", 0, vm.computerDots())
        resumeAndLand(vm)

        // Up to the player's last dot, the computer answering each.
        for (i in 1 until red.lastIndex) {
            vm.place(red[i])
            advanceUntil("the computer's answer to dot ${i + 1}") { vm.computerDots() == i + 1 && !vm.ui.value.thinking }
        }
        vm.place(red.last())
        assertEquals("Out of dots!: the computer still places 3", 3, vm.ui.value.outOfDots)

        // Its first last dot lands 1200 ms after the player's; Pause opens before the next, due 1000 ms later.
        advance(1_300)
        assertEquals("the first of its last dots", 18, vm.computerDots())
        pause()
        advance(10_000)
        assertEquals("no more of its last dots under Pause", 18, vm.computerDots())
        resumeAndLand(vm)
    }

    @Test
    fun `back from Rules to Pause the game still waits, and goes on when Pause closes`() {
        val vm = fewSeeds()
        var rules by mutableStateOf(false)
        compose.setContent {
            DotsTheme {
                // As the app's navigation does: the game screen leaves for Rules and comes back with its saved state.
                val saved = rememberSaveableStateHolder()
                if (rules) {
                    Text("Rules page", Modifier.clickable { rules = false })
                } else {
                    saved.SaveableStateProvider("game") { GameScreen(vm, onToMap = {}, onRules = { rules = true }) }
                }
            }
        }
        waitFor(missionNote)
        compose.mainClock.autoAdvance = false

        vm.place(red[0])
        pause()
        advance(1_000) // Pause has slid up: a tap on it reaches its icons
        assertEquals("no answer under Pause", 0, vm.computerDots())
        compose.onNodeWithContentDescription("How to play").performClick()
        advance(100)
        compose.onNodeWithText("Rules page").assertExists()
        advance(10_000)
        assertEquals("no answer while Rules is open", 0, vm.computerDots())

        compose.onNodeWithText("Rules page").performClick()
        advance(100)
        compose.onNodeWithText("Paused").assertExists()
        advance(10_000)
        assertEquals("no answer back in Pause", 0, vm.computerDots())
        assertTrue("the answer still to come", vm.ui.value.thinking)

        resumeAndLand(vm)
    }
}

private const val FRAME = 16L
