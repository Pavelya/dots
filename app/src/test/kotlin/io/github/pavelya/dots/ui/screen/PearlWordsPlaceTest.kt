package io.github.pavelya.dots.ui.screen

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import dots.campaign.Campaign
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.ui.board.BoardGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.math.max

/**
 * Where a capture on a pearl puts its +N and "A pearl counts double!" (rocks-and-pearls.md, "The
 * capture says why"; canvas frame `pearls-capture`): beside the area, covering no dot, rock or
 * pearl and no part of the area, across the board.
 */
class PearlWordsPlaceTest {
    /** A 10 x 10 board on a 360 dp phone at 3 px per dp: 36 dp spacing, as on the canvas frame. */
    private val geometry = BoardGeometry(10, 10, 1080f, 1080f)

    /** The same on a 320 dp phone: 32 dp spacing. */
    private val small = BoardGeometry(10, 10, 960f, 960f)

    /** "+3" over "A pearl counts double!" in Caveat 24 sp, two 28 sp lines about 180 dp wide, and the reach of their turn. */
    private val block = Size(3f * 184, 3f * 68)

    private fun Rect.distanceTo(p: Offset): Float = hypot(max(max(left - p.x, 0f), p.x - right), max(max(top - p.y, 0f), p.y - bottom))

    private fun List<Offset>.encloses(p: Offset): Boolean {
        var odd = false
        for (i in indices) {
            val a = this[i]
            val b = this[(i + 1) % size]
            if ((a.y > p.y) != (b.y > p.y) && p.x < a.x + (p.y - a.y) * (b.x - a.x) / (b.y - a.y)) odd = !odd
        }
        return odd
    }

    /** The block at [centre] is inside the board, keeps half a spacing from every dot, rock and pearl, and stays off the area. */
    private fun assertClear(state: GameState, ring: List<Pos>, centre: Offset, geometry: BoardGeometry = this.geometry) {
        val box = Rect(centre.x - block.width / 2, centre.y - block.height / 2, centre.x + block.width / 2, centre.y + block.height / 2)
        val slack = geometry.spacing / 4 + 0.01f
        assertTrue("across the board: $box", box.left >= 0f && box.top >= -slack && box.right <= geometry.width && box.bottom <= geometry.height + slack)
        for (y in 0 until state.height) for (x in 0 until state.width) {
            val taken = state.ownerAt(x, y) != null || state.isBlocked(x, y) || state.isBonus(x, y)
            if (taken) assertTrue("clear of ($x, $y)", box.distanceTo(geometry.center(x, y)) >= 0.5f * geometry.spacing)
        }
        val polygon = ring.map(geometry::center)
        val probes = (0..20).flatMap { i -> (0..20).map { j -> Offset(box.left + box.width * i / 20, box.top + box.height * j / 20) } }
        assertTrue("off the area", probes.none { polygon.encloses(it) })
    }

    @Test
    fun `on Oyster the words go beside the area, to its lower right, as on the canvas frame`() {
        val move = Campaign.level(4, 2).newGame().play(Pos(3, 8))
        val ring = move.captures.single().ring
        val centre = besideTheArea(move.state, listOf(ring), geometry, block)
        assertClear(move.state, ring, centre)
        // The frame's block sits at (5.9, 8.5) in points; this one within a point of it.
        val x = (centre.x - geometry.center(0, 0).x) / geometry.spacing
        val y = (centre.y - geometry.center(0, 0).y) / geometry.spacing
        assertEquals("column", 5.9f, x, 1f)
        assertEquals("row", 8.5f, y, 1f)
        assertClear(move.state, ring, besideTheArea(move.state, listOf(ring), small, block), small)
    }

    @Test
    fun `the computer's capture finds a clear place too`() {
        // Blue closes its ring round red's pair at d8; the lower red dot is on a pearl.
        val state = GameState.fromAscii(
            """
            ..........
            ..+.......
            ..........
            .#....#...
            ...B......
            ..BRB..+..
            ..BPB.....
            ..........
            .......#..
            ..........
            """,
            dotsPerPlayer = 20,
            first = Player.BLUE,
        )
        val move = state.play(Pos(3, 7))
        val capture = move.captures.single()
        assertEquals("on the pearl: 3 points", 3, capture.points)
        val centre = besideTheArea(move.state, listOf(capture.ring), geometry, block)
        assertClear(move.state, capture.ring, centre)
    }

    @Test
    fun `next to the board's edge the words stay inside the board`() {
        val state = GameState.fromAscii(
            """
            .B........
            BPB.......
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            """,
            dotsPerPlayer = 20,
            first = Player.BLUE,
        )
        // No capture here: the words for a ring at the top left corner still land on the board.
        val ring = listOf(Pos(1, 0), Pos(2, 1), Pos(1, 2), Pos(0, 1))
        val centre = besideTheArea(state, listOf(ring), geometry, block)
        assertClear(state, ring, centre)
    }
}
