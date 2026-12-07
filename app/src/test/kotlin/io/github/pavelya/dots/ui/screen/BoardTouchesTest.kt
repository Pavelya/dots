package io.github.pavelya.dots.ui.screen

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.toPath
import dots.campaign.Campaign
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Every world of the campaign has its board touches (docs/design/illustrations.md, "Board
 * touches"), and they stay above the opponent's line, whose right end holds the computer's dots
 * left in a level (game-screens.md, "The computer's dots left").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BoardTouchesTest {
    private val worlds = Campaign.levels.map { it.world }.distinct()

    /**
     * A world the campaign's levels name with no touches, or too few, fails here (new-world.md,
     * "What a world is made of"). `BoardTouches.of` still gives it none, so a debug build draws the
     * world while it is being made.
     */
    @Test
    fun `each world in the campaign has 3 or 4 board touches`() {
        for (world in worlds) {
            val count = doodles(world)
            assertTrue("World $world has $count board touches, not 3 or 4", count in 3..4)
        }
    }

    @Test
    fun `no board touch reaches down to the opponent's line`() {
        for (world in worlds) {
            for (touch in BoardTouches.of(world)) {
                // Half the 1.6 dp pencil line reaches below the path.
                val bottom = touch.drawn.getBounds().bottom + 0.8f
                assertTrue("World $world: ${touch.path} reaches $bottom dp, the line starts at ${BoardTouches.LINE_TOP}", bottom < BoardTouches.LINE_TOP)
            }
        }
    }

    /**
     * How many doodles [world]'s touches draw. One `Touch` holds all of one ink's doodles on one
     * side, and one doodle can take both inks (World 2's flower), so the count comes from the
     * drawing: each pen stroke (a path part that starts with `M`) joins the doodle of any stroke
     * that comes within [NEAR] dp of it. The doodles of a world are 30 dp or more apart.
     */
    private fun doodles(world: Int): Int {
        val strokes: List<Rect> = BoardTouches.of(world).flatMap { touch ->
            touch.path.split("M").filter { it.isNotBlank() }.map { addPathNodes("M$it").toPath().getBounds() }
        }
        val doodle = IntArray(strokes.size) { it }
        fun find(i: Int): Int = if (doodle[i] == i) i else find(doodle[i]).also { doodle[i] = it }
        for (i in strokes.indices) {
            for (j in 0 until i) {
                if (strokes[i].inflate(NEAR).overlaps(strokes[j])) doodle[find(i)] = find(j)
            }
        }
        return strokes.indices.map(::find).distinct().size
    }

    private companion object {
        /** Strokes this close belong to one doodle: a flower's petals and stem, a boat's hull and mast. */
        const val NEAR = 6f
    }
}
