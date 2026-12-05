package io.github.pavelya.dots.ui.board

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.data.PieceStyleId
import io.github.pavelya.dots.data.RingEffectId
import io.github.pavelya.dots.ui.theme.GameTheme
import io.github.pavelya.dots.ui.theme.Measure
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Neon arcade's light version draws no glow round its pieces or tubes (theme-neon-arcade.md, "Why
 * the light version has no glow"). With the hatching off, a still board uses the glow colours
 * (Magenta glow, Cyan glow) only for glows. So the same board drawn again with those two colours
 * swapped for others must not change a pixel in the light version, and must change some in the
 * dark one, which keeps its glows. Both boards are drawn in one place, one after the other, so they
 * line up to the pixel.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h400dp-xhdpi")
class NeonLightGlowTest {
    @get:Rule
    val compose = createComposeRule()

    /** Magenta has just captured a triangle; live discs and triangles round it (BoardScreenshotTest's special points). */
    private val captured: GameState = run {
        val start = GameState.fromAscii(
            """
            --.......--
            -.........-
            ...........
            ....R...+..
            ...R+R.....
            ...........
            ...B..--...
            ...BR.-....
            .....#.....
            -.....B...-
            --.......--
            """,
            dotsPerPlayer = 20,
            first = Player.BLUE,
        )
        val after = start.play(Pos(4, 4)).state.play(Pos(4, 5))
        assertEquals(1, after.captures.size)
        after.state
    }

    /** The board in Neon arcade, then the same with the glow colours swapped: their pixels. */
    private fun boards(
        dark: Boolean,
        highContrast: Boolean = false,
        pieces: PieceStyleId = PieceStyleId.DEFAULT,
        rings: RingEffectId = RingEffectId.DEFAULT,
    ): Pair<IntArray, IntArray> {
        val usual = BoardStyle.of(GameTheme.NEON_ARCADE, dark, highContrast, pieces, rings).let { it.copy(look = it.look.copy(hatch = Measure())) }
        val swapped = usual.copy(palette = usual.palette.copy(redPale = Color(0xFF00FF00), bluePale = Color(0xFFFF8800)))
        val style = mutableStateOf(usual)
        compose.setContent {
            Box(Modifier.size(360.dp).testTag("board")) {
                BoardView(captured, style.value, "board", Modifier.fillMaxSize(), lastMove = Pos(4, 5))
            }
        }
        compose.waitForIdle()
        fun pixels(): IntArray = compose.onNodeWithTag("board").captureToImage().toPixelMap().buffer
        val before = pixels()
        compose.runOnUiThread {
            style.value = swapped
            Snapshot.sendApplyNotifications()
        }
        compose.waitForIdle()
        return before to pixels()
    }

    @Test
    fun lightBoardHasNoGlow() {
        val (usual, swapped) = boards(dark = false)
        assertArrayEquals("Neon arcade light draws a glow", usual, swapped)
    }

    @Test
    fun lightBoardWithHighContrastPiecesHasNoGlow() {
        val (usual, swapped) = boards(dark = false, highContrast = true)
        assertArrayEquals("Neon arcade light, high contrast, draws a glow", usual, swapped)
    }

    @Test
    fun lightBoardWithRubberStampAndHeartsAndClubsHasNoGlow() {
        val (usual, swapped) = boards(dark = false, pieces = PieceStyleId.HEARTS_AND_CLUBS, rings = RingEffectId.RUBBER_STAMP)
        assertArrayEquals("Neon arcade light, Rubber stamp, draws a glow", usual, swapped)
    }

    /** The test can see a glow: the dark version's pieces and tubes have one. */
    @Test
    fun darkBoardGlows() {
        val (usual, swapped) = boards(dark = true)
        assertNotEquals("Neon arcade dark draws no glow", usual.toList(), swapped.toList())
    }

    /** With high-contrast pieces, the dark version's tubes keep their glow. */
    @Test
    fun darkBoardWithHighContrastPiecesKeepsTheTubesGlow() {
        val (usual, swapped) = boards(dark = true, highContrast = true)
        assertNotEquals("Neon arcade dark, high contrast, draws no glow", usual.toList(), swapped.toList())
    }
}
