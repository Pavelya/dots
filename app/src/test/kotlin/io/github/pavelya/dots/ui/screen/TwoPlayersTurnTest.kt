package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import dots.engine.GameSettings
import dots.engine.Opening
import dots.engine.Player
import dots.engine.Pos
import dots.log.GameLogEntry
import io.github.pavelya.dots.game.FreeGame
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.gameViewModel
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Whose turn between two people on one phone or tablet (D-40, decision 0045; game-screens.md,
 * "Whose turn between two players"): a pen loop round the side to move, nothing over the board, no
 * photo, the board and both lines centred, and TalkBack hearing the turn once.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
class TwoPlayersTurnTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(game: GameViewModel, reduceMotion: Boolean = false) {
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
                DotsTheme { GameScreen(game, onToMap = {}, onRules = {}) }
            }
        }
    }

    private fun game(entry: GameLogEntry = FreeGame.blueToMove) = FreeGame.viewModel(entry)

    /** Places a dot as a player would: choose the point, then place it. */
    private fun place(game: GameViewModel, x: Int, y: Int) {
        compose.runOnUiThread { repeat(2) { game.onTap(Pos(x, y)) } }
        compose.waitForIdle()
    }

    /** Stop, then Stop here on Stop's note. */
    private fun stop() {
        compose.onNode(hasText("Stop") and hasClickAction()).performClick()
        compose.onNodeWithText("Stop here").performClick()
        compose.waitForIdle()
    }

    /** The side lines the loop goes round, as TalkBack reads them: always one, the side to move. */
    private fun circled(): List<String> =
        compose.onAllNodes(SemanticsMatcher.expectValue(TurnLoop, true), useUnmergedTree = true).fetchSemanticsNodes()
            .map { it.config[SemanticsProperties.ContentDescription].joinToString() }

    @Test
    fun `the loop goes round the side to move, moves after every dot and after a stop, and stays while a side collects`() {
        val game = game()
        show(game)
        assertEquals(listOf("Blue, score 1, to move"), circled())

        place(game, 14, 14)
        assertEquals(listOf("Red, score 4, to move"), circled())
        place(game, 0, 14)
        assertEquals(listOf("Blue, score 1, to move"), circled())

        // Blue stops: Red collects, and the loop goes round Red.
        stop()
        assertTrue(game.ui.value.state.isCleanup)
        assertEquals(listOf("Red, score 4, to move"), circled())

        // A dot placed while collecting does not pass the turn: the loop stays.
        place(game, 13, 14)
        assertEquals(listOf("Red, score 4, to move"), circled())
        place(game, 12, 14)
        assertEquals(listOf("Red, score 4, to move"), circled())
    }

    @Test
    fun `against the computer there is no loop`() {
        show(game(FreeGame.open))
        compose.onNode(hasContentDescription("You, score 4, to move")).assertExists()
        assertEquals(emptyList<String>(), circled())
    }

    /** Every node of the screen but the board, those inside it and those it sits in, that covers part of the board. */
    private fun overBoard(): List<String> {
        val board = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode()
        fun SemanticsNode.within(other: SemanticsNode): Boolean = generateSequence(parent) { it.parent }.any { it.id == other.id }
        return compose.onAllNodes(SemanticsMatcher("any node") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.id != board.id && !it.isRoot && !it.within(board) && !board.within(it) }
            .filter { it.boundsInRoot.overlaps(board.boundsInRoot) }
            .map { node -> node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: node.config.toString() }
    }

    /** A dot from each side, looking while the turn passes and once it has: nothing lies over the board. */
    private fun nothingOverTheBoard() {
        val game = game()
        compose.mainClock.autoAdvance = false
        show(game)
        compose.mainClock.advanceTimeByFrame()
        assertEquals(emptyList<String>(), overBoard())
        for ((x, y) in listOf(14 to 14, 0 to 14)) {
            compose.runOnUiThread { repeat(2) { game.onTap(Pos(x, y)) } }
            for (t in 0 until 10) {
                compose.mainClock.advanceTimeBy(100) // the banner used to show from a frame after the change for 1.2 s
                assertEquals("${t}00 ms after ($x, $y)", emptyList<String>(), overBoard())
            }
        }
        // Blue stops, and Red collects.
        compose.runOnUiThread { game.stop() }
        for (t in 0 until 10) {
            compose.mainClock.advanceTimeBy(100)
            assertEquals("${t}00 ms after the stop", emptyList<String>(), overBoard())
        }
    }

    @Test
    fun `on a phone nothing is laid over the board at a change of turn or when a side collects`() = nothingOverTheBoard()

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `on a tablet held sideways nothing is laid over the board at a change of turn or when a side collects`() = nothingOverTheBoard()

    /** The live regions on the screen, as TalkBack would hear them: what each says, by node. */
    private fun liveWords(): Map<Int, String> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion), useUnmergedTree = true).fetchSemanticsNodes()
            .associate { node ->
                val words = listOfNotNull(
                    node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(),
                    node.config.getOrNull(SemanticsProperties.Text)?.joinToString(),
                )
                node.id to words.joinToString(" ")
            }

    /** What TalkBack says after [step]: each live region that changed what it says. */
    private fun heard(step: () -> Unit): List<String> {
        val before = liveWords()
        step()
        compose.waitForIdle()
        return liveWords().filter { (id, words) -> words.isNotBlank() && before[id] != words }.values.sorted()
    }

    /** Two people on a 7 x 7 board, Red first: Red rings Blue's (5, 5) with its fourth dot. */
    private val small = GameSettings(width = 7, height = 7, dotsPerPlayer = 8, opening = Opening.EMPTY)

    @Test
    fun `TalkBack hears each change of turn once, and a score when it changes`() {
        val game = gameViewModel(newSettings = { small })
        show(game)
        compose.onNode(hasContentDescription("Red, score 0, to move")).assertExists()

        fun dot(x: Int, y: Int) = heard { compose.runOnUiThread { repeat(2) { game.onTap(Pos(x, y)) } } }
        assertEquals(listOf("Blue’s turn"), dot(5, 4))
        assertEquals(listOf("Red’s turn"), dot(5, 5))
        assertEquals(listOf("Blue’s turn"), dot(4, 5))
        assertEquals(listOf("Red’s turn"), dot(1, 1))
        assertEquals(listOf("Blue’s turn"), dot(6, 5))
        assertEquals(listOf("Red’s turn"), dot(3, 3))
        // Red's fourth dot rings Blue's (5, 5): the turn once, and Red's new score.
        assertEquals(listOf("Blue’s turn", "Red, score 1"), dot(5, 6))
        assertEquals(1, game.ui.value.state.score(Player.RED))
        // The lines still say which side is to move when TalkBack reaches them.
        compose.onNode(hasContentDescription("Blue, score 0, to move")).assertExists()
        compose.onNode(hasContentDescription("Red, score 1")).assertExists()
        assertEquals(listOf("Red’s turn"), dot(0, 6))
    }

    @Test
    fun `TalkBack hears a stop once, as the side that collects, and nothing while it collects`() {
        val game = game()
        show(game)
        assertEquals(listOf("Red collects"), heard { stop() })
        assertEquals(emptyList<String>(), heard { place(game, 14, 14) })
    }

    /** The photo is not on the screen of a two-player game, whatever its size. */
    private fun noPhoto() {
        show(game())
        compose.onNode(hasContentDescription("Blue, score 1, to move")).assertExists()
        assertEquals(0, compose.onAllNodesWithTag(OPPONENT_PHOTO_TAG, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `no photo between two people on a 360 x 800 phone`() = noPhoto()

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun `no photo between two people on a 360 x 640 phone`() = noPhoto()

    @Test
    @Config(qualifiers = "w320dp-h568dp")
    fun `no photo between two people on a 320 x 568 phone`() = noPhoto()

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `no photo between two people on a 412 x 915 phone`() = noPhoto()

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `no photo between two people on a tablet held sideways`() = noPhoto()

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun `no photo between two people on a tablet held upright`() = noPhoto()

    @Test
    fun `against the computer the photo stays`() {
        show(game(FreeGame.open))
        compose.onNodeWithTag(OPPONENT_PHOTO_TAG).assertExists()
    }

    private fun bounds(node: SemanticsNode): Rect = node.boundsInRoot

    @Test
    fun `on a 360 x 800 phone Blue's line, the board and Red's line sit in the middle`() {
        show(game())
        val dp = compose.density.density
        val top = bounds(compose.onNodeWithTag(TOP_ROW_TAG).fetchSemanticsNode())
        val blue = bounds(compose.onNode(hasContentDescription("Blue, score 1, to move")).fetchSemanticsNode())
        val red = bounds(compose.onNode(hasContentDescription("Red, score 4")).fetchSemanticsNode())
        val bar = bounds(compose.onNode(hasText("Stop") and hasClickAction()).fetchSemanticsNode())
        val above = (blue.top - top.bottom) / dp
        val below = (bar.top - red.bottom) / dp
        assertTrue("paper above Blue's line $above dp, under Red's line $below dp", abs(above - below) <= 1f)
        assertTrue("about 85 dp each, not $above dp", above in 70f..120f)
    }

    /** The screen round Red's line, as wide as its loop reaches: 10 dp at each end, 7 dp above and below. */
    private fun redLoop(): List<Int> {
        val red = bounds(compose.onNode(hasContentDescription("Red, score 4", substring = true)).fetchSemanticsNode())
        val dp = compose.density.density
        val pixels = compose.onRoot().captureToImage().toPixelMap()
        val left = maxOf(0, (red.left - 12 * dp).toInt())
        val right = minOf(pixels.width - 1, (red.right + 12 * dp).toInt())
        val top = maxOf(0, (red.top - 8 * dp).toInt())
        val bottom = minOf(pixels.height - 1, (red.bottom + 8 * dp).toInt())
        return (top..bottom).flatMap { y -> (left..right).map { x -> pixels[x, y].hashCode() } }
    }

    /** Blue places a dot; Red's line two frames later and a second later. */
    private fun loopDrawn(reduceMotion: Boolean): Pair<List<Int>, List<Int>> {
        val game = game()
        compose.mainClock.autoAdvance = false
        show(game, reduceMotion)
        compose.mainClock.advanceTimeByFrame()
        compose.runOnUiThread { repeat(2) { game.onTap(Pos(14, 14)) } }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        assertEquals(listOf("Red, score 4, to move"), circled())
        val soon = redLoop()
        compose.mainClock.advanceTimeBy(1_000)
        return soon to redLoop()
    }

    @Test
    fun `with animations removed the loop is there at once`() {
        val (soon, later) = loopDrawn(reduceMotion = true)
        assertTrue("the loop round Red is whole two frames after the turn passes", soon == later)
    }

    @Test
    fun `with animations on the loop is still being drawn two frames after the turn passes`() {
        val (soon, later) = loopDrawn(reduceMotion = false)
        assertNotEquals(soon, later)
    }
}
