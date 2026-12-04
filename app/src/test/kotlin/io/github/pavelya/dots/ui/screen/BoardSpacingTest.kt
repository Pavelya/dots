package io.github.pavelya.dots.ui.screen

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** The board's spacing from docs/design/flows.md, Wireframes, the layout rules. */
class BoardSpacingTest {
    /** The height left for the board: the screen less 24 dp of status bar, 12 dp of gesture bar, the top row and the player's line and tool bar. */
    private fun left(screen: Int) = (screen - 24 - 12 - 56 - 120).dp

    @Test
    fun `a 15 x 15 board is 24 dp on 360 x 800 and 21 dp on 320 x 568`() {
        assertEquals(24.dp, boardSpacing(360.dp, left(800), 15, 15))
        assertEquals(21.dp, boardSpacing(320.dp, left(568), 15, 15))
    }

    @Test
    fun `a 20 x 20 board takes the next whole dp that fits`() {
        assertEquals(18.dp, boardSpacing(360.dp, left(800), 20, 20))
    }

    @Test
    fun `with three-button navigation on a short phone the board takes a smaller spacing`() {
        // 48 dp of navigation bar instead of 12 leaves 320 dp of height on a 360 x 568 phone.
        assertEquals(21.dp, boardSpacing(360.dp, (568 - 24 - 48 - 56 - 120).dp, 15, 15))
    }

    /** Held sideways (game-screens.md, "A screen held sideways"): the room between the bars, the tool bar under the player's line. */
    private fun layout(width: Int, height: Int, size: Int) = gameLayout(width.dp, height.dp, size, size, (56 + 64).dp)

    @Test
    fun `a tablet held sideways takes the side layout, 50 dp for 15 x 15 and 53 dp for 14 x 14`() {
        // 1280 x 800 less 24 dp of status bar and 16 dp of gesture bar.
        assertEquals(GameLayout.Side(50.dp, 1280.dp, 760.dp, 15), layout(1280, 760, 15))
        assertEquals(53.dp, layout(1280, 760, 14).spacing)
        assertEquals(265.dp, (layout(1280, 760, 15) as GameLayout.Side).column)
    }

    @Test
    fun `a phone held sideways takes the side layout at 21 dp, where the upright one would give 9 dp`() {
        // 800 x 360 less 24 dp of status bar and 12 dp of gesture bar.
        assertEquals(9.dp, boardSpacing(800.dp, (324 - 56 - 120).dp, 15, 15))
        assertEquals(GameLayout.Side(21.dp, 800.dp, 324.dp, 15), layout(800, 324, 15))
        assertEquals(24.dp, layout(800, 324, 13).spacing)
    }

    @Test
    fun `a phone held upright keeps the upright layout across the whole width`() {
        assertEquals(GameLayout.Upright(24.dp, 360.dp), layout(360, 764, 15))
        assertEquals(GameLayout.Upright(21.dp, 320.dp), layout(320, 532, 15))
        // A small board is narrower than the screen by less than a spacing: the parts still take the whole width.
        assertEquals(GameLayout.Upright(51.dp, 360.dp), layout(360, 764, 7))
    }

    @Test
    fun `a tablet held upright keeps the upright layout across the whole width`() {
        assertEquals(GameLayout.Upright(53.dp, 800.dp), layout(800, 1240, 15))
    }

    @Test
    fun `a 4 x 3 tablet held sideways takes the side layout, 36 dp either way`() {
        // 1024 x 768 less the bars.
        assertEquals(36.dp, boardSpacing(1024.dp, (728 - 56 - 120).dp, 15, 15))
        assertEquals(GameLayout.Side(36.dp, 1024.dp, 728.dp, 15), layout(1024, 728, 15))
    }

    @Test
    fun `a foldable held sideways keeps the upright layout, kept to the board's width`() {
        // An 841 x 701 inner screen less the bars: 32 dp upright, 24 dp beside the board.
        assertEquals(24.dp, sideSpacing(841.dp, 661.dp, 15, 15))
        assertEquals(GameLayout.Upright(32.dp, 480.dp), layout(841, 661, 15))
    }

    @Test
    fun `the side layout needs 240 dp of paper on each side`() {
        assertEquals(null, sideSpacing(480.dp, 800.dp, 15, 15))
        assertEquals(1.dp, sideSpacing(495.dp, 800.dp, 15, 15))
    }
}
