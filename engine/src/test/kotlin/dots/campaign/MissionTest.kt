package dots.campaign

import dots.engine.Action
import dots.engine.Booster
import dots.engine.GameState
import dots.engine.Notation
import dots.engine.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Each mission on a small hand-made board. The human is red and moves first; moves alternate. */
class MissionTest {

    /** Red takes the blue dot at c3 by playing d3. */
    private val redCaptures = listOf(
        ".....",
        "..R..",
        ".RB..",
        "..R..",
        ".....",
    )

    /** Blue takes the red dot at c3 by playing d3. */
    private val blueCaptures = listOf(
        ".....",
        "..B..",
        ".BR..",
        "..B..",
        ".....",
    )

    /** Blue takes the red dot at b3 by playing a3; red saves it by playing a3 first. */
    private val redNearEdge = listOf(
        ".....",
        ".B...",
        ".RB..",
        ".B...",
        ".....",
    )

    /** Red takes the blue dot at b3 by playing a3; blue saves it by playing a3 first. */
    private val blueNearEdge = listOf(
        ".....",
        ".R...",
        ".BR..",
        ".R...",
        ".....",
    )

    private fun level(mission: Mission, dots: Int, map: List<String>) =
        Level(1, 1, "Test", Strength.EASY, dots, LevelMap(map), mission)

    private fun GameState.then(vararg moves: String): GameState =
        moves.fold(this) { state, move -> state.play(Notation.parse(move)!!).state }

    private fun assertStatus(level: Level, state: GameState, outcome: Outcome, reason: Reason?, movesLeft: Int? = null) {
        val status = level.status(state)
        assertEquals(outcome, status.outcome, "outcome in\n${state.toAscii()}")
        assertEquals(reason, status.reason, "reason in\n${state.toAscii()}")
        assertEquals(movesLeft, status.movesLeft, "moves left in\n${state.toAscii()}")
        assertEquals(outcome != Outcome.PLAYING, level.isOver(state))
        assertEquals(outcome == Outcome.PASSED, level.isPassed(state))
    }

    // Capture N in M moves

    @Test
    fun `capture passes on the move that takes the last dot it needs`() {
        val level = level(Mission.Capture(dots = 1, moves = 2), dots = 3, redCaptures)
        val start = level.newGame()
        assertStatus(level, start, Outcome.PLAYING, null, movesLeft = 2)

        val before = start.then("a1", "e5")
        assertStatus(level, before, Outcome.PLAYING, null, movesLeft = 1)

        val after = before.then("d3")
        assertStatus(level, after, Outcome.PASSED, Reason.CAPTURED_ENOUGH, movesLeft = 0)
        assertFalse(after.isOver, "the level ends before the game would")
        assertEquals(1, level.status(after).captured)
    }

    @Test
    fun `capture fails right after the last move it allows`() {
        val level = level(Mission.Capture(dots = 1, moves = 2), dots = 3, redCaptures)

        assertStatus(level, level.newGame().then("a1", "e5"), Outcome.PLAYING, null, movesLeft = 1)
        assertStatus(level, level.newGame().then("a1", "e5", "a5"), Outcome.FAILED, Reason.OUT_OF_MOVES, movesLeft = 0)
    }

    @Test
    fun `a turn with a double dot is one move, and its second dot can still pass on the last move`() {
        val level = Level(1, 1, "Test", Strength.EASY, 2, LevelMap(redCaptures), Mission.Capture(dots = 1, moves = 2), boosters = mapOf(Booster.DOUBLE_DOT to 1))
        val last = level.newGame().then("a1", "e5")
        assertStatus(level, last, Outcome.PLAYING, null, movesLeft = 1)

        // The last move: a double dot, then a5 and d3, which captures.
        val doubled = last.apply(Action.DoubleDot).state.then("a5")
        assertStatus(level, doubled, Outcome.PLAYING, null, movesLeft = 0)
        assertStatus(level, doubled.then("d3"), Outcome.PASSED, Reason.CAPTURED_ENOUGH, movesLeft = 0)
    }

    @Test
    fun `capture fails early once too few computer dots are left to take`() {
        // One blue dot can be taken, and blue's dots on the border are safe: after two of them,
        // only 1 + 1 dots are left to capture, fewer than 3.
        val level = level(Mission.Capture(dots = 3, moves = 3), dots = 3, redCaptures)

        assertStatus(level, level.newGame().then("a1", "e1"), Outcome.PLAYING, null, movesLeft = 2)
        assertStatus(level, level.newGame().then("a1", "e1", "a2", "e2"), Outcome.FAILED, Reason.OUT_OF_REACH, movesLeft = 1)
    }

    @Test
    fun `a pass is not a move`() {
        val level = level(Mission.Capture(dots = 1, moves = 1), dots = 3, redCaptures)
        val state = level.newGame().pass().then("e5")

        assertStatus(level, state, Outcome.PLAYING, null, movesLeft = 1)
    }

    // Survive M moves

    @Test
    fun `survive fails on the computer's move that captures a dot`() {
        val level = level(Mission.Survive(2), dots = 3, blueCaptures)

        assertStatus(level, level.newGame().then("a1"), Outcome.PLAYING, null, movesLeft = 2)
        val state = level.newGame().then("a1", "d3")
        assertStatus(level, state, Outcome.FAILED, Reason.LOST_A_DOT, movesLeft = 1)
        assertEquals(1, level.status(state).lost)
    }

    @Test
    fun `survive passes once the computer has placed M dots without a capture`() {
        val level = level(Mission.Survive(2), dots = 3, blueCaptures)

        assertStatus(level, level.newGame().then("d3", "e5"), Outcome.PLAYING, null, movesLeft = 1)
        assertStatus(level, level.newGame().then("d3", "e5", "a1"), Outcome.PLAYING, null, movesLeft = 1)
        assertStatus(level, level.newGame().then("d3", "e5", "a1", "e1"), Outcome.PASSED, Reason.SURVIVED, movesLeft = 0)
    }

    @Test
    fun `survive passes early once the computer can capture nothing more`() {
        // Red places both its dots on the border next to its first one: no red dot can be
        // captured any more, and none will be placed.
        val level = level(Mission.Survive(2), dots = 2, listOf("R....", ".....", "..B..", ".....", "....."))

        assertStatus(level, level.newGame().then("a2", "c4"), Outcome.PLAYING, null, movesLeft = 1)
        assertStatus(level, level.newGame().then("a2", "c4", "a3"), Outcome.PASSED, Reason.SURVIVED, movesLeft = 1)
    }

    // Rescue

    @Test
    fun `rescue passes on the move that joins the dot to the border`() {
        val level = level(Mission.Rescue(Notation.parse("b3")!!), dots = 2, redNearEdge)

        assertStatus(level, level.newGame(), Outcome.PLAYING, null)
        assertStatus(level, level.newGame().then("a3"), Outcome.PASSED, Reason.DOT_SAFE)
    }

    @Test
    fun `rescue fails on the move that captures the dot`() {
        val level = level(Mission.Rescue(Notation.parse("b3")!!), dots = 2, redNearEdge)

        assertStatus(level, level.newGame().then("e5", "a3"), Outcome.FAILED, Reason.DOT_CAPTURED)
    }

    @Test
    fun `a diagonal join to the border does not rescue the dot`() {
        val level = level(Mission.Rescue(Notation.parse("b3")!!), dots = 2, redNearEdge)

        assertStatus(level, level.newGame().then("a2"), Outcome.PLAYING, null)
        assertStatus(level, level.newGame().then("a2", "a3"), Outcome.FAILED, Reason.DOT_CAPTURED)
    }

    @Test
    fun `rescue passes when the game ends with the dot still there`() {
        val level = level(Mission.Rescue(Notation.parse("b3")!!), dots = 1, redNearEdge)
        val end = level.newGame().then("e5", "e1")

        assertTrue(end.isOver)
        assertStatus(level, end, Outcome.PASSED, Reason.GAME_OVER)
    }

    // Target

    @Test
    fun `target passes on the move that captures the target`() {
        val level = level(Mission.Target(Notation.parse("b3")!!), dots = 2, blueNearEdge)

        assertStatus(level, level.newGame(), Outcome.PLAYING, null)
        assertStatus(level, level.newGame().then("a3"), Outcome.PASSED, Reason.TARGET_CAPTURED)
    }

    @Test
    fun `target fails on the move that makes the target safe`() {
        val level = level(Mission.Target(Notation.parse("b3")!!), dots = 2, blueNearEdge)

        assertStatus(level, level.newGame().then("e5"), Outcome.PLAYING, null)
        assertStatus(level, level.newGame().then("e5", "a3"), Outcome.FAILED, Reason.TARGET_SAFE)
    }

    @Test
    fun `target fails when the game ends with the target still there`() {
        val level = level(Mission.Target(Notation.parse("b3")!!), dots = 1, blueNearEdge)

        assertStatus(level, level.newGame().then("e5", "e1"), Outcome.FAILED, Reason.GAME_OVER)
    }

    // Win, win by N, win with fewer dots

    @Test
    fun `win with an exposed dot passes only at the end of the game, and a draw fails`() {
        val level = level(Mission.Win, dots = 1, redCaptures)

        assertStatus(level, level.newGame().then("d3"), Outcome.PLAYING, null)
        assertStatus(level, level.newGame().then("d3", "e5"), Outcome.PASSED, Reason.GAME_OVER)
        assertStatus(level, level.newGame().then("a1", "e5"), Outcome.FAILED, Reason.GAME_OVER)
    }

    @Test
    fun `win fails early once even every capturable dot would not be enough`() {
        // Every blue dot is joined to the border in a straight line, and blue plays b1 to take b2.
        // Then red is one dot down with nothing left to capture but blue's last dot.
        val map = listOf(
            "..B...",
            "BRB...",
            "BB....",
            "......",
            "....R.",
            "......",
        )
        val level = level(Mission.Win, dots = 2, map)

        assertStatus(level, level.newGame().then("f6"), Outcome.PLAYING, null)
        val state = level.newGame().then("f6", "b1")
        assertFalse(state.isOver, "red and blue each have a dot left")
        assertStatus(level, state, Outcome.FAILED, Reason.OUT_OF_REACH)
    }

    @Test
    fun `win by N needs the margin, not only more captures`() {
        val level = level(Mission.WinBy(2), dots = 2, redCaptures)

        assertStatus(level, level.newGame().then("d3", "e5"), Outcome.PLAYING, null)
        val end = level.newGame().then("d3", "e5", "a1", "e1")
        assertEquals(Player.RED, end.winner)
        assertStatus(level, end, Outcome.FAILED, Reason.GAME_OVER)
    }

    @Test
    fun `win with fewer dots gives the player a smaller budget`() {
        val level = level(Mission.WinWithFewerDots(1), dots = 2, redCaptures)
        val start = level.newGame()

        assertEquals(1, level.humanDots)
        assertEquals(1, start.dotsLeft(Player.RED))
        assertEquals(2, start.dotsLeft(Player.BLUE))

        val afterRed = start.then("d3", "e5")
        assertFalse(afterRed.isOver, "blue places its last dot alone")
        assertStatus(level, afterRed, Outcome.PLAYING, null)
        assertStatus(level, afterRed.then("e1"), Outcome.PASSED, Reason.GAME_OVER)
        assertEquals(1, afterRed.dotsPlaced(Player.RED))
        assertEquals(1, afterRed.dotsPlaced(Player.BLUE))
    }

    /** Red takes the blue dot at c3 by playing d3, and every red dot is joined to the border through a3. */
    private val redCapturesSafely = listOf(
        "......",
        ".RRR..",
        "RRB...",
        ".RRR..",
        "......",
        "......",
    )

    @Test
    fun `win fails at the player's last dot when they are behind, with the computer's dots unplaced`() {
        val level = level(Mission.WinWithFewerDots(2), dots = 4, blueCaptures)

        // Blue takes c3; red still has a dot, and blue's dots are all exposed.
        val behind = level.newGame().then("a1", "d3")
        assertStatus(level, behind, Outcome.PLAYING, null)

        // Red's last dot: red can never capture again, so 0 to 1 is final.
        val last = behind.then("a5")
        assertEquals(0, last.dotsToPlace(Player.RED))
        assertEquals(3, last.dotsLeft(Player.BLUE))
        assertFalse(last.isOver, "blue still has dots to place")
        assertStatus(level, last, Outcome.FAILED, Reason.OUT_OF_REACH)
    }

    @Test
    fun `win passes at the player's last dot when they lead and none of their dots can be captured`() {
        val level = level(Mission.WinWithFewerDots(1), dots = 3, redCapturesSafely)

        val last = level.newGame().then("d3")
        assertEquals(1, level.status(last).captured)
        assertEquals(3, last.dotsLeft(Player.BLUE))
        assertFalse(last.isOver, "blue still has dots to place")
        assertStatus(level, last, Outcome.PASSED, Reason.SETTLED)
    }

    @Test
    fun `win plays on to the computer's last dot while it can still capture one of the player's`() {
        // Red leads 1 to 0 after its last dot, but its ring round c3 is not joined to the border.
        val level = level(Mission.WinWithFewerDots(1), dots = 3, redCaptures)

        val last = level.newGame().then("d3")
        assertStatus(level, last, Outcome.PLAYING, null)
        assertStatus(level, last.then("e5", "e1"), Outcome.PLAYING, null)
        val end = last.then("e5", "e1", "a1")
        assertTrue(end.isOver)
        assertStatus(level, end, Outcome.PASSED, Reason.GAME_OVER)
    }

    @Test
    fun `a pass at the player's last dot earns the stars the game would have earned at its end`() {
        val level = Level(
            1, 1, "Test", Strength.EASY, 3, LevelMap(redCapturesSafely),
            Mission.WinWithFewerDots(1), stars = Stars(StarMeasure.MARGIN, 2, 3),
        )
        val last = level.newGame().then("d3")
        val early = level.result(last)

        val end = last.then("f6", "f5", "f4")
        assertTrue(end.isOver)
        val late = level.result(end)
        assertEquals(Reason.SETTLED, early.status.reason)
        assertEquals(Reason.GAME_OVER, late.status.reason)
        assertTrue(early.isPassed && late.isPassed)
        assertEquals(late.starScore, early.starScore)
        assertEquals(late.stars, early.stars)
    }

    // Levels

    @Test
    fun `a mission decided before the first move is refused`() {
        val safe = listOf(".....", ".....", "R.B..", ".....", ".....")

        val error = runCatching { level(Mission.Rescue(Notation.parse("a3")!!), dots = 2, safe) }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException && "already decided" in error.message!!, "$error")
    }

    @Test
    fun `a dot captured on a bonus point counts 2 toward a capture mission`() {
        val map = listOf(
            ".......",
            "...R...",
            "..R+R..",
            ".......",
            ".......",
        )
        val level = level(Mission.Capture(dots = 2, moves = 2), 3, map)
        // Blue steps onto the bonus point, and red closes the ring round it.
        val end = level.newGame().then("a5", "d3", "d4")

        assertStatus(level, end, Outcome.PASSED, Reason.CAPTURED_ENOUGH, movesLeft = 0)
        assertEquals(2, level.status(end).captured)
    }

    @Test
    fun `a computer dot that starts on a bonus point counts 2 toward a capture mission`() {
        val map = listOf(
            ".......",
            "...R...",
            "..RQ...",
            "...R...",
            ".......",
        )
        val level = level(Mission.Capture(dots = 2, moves = 1), 3, map)
        val end = level.newGame().then("e3")

        assertStatus(level, end, Outcome.PASSED, Reason.CAPTURED_ENOUGH, movesLeft = 0)
        assertEquals(2, level.status(end).captured)
        assertEquals(2, end.score(Player.RED))
    }

    @Test
    fun `what is still within reach counts the bonus points the computer may yet step on`() {
        val withBonus = listOf(
            ".....",
            ".....",
            "..B..",
            ".....",
            "....+",
        )
        // One exposed dot, and one more the computer may place: 2, or 3 if it lands on the bonus point.
        val level = level(Mission.Capture(dots = 3, moves = 1), 1, withBonus)

        assertStatus(level, level.newGame(), Outcome.PLAYING, null, movesLeft = 1)
        val error = assertFailsWith<IllegalArgumentException> {
            level(Mission.Capture(dots = 3, moves = 1), 1, withBonus.map { it.replace('+', '.') })
        }
        assertTrue("already decided" in error.message!!, error.message)
    }
}
