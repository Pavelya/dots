package io.github.pavelya.dots.game

import dots.ai.Ai
import dots.campaign.Campaign
import dots.campaign.Level
import dots.campaign.Outcome
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The computer's last dots after the player's (A-33; game-screens.md, "The computer's dots left";
 * motion.md, "Out of dots"): when the out-of-dots note comes, how many dots it says, and the pace of
 * the computer's run. 2-18, Few Seeds, gives the player 18 dots against the computer's 20.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OutOfDotsTest {
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
    private val computer = Player.BLUE

    init {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** Plays [script] in order, then the last free point of the board, far from the play. */
    private class Scripted(script: List<Pos>) : Ai {
        private val left = ArrayDeque(script)

        override fun choose(state: GameState): Action =
            Action.Place(left.removeFirstOrNull()?.takeIf { state.isLegal(it) } ?: state.legalMoves().maxBy { it.y * 100 + it.x })
    }

    private fun game(level: Level, ai: Ai) = GameViewModel(
        start = levelGame(level, threatHighlight = false, now = 0),
        nextGame = { levelGame(level, threatHighlight = false, now = 0) },
        computerFor = { ai },
        computerDispatcher = dispatcher,
        replyDelayMillis = 0,
        clock = { 0L },
    )

    private fun GameViewModel.place(pos: Pos) {
        onTap(pos)
        onTap(pos)
    }

    /** 2-18 played as the canvas frame `count-2-18-out`, up to the player's last dot; the computer answers each dot but the last. */
    private fun TestScope.toTheLastDot(): GameViewModel {
        val played = CountGames.fewSeedsLast
        val red = played.of(Player.RED)
        val vm = game(played.level, Scripted(played.of(computer)))
        red.forEachIndexed { i, pos ->
            assertNull("before the player's dot ${i + 1}", vm.ui.value.outOfDots)
            vm.place(pos)
            if (i < red.lastIndex) {
                assertNull("after the player's dot ${i + 1}", vm.ui.value.outOfDots)
                advanceUntilIdle()
            }
        }
        return vm
    }

    @Test
    fun `on 2-18 the note comes after the player's 18th dot, and the computer's count reaches 0 before Result`() = runTest(dispatcher) {
        val vm = toTheLastDot()
        val out = vm.ui.value
        assertEquals("the player's dots", 0, out.state.dotsLeft(Player.RED))
        assertEquals(2 to 1, out.state.score(Player.RED) to out.state.score(computer))
        assertEquals("the note's number", 3, out.outOfDots)
        assertTrue("the game goes on", !out.isOver)

        // The computer's count as each of its last dots lands, and the note through to the end.
        val counts = ArrayList<Int?>()
        while (!vm.ui.value.isOver) {
            val before = vm.ui.value.state.dotsPlaced(computer)
            advanceTimeBy(100)
            runCurrent()
            if (vm.ui.value.state.dotsPlaced(computer) != before) counts += vm.ui.value.state.dotsLeft(computer)
            assertEquals("the note stays to the end", 3, vm.ui.value.outOfDots)
        }
        assertEquals(listOf(2, 1, 0), counts)
        advanceUntilIdle()
        val end = vm.ui.value
        assertTrue("Result opens", end.showsResult)
        assertEquals(0, end.state.dotsLeft(computer))
        assertTrue("2 to 1 up, the level is won", end.levelEnd!!.result.isPassed)
    }

    @Test
    fun `the computer's last dots land 1000 ms apart, the first once the player's last dot has played out`() = runTest(dispatcher) {
        val vm = toTheLastDot()
        runCurrent()
        // The player's dot plays out in 200 ms; the computer's first dot lands 1000 ms after that.
        advanceTimeBy(1_199)
        assertEquals(17, vm.ui.value.state.dotsPlaced(computer))
        advanceTimeBy(2)
        assertEquals(18, vm.ui.value.state.dotsPlaced(computer))
        advanceTimeBy(998)
        assertEquals(18, vm.ui.value.state.dotsPlaced(computer))
        advanceTimeBy(2)
        assertEquals(19, vm.ui.value.state.dotsPlaced(computer))
    }

    @Test
    fun `a touch brings the computer's next dot 300 ms later`() = runTest(dispatcher) {
        val vm = toTheLastDot()
        advanceTimeBy(1_201)
        assertEquals(18, vm.ui.value.state.dotsPlaced(computer))
        advanceTimeBy(100)
        vm.hurry()
        advanceTimeBy(299)
        assertEquals(18, vm.ui.value.state.dotsPlaced(computer))
        advanceTimeBy(2)
        assertEquals(19, vm.ui.value.state.dotsPlaced(computer))
    }

    @Test
    fun `when the game ends at the player's last dot, no note comes`() = runTest(dispatcher) {
        // Neither side captures: at the player's 18th dot the computer still has 3, but the player cannot win (G-39).
        val level = Campaign.level(2, 18)
        val vm = game(level, object : Ai {
            override fun choose(state: GameState): Action = Action.Place(state.legalMoves().last())
        })
        while (!vm.ui.value.isOver) {
            vm.place(vm.ui.value.state.legalMoves().first())
            assertNull(vm.ui.value.outOfDots)
            advanceUntilIdle()
            assertNull(vm.ui.value.outOfDots)
        }
        val end = vm.ui.value.state
        assertEquals(0, end.dotsLeft(Player.RED))
        assertEquals("the computer's dots it did not need to place", 3, end.dotsToPlace(computer))
        assertEquals(Outcome.FAILED, level.status(end).outcome)
    }

    @Test
    fun `with equal dots the computer's answer to the player's last dot comes with no note`() = runTest(dispatcher) {
        val played = CountGames.firstGameMid
        val vm = game(played.level, Scripted(played.of(computer)))
        // Play the canvas's game, then on to the end with the first free point.
        for (pos in played.of(Player.RED)) {
            vm.place(pos)
            advanceUntilIdle()
        }
        while (!vm.ui.value.isOver) {
            vm.place(vm.ui.value.state.legalMoves().first())
            assertNull(vm.ui.value.outOfDots)
            advanceUntilIdle()
        }
        assertNull(vm.ui.value.outOfDots)
    }
}
