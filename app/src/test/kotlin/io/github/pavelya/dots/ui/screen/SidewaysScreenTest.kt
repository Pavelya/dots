package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.engine.Player
import io.github.pavelya.dots.R
import io.github.pavelya.dots.game.Bubble
import io.github.pavelya.dots.game.CountGames
import io.github.pavelya.dots.game.FreeGame
import io.github.pavelya.dots.game.GameUiState
import io.github.pavelya.dots.ui.board.BoardInput
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The game board on a screen held sideways (A-47; game-screens.md, "A screen held sideways"), as
 * D-48's canvas frames show it: on a 1280 x 800 dp tablet, boss 2-20 (`wide-side-boss`) and two
 * players, Blue to move (`wide-side-two`) and Blue collecting (`wide-side-collect`); on an
 * 800 x 360 dp phone, 2-18 (`wide-phone-level`) and two players (`wide-phone-two`). The levels are
 * the frames' own games ([CountGames]) and the two-player games D-40's ([FreeGame]). Like the
 * frames, each screen has 24 dp of status bar and a gesture bar, 16 dp on the tablet and 12 dp on
 * the phone. Two more show the rule's other cases between two people: a 4 : 3 tablet held sideways
 * takes the side layout, and a foldable's inner screen held sideways keeps the upright layout to the
 * board's width. In Notebook, light and dark. Reference images in app/src/test/screenshots; they are
 * recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h800dp-xhdpi")
class SidewaysScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val human = Player.RED

    /** Draws [content] between the system bars: 24 dp at the top, and at the bottom 16 dp on a tablet and 12 dp on a phone. */
    private fun show(dark: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            DotsTheme(GameTheme.NOTEBOOK, dark) {
                Surface {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val gesture = if (maxHeight >= 600.dp) 16.dp else 12.dp
                        Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = gesture)) { content() }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun capture(name: String, dark: Boolean) =
        compose.onRoot().captureRoboImage("src/test/screenshots/$name${if (dark) "_dark" else ""}.png")

    /** A level's game screen as GameScreen lays it, with the mission in the corner. */
    @Composable
    private fun LevelScreen(ui: GameUiState) {
        val level = ui.level!!
        GameBoard(
            ui = ui,
            human = human,
            campaign = CampaignParts(
                title = stringResource(R.string.level_number, level.number),
                mission = missionNote(level, ui.mission!!, starCounter(level, ui, ui.mission!!)),
                boosters = BoosterParts(boosterTools(ui, human)) {},
                world = level.world,
            ),
            input = BoardInput.NONE,
            onUndo = {},
            onPause = {},
        )
    }

    /** The game of [played], the computer saying "Your move…" as in the frames. */
    private fun level(played: CountGames.Played): GameUiState =
        CountUi.of(played, human).let { it.copy(opponent = it.opponent?.copy(bubble = Bubble.YOUR_MOVE)) }

    private val pxPerDp get() = compose.density.density

    private fun bounds(node: SemanticsNode): Rect = node.boundsInRoot

    private fun board(): Rect = bounds(compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode())

    /** The side line TalkBack reads as [description], its start. */
    private fun line(description: String): SemanticsNode =
        compose.onNode(hasContentDescription(description, substring = true), useUnmergedTree = true).fetchSemanticsNode()

    /** The board's spacing in dp: its width over its [columns]. */
    private fun spacing(columns: Int): Int = (board().width / pxPerDp / columns).roundToInt()

    /** The middle of each of the lines [descriptions] is within 1 dp of the board's middle; the first left of the board, the rest right of it. */
    private fun linesLevel(vararg descriptions: String) {
        val board = board()
        descriptions.forEachIndexed { i, description ->
            val line = bounds(line(description))
            val off = abs(line.center.y - board.center.y) / pxPerDp
            assertTrue("$description: ${"%.2f".format(off)} dp from the board's middle", off <= 1f)
            if (i == 0) {
                assertTrue("$description left of the board", line.right <= board.left)
            } else {
                assertTrue("$description right of the board", line.left >= board.right)
            }
        }
    }

    /** The photo's size in dp, which a turn of the photo does not change. */
    private fun photoSize(): Int = (compose.onNodeWithTag(OPPONENT_PHOTO_TAG).fetchSemanticsNode().size.width / pxPerDp).roundToInt()

    /** Every button on the screen, the boosters, Stop and Done among them, is at least 48 x 48 dp. */
    private fun buttonsBigEnough() {
        val buttons = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("some buttons", buttons.isNotEmpty())
        for (button in buttons) {
            val size = bounds(button)
            val name = button.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
                ?: button.config.getOrNull(SemanticsProperties.Text)?.joinToString()
            assertTrue("$name: ${size.width / pxPerDp} x ${size.height / pxPerDp} dp", size.width / pxPerDp >= 47.5f && size.height / pxPerDp >= 47.5f)
        }
    }

    // A boss level on the tablet: 14 x 14 at 53 dp, the full photo and its bubble.

    private fun tabletBoss(dark: Boolean) {
        show(dark) { LevelScreen(level(CountGames.moleMid)) }
        assertEquals("14 x 14 on 1280 x 800", 53, spacing(14))
        assertEquals("the full photo", 124, photoSize())
        compose.onNodeWithText("Your move…").assertExists()
        linesLevel("Computer, score 1, 5 dots left", "You, score 2")
        buttonsBigEnough()
        capture("game_wide_side_boss", dark)
    }

    @Test
    fun tabletBoss() = tabletBoss(dark = false)

    @Test
    fun tabletBossDark() = tabletBoss(dark = true)

    /** TalkBack reads the left column, the board, then the right column. */
    @Test
    fun `TalkBack reads the opponent's column, the board, then the player's`() {
        show { LevelScreen(level(CountGames.moleMid)) }
        fun SemanticsNode.order(): Float? = generateSequence(this) { it.parent }
            .firstOrNull { it.config.getOrNull(SemanticsProperties.IsTraversalGroup) == true || it.config.getOrNull(SemanticsProperties.TraversalIndex) != null }
            ?.config?.getOrNull(SemanticsProperties.TraversalIndex)
        val computer = line("Computer, score 1").order()
        val board = compose.onNodeWithTag(BOARD_TAG, useUnmergedTree = true).fetchSemanticsNode().order()
        val you = line("You, score 2").order()
        val mission = compose.onNode(hasContentDescription("Mission. ", substring = true), useUnmergedTree = true).fetchSemanticsNode().order()
        assertEquals(listOf(0f, 1f, 2f, 2f), listOf(computer, board, you, mission))
    }

    // Two players on the tablet: 15 x 15 at 50 dp, Blue left and Red right.

    private fun tabletTwo(dark: Boolean) {
        show(dark) { GameScreen(FreeGame.viewModel(FreeGame.blueToMove), onToMap = {}, onRules = {}) }
        assertEquals("15 x 15 on 1280 x 800", 50, spacing(15))
        linesLevel("Blue, score 1, to move", "Red, score 4")
        compose.onNodeWithText("no limit").assertExists()
        buttonsBigEnough()
        capture("game_wide_side_two", dark)
    }

    @Test
    fun tabletTwo() = tabletTwo(dark = false)

    @Test
    fun tabletTwoDark() = tabletTwo(dark = true)

    private fun tabletCollect(dark: Boolean) {
        show(dark) { GameScreen(FreeGame.viewModel(FreeGame.redStopped), onToMap = {}, onRules = {}) }
        linesLevel("Blue, score 1, to move", "Red, score 4")
        compose.onNodeWithText("Blue, capture what is left, then tap Done.").assertExists()
        assertTrue("Done right of the board", bounds(compose.onNodeWithText("Done").fetchSemanticsNode()).left >= board().right)
        buttonsBigEnough()
        capture("game_wide_side_collect", dark)
    }

    @Test
    fun tabletCollect() = tabletCollect(dark = false)

    @Test
    fun tabletCollectDark() = tabletCollect(dark = true)

    /** Stop's note lies over the right column, its line and Stop, and leaves the board clear. */
    @Test
    fun tabletStopNote() {
        show { GameScreen(FreeGame.viewModel(FreeGame.blueToMove), onToMap = {}, onRules = {}) }
        val board = board()
        compose.onNode(hasText("Stop") and hasClickAction()).performClick()
        compose.waitForIdle()
        val stopHere = bounds(compose.onNodeWithText("Stop here").fetchSemanticsNode())
        assertTrue("Stop here right of the board", stopHere.left >= board.right)
        capture("game_wide_side_stop", dark = false)
    }

    // A level on a phone held sideways: 13 x 13 at 24 dp, the small photo and its bubble beside it.

    private fun phoneLevel(dark: Boolean) {
        show(dark) { LevelScreen(level(CountGames.fewSeedsMid)) }
        assertEquals("13 x 13 on 800 x 360", 24, spacing(13))
        assertEquals("the small photo", 62, photoSize())
        compose.onNodeWithText("Your move…").assertExists()
        linesLevel("Computer, score 1, 6 dots left", "You, score 2")
        buttonsBigEnough()
        capture("game_wide_phone_level", dark)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun phoneLevel() = phoneLevel(dark = false)

    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun phoneLevelDark() = phoneLevel(dark = true)

    // Two players on a phone held sideways: 15 x 15 at 21 dp.

    private fun phoneTwo(dark: Boolean) {
        show(dark) { GameScreen(FreeGame.viewModel(FreeGame.blueToMove), onToMap = {}, onRules = {}) }
        assertEquals("15 x 15 on 800 x 360", 21, spacing(15))
        linesLevel("Blue, score 1, to move", "Red, score 4")
        buttonsBigEnough()
        capture("game_wide_phone_two", dark)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun phoneTwo() = phoneTwo(dark = false)

    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun phoneTwoDark() = phoneTwo(dark = true)

    /** After a stop on a phone held sideways, the collector's row and Done fit under Red's line. */
    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun phoneCollect() {
        show { GameScreen(FreeGame.viewModel(FreeGame.redStopped), onToMap = {}, onRules = {}) }
        val done = bounds(compose.onNodeWithText("Done").fetchSemanticsNode())
        val screen = bounds(compose.onRoot().fetchSemanticsNode())
        assertTrue("Done ends ${(screen.bottom - done.bottom) / pxPerDp} dp above the screen's bottom", done.bottom <= screen.bottom - 12 * pxPerDp)
        buttonsBigEnough()
        capture("game_wide_phone_collect", dark = false)
    }

    // The rule's other cases between two people (game-screens.md, "When it applies").

    /** A 4 : 3 tablet held sideways takes the side layout: 36 dp either way for 15 x 15. */
    @Test
    @Config(qualifiers = "w1024dp-h768dp-xhdpi")
    fun fourByThree() {
        show { GameScreen(FreeGame.viewModel(FreeGame.blueToMove), onToMap = {}, onRules = {}) }
        assertEquals(36, spacing(15))
        linesLevel("Blue, score 1, to move", "Red, score 4")
        capture("game_wide_4x3_two", dark = false)
    }

    /**
     * A foldable's inner screen held sideways keeps the upright layout, whose board is larger, but
     * kept to the board's width: the top row, both lines and the tool bar.
     */
    @Test
    @Config(qualifiers = "w841dp-h701dp-xhdpi")
    fun foldable() {
        show { GameScreen(FreeGame.viewModel(FreeGame.blueToMove), onToMap = {}, onRules = {}) }
        assertEquals(32, spacing(15))
        val board = board()
        val top = bounds(compose.onNodeWithTag(TOP_ROW_TAG).fetchSemanticsNode())
        assertEquals("the top row as wide as the board", board.width / pxPerDp, top.width / pxPerDp, 1f)
        val red = bounds(line("Red, score 4"))
        val stop = bounds(compose.onNode(hasText("Stop") and hasClickAction()).fetchSemanticsNode())
        assertTrue("Red's line and Stop under the board, within its width", red.top >= board.bottom && red.left >= board.left && stop.left >= board.left)
        capture("game_wide_fold_two", dark = false)
    }
}
