package io.github.pavelya.dots.game

import dots.ai.Ai
import dots.campaign.Campaign
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The game waits while the level note is open (game-screens.md, "The level note"): the board takes
 * no touches, the computer does not move and the boss's counter does not count, and a computer move
 * that came due lands 500 ms after the note closes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LevelNoteHoldTest {
    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    init {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** Boss 2-20, the Mole: its counter counts its turns to the next turn of two. */
    private val mole = Campaign.level(2, 20)
    private val boss = mole.computer

    /** Plays the first free point. */
    private class FirstFree : Ai {
        override fun choose(state: GameState): Action = Action.Place(state.legalMoves().first())
    }

    /** The Mole's game, the computer answering after the default 500 ms. */
    private fun moleGame() = GameViewModel(
        start = levelGame(mole, threatHighlight = false, now = 0),
        nextGame = { levelGame(mole, threatHighlight = false, now = 0) },
        computerFor = { FirstFree() },
        computerDispatcher = dispatcher,
        clock = { 0L },
    )

    private fun GameViewModel.placeLast() {
        val pos: Pos = ui.value.state.legalMoves().last()
        onTap(pos)
        onTap(pos)
    }

    private val GameViewModel.bossDots: Int get() = ui.value.state.dotsPlaced(boss)

    @Test
    fun `while the note is open the computer does not move, and a move that came due lands 500 ms after it closes`() = runTest(dispatcher) {
        val vm = moleGame()
        vm.placeLast()
        runCurrent()
        val counter = bossCountdown(vm.ui.value.state, boss)
        vm.hold(true)
        advanceTimeBy(10_000)
        runCurrent()
        assertEquals("the computer waits", 0, vm.bossDots)
        assertEquals("the boss's counter does not count", counter, bossCountdown(vm.ui.value.state, boss))

        vm.hold(false)
        advanceTimeBy(499)
        runCurrent()
        assertEquals("not yet", 0, vm.bossDots)
        advanceTimeBy(2)
        runCurrent()
        assertEquals("500 ms after the note closes", 1, vm.bossDots)
    }

    @Test
    fun `a move due just after the note closes still waits 500 ms from the close`() = runTest(dispatcher) {
        val vm = moleGame()
        vm.placeLast()
        runCurrent()
        advanceTimeBy(100)
        vm.hold(true)
        advanceTimeBy(100)
        vm.hold(false) // at 200 ms; the move was due at 500 ms
        advanceTimeBy(499)
        runCurrent()
        assertEquals("not at 500 ms", 0, vm.bossDots)
        advanceTimeBy(2)
        runCurrent()
        assertEquals("at 700 ms", 1, vm.bossDots)
    }

    @Test
    fun `while the note is open the board takes no touches`() = runTest(dispatcher) {
        val vm = moleGame()
        vm.placeLast()
        advanceUntilIdle()
        val placed = vm.ui.value.state.dotsPlaced(Player.RED)
        vm.hold(true)
        vm.placeLast()
        vm.release(vm.ui.value.state.legalMoves().first())
        assertEquals("no dot while it is open", placed, vm.ui.value.state.dotsPlaced(Player.RED))

        vm.hold(false)
        vm.placeLast()
        assertEquals("a dot once it is closed", placed + 1, vm.ui.value.state.dotsPlaced(Player.RED))
    }

    @Test
    fun `opening and closing the note at once changes nothing`() = runTest(dispatcher) {
        val vm = moleGame()
        vm.placeLast()
        runCurrent()
        vm.hold(false) // not open: nothing to close
        advanceTimeBy(501)
        runCurrent()
        assertEquals("the computer answers as usual", 1, vm.bossDots)
    }
}
