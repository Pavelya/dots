package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dots.campaign.Holes
import dots.campaign.Level
import dots.campaign.LevelMap
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.theme.Palette

/** The kinds of special point a board can have, each with its own line on the Level card and in the level note. */
private enum class SpecialPoint { HOLE, ROCK, PEARL }

/**
 * A line for each kind of special point on [level]'s board, in the order holes, rocks, pearls, each
 * after the mark the board draws for it: whether holes are safe or open, what rocks and pearls do
 * (rocks-and-pearls.md, "The words"). The Level card and the level note both draw them, in the same
 * words. Nothing on a plain board. TalkBack reads each line once, its mark part of it.
 */
@Composable
internal fun SpecialPoints(level: Level, style: Palette) {
    val holes = holesLine(level)
    val rocks = level.map.points(LevelMap.BLOCKED).isNotEmpty()
    val pearls = level.map.bonusPoints().isNotEmpty()
    if (holes == null && !rocks && !pearls) return
    val rockWords = stringResource(R.string.level_rocks_label) to stringResource(R.string.level_rocks)
    val pearlWords = stringResource(R.string.level_pearls_label) to stringResource(R.string.level_pearls)
    val lines = listOfNotNull(
        holes?.let { SpecialPoint.HOLE to it },
        (SpecialPoint.ROCK to rockWords).takeIf { rocks },
        (SpecialPoint.PEARL to pearlWords).takeIf { pearls },
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for ((kind, words) in lines) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.semantics(mergeDescendants = true) { }) {
                PointMark(kind, style, Modifier.padding(top = 2.dp).size(20.dp))
                RuleLine(words.first, words.second, style)
            }
        }
    }
}

/**
 * A special point's mark, 20 dp, as the board draws it at 24 dp spacing (draw.py, `point_mark`): a
 * hole's gap in a scrap of grid, a rock's hatched square (the wall's mark), a pearl's circle.
 */
@Composable
private fun PointMark(kind: SpecialPoint, style: Palette, modifier: Modifier) {
    Canvas(modifier) {
        val u = size.width / 20f
        when (kind) {
            SpecialPoint.HOLE -> hole(u, style)
            SpecialPoint.ROCK -> rock(u, style)
            SpecialPoint.PEARL -> pearl(u, style)
        }
    }
}

/** A scrap of grid whose middle lines stop at a square gap, outlined like the board's edge. */
private fun DrawScope.hole(u: Float, style: Palette) {
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(style.graphite, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), u)
    for (a in listOf(2f, 18f)) {
        line(a, 0f, a, 20f)
        line(0f, a, 20f, a)
    }
    for ((a, b) in listOf(0f to 6f, 14f to 20f)) {
        line(10f, a, 10f, b)
        line(a, 10f, b, 10f)
    }
    drawRect(style.pencil, Offset(6f * u, 6f * u), Size(8f * u, 8f * u), style = Stroke(1.5f * u))
}

/** The wall's mark (BoardView, `drawWall`): a square 0.7 of the spacing, hatched with five Graphite lines. */
private fun DrawScope.rock(u: Float, style: Palette) {
    val half = 0.35f * SPACING * u
    val width = WIDTH * u
    val left = 10f * u - half
    val top = 10f * u - half
    clipRect(left, top, left + 2 * half, top + 2 * half) {
        for (i in 1..5) {
            val d = 4 * half * i / 6f
            drawLine(style.graphite, Offset(left, top + d), Offset(left + d, top), width * 0.6f)
        }
    }
    drawRect(style.pencil, Offset(left, top), Size(2 * half, 2 * half), style = Stroke(width))
}

/** A pearl (BoardView, `drawBonusPoints`): a circle in Pencil with a short Graphite shine in its upper left. */
private fun DrawScope.pearl(u: Float, style: Palette) {
    val at = Offset(10f * u, 10f * u)
    val width = WIDTH * u
    val shine = 0.2f * SPACING * u
    drawCircle(style.pencil, 0.35f * SPACING * u, at, style = Stroke(width))
    drawArc(
        style.graphite, startAngle = 195f, sweepAngle = 60f, useCenter = false,
        topLeft = Offset(at.x - shine, at.y - shine), size = Size(2 * shine, 2 * shine),
        style = Stroke(width * 0.8f, cap = StrokeCap.Round),
    )
}

/** The board spacing the marks are drawn at, and their line there (0.075 of it), in dp. */
private const val SPACING = 24f
private const val WIDTH = 1.8f

/**
 * On a level whose board has holes, the words of the line saying whether their edge is safe, like
 * the board's edge, or open, so a ring can go round them (decision 0034): its bold label and the
 * rest. The board draws both alike, so the player learns it here before the first move, and in the
 * level note during play. A level without holes has no line.
 */
@Composable
private fun holesLine(level: Level): Pair<String, String>? = when (level.holes) {
    Holes.NONE -> null
    Holes.BORDER -> stringResource(R.string.level_holes_border_label) to stringResource(R.string.level_holes_border)
    Holes.OPEN -> stringResource(R.string.level_holes_open_label) to stringResource(R.string.level_holes_open)
}
