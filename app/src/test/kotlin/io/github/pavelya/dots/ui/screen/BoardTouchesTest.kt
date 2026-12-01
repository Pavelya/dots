package io.github.pavelya.dots.ui.screen

import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * The board touches beside the full photo stay above the opponent's line, whose right end holds the
 * computer's dots left in a level (game-screens.md, "The computer's dots left").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BoardTouchesTest {
    @Test
    fun `no board touch reaches down to the opponent's line`() {
        for (world in 1..4) {
            assertTrue("World $world has touches", BoardTouches.of(world).isNotEmpty())
            for (touch in BoardTouches.of(world)) {
                // Half the 1.6 dp pencil line reaches below the path.
                val bottom = touch.drawn.getBounds().bottom + 0.8f
                assertTrue("World $world: ${touch.path} reaches $bottom dp, the line starts at ${BoardTouches.LINE_TOP}", bottom < BoardTouches.LINE_TOP)
            }
        }
    }
}
