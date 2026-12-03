package dots.campaign

import dots.engine.Action
import dots.engine.GameState
import dots.engine.Notation
import dots.engine.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 4-1 and 4-2 each teach one idea that their answer needs (docs/design/rocks-and-pearls.md):
 * 4-1 a rock, which the answer's ring closes over, and 4-2 a pearl, without which it cannot pass.
 */
class RocksAndPearlsLevelsTest {

    private fun end(level: Level, solution: Solution): GameState =
        solution.line.fold(level.newGame()) { state, step -> state.play((step.action as Action.Place).pos).state }

    @Test
    fun `4-1's answer closes its ring over the rock at d6`() {
        val level = Campaign.level(4, 1)
        val rock = Notation.parse("d6")!!
        assertTrue(level.newGame().isBlocked(rock))

        val solution = Solver().solve(level)
        assertEquals(Verdict.SOLVED, solution.verdict)
        val end = end(level, solution)

        assertEquals(Player.RED, end.enclosedBy(rock), "the ring does not pass over the rock")
        assertTrue(end.isCaptured(Notation.parse("e6")!!), "the dot beside the rock is not captured")
    }

    @Test
    fun `4-2 cannot be passed without capturing the dot that starts on the pearl`() {
        val level = Campaign.level(4, 2)
        val pearl = level.map.points(LevelMap.COMPUTER_ON_BONUS).single()

        val solution = Solver().solve(level)
        assertEquals(Verdict.SOLVED, solution.verdict)
        assertTrue(end(level, solution).isCaptured(pearl), "the answer does not capture the dot on the pearl")

        // The same level with that dot on a plain point: the computer can stop every try.
        val plain = level.copy(map = LevelMap(level.map.rows.map { it.replace(LevelMap.COMPUTER_ON_BONUS, LevelMap.COMPUTER) }))
        assertEquals(Verdict.UNSOLVABLE, Solver().solve(plain).verdict)
    }
}
