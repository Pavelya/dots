package io.github.pavelya.dots.ui.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import dots.engine.Area
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.ui.motion.FirstStart

/**
 * The capture that plays on the title page of the first start (docs/design/first-start.md): the one
 * Level 1 asks for next, its dots in the places Level 1 has them, on a page [POINTS] squares wide.
 */
internal object TitleCapture {
    /** The points across and down, each in the middle of a square of its own. */
    const val POINTS = 5

    /** The blue dot, in the middle. */
    val BLUE = Pos(2, 2)

    /** The red dots in the order they land, the one that closes the ring last. */
    val REDS = listOf(Pos(2, 1), Pos(1, 2), Pos(3, 2), Pos(2, 3))

    /** What they capture. */
    val AREA = Area(Player.RED, listOf(BLUE))
}

/** A square's line on the title page, as its canvas frames draw it. */
private val LINE = 1.25.dp

/**
 * Draws the title page's capture [t] ms after the loading screen left (motion.md, "The first start"),
 * filling the drawing's square: the page's squares drawn from the middle outwards, then the dots, the
 * ring, the hatching and the cut as the board draws them.
 */
internal fun DrawScope.drawTitleCapture(t: Float, style: BoardStyle) {
    val geometry = BoardGeometry(TitleCapture.POINTS, TitleCapture.POINTS, size.width, size.height)
    val area = TitleCapture.AREA
    val ring = ringStroke(area, geometry, style.look)
    val closing = TitleCapture.REDS.last()
    drawSpreadingArea(area, ring, closing, FirstStart.wash(t), geometry, style)

    val middle = geometry.center(TitleCapture.BLUE)
    val reach = size.width / 2 * FirstStart.squares(t)
    if (reach > 0f) {
        for (i in 0 until TitleCapture.POINTS) {
            val at = geometry.center(i, i)
            drawLine(style.grid, Offset(at.x, middle.y - reach), Offset(at.x, middle.y + reach), LINE.toPx(), StrokeCap.Round)
            drawLine(style.grid, Offset(middle.x - reach, at.y), Offset(middle.x + reach, at.y), LINE.toPx(), StrokeCap.Round)
        }
    }

    drawAreaRing(area.by, ring, style, from = area.ring.indexOf(closing), drawn = FirstStart.ring(t))
    val dot = style.look.dot.px(geometry.spacing, density)
    drawDot(Player.BLUE, middle, dot, FirstStart.blue(t), FirstStart.cut(t), style)
    TitleCapture.REDS.forEachIndexed { i, red -> drawDot(Player.RED, geometry.center(red), dot, FirstStart.red(t, i), cut = 0f, style) }
}
