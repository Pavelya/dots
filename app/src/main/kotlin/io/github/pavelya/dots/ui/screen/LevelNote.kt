package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dots.campaign.Level
import dots.campaign.LevelMap
import dots.daily.DailyPuzzle
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.motion.NoteGrow
import io.github.pavelya.dots.ui.motion.NoteMotion
import io.github.pavelya.dots.ui.motion.dim
import io.github.pavelya.dots.ui.theme.Palette

/**
 * The level note (canvas frames `level-note-*`; game-screens.md, "The level note"): opened by a tap
 * on the mission note, it gives the level's rules over the dimmed board, as the Level card does and
 * in its order, with Resume as its one button: the level's name, a boss's rule, the mission and how
 * a rescue is won, a line for each kind of special point on the board after its mark (holes, rocks,
 * pearls), and the star targets. It leaves out the board picture, the computer and the boosters,
 * which the board shows. On the daily puzzle ([daily]) it names the puzzle and has no stars.
 *
 * It is taped over the board and anchored at the bottom, like Pause, so Resume sits near the thumb;
 * when it is taller than the screen allows, it scrolls. Resume, or a tap on the board around it,
 * calls [onResume]; that tap places no dot. Back is the screen's.
 *
 * It grows out of the mission note, whose place on the screen [corner] gives, and goes back into it
 * ([motion], [NoteGrow]): the level opening's shrink played backward. Its words fade in as it
 * settles. While it leaves, the board takes taps again.
 */
@Composable
internal fun LevelNote(
    level: Level,
    daily: DailyPuzzle?,
    onResume: () -> Unit,
    motion: NoteMotion,
    corner: () -> Rect?,
) {
    val style = Palette.current
    val header = if (daily != null) stringResource(R.string.daily_title) else stringResource(R.string.level_title, level.world, level.number)
    val name = if (daily != null) stringResource(R.string.daily_number, daily.number) else level.name
    val title = stringResource(R.string.level_note_title, name)
    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .dim(style.scrim) { motion.up }
            .semantics { paneTitle = title },
    ) {
        // A 320 dp phone (canvas frames `small-level-note-*`): closer to the edges, less room between the parts.
        val small = maxWidth < 360.dp
        val side = if (small) 12.dp else 16.dp
        val bottom = if (small) 14.dp else 18.dp
        val room = maxHeight
        // A tap on the board around the note closes it, and places no dot; the note above takes its own taps.
        if (motion.open) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onResume() } })
        val own = remember { arrayOfNulls<Rect>(1) }
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .padding(start = side, end = side, bottom = bottom, top = 12.dp)
                .onGloballyPositioned { own[0] = it.boundsInRoot() }
                .grow(motion, corner) { own[0] }
                .rotate(NOTE_TURN)
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (small) 8.dp else 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = room - 12.dp - bottom)
                    .shadow(6.dp, RectangleShape, clip = false)
                    .background(style.card)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = if (small) 14.dp else 18.dp, bottom = 16.dp)
                    .graphicsLayer { alpha = if (motion.open) NoteGrow.wordsIn(motion.now) else NoteGrow.wordsOut(motion.now) },
            ) {
                Column(Modifier.semantics(mergeDescendants = true) { heading() }) {
                    Text(header, style = NoteText.label, color = style.graphite)
                    Text(name, style = NoteText.display, color = if (daily != null || level.rule != null) style.red else style.blue)
                }
                BossBanner(level, style)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    MissionLine(level, style)
                    RescueHow(level, style, TextAlign.Start)
                }
                SpecialPoints(level, style)
                if (daily == null) StarTargetRows(level, style, from = 1)
                BigButton(stringResource(R.string.pause_resume), style, onResume, Modifier.fillMaxWidth().padding(top = 2.dp))
            }
            // The tape sits a little right of the middle (draw.py, `level_note`).
            Tape(style, Modifier.offset(x = if (small) 18.dp else 14.dp, y = (-9).dp).rotate(3f).size(width = 64.dp, height = 18.dp))
        }
    }
}

/** The level note's turn, and the mission note's beyond it: it grows from the corner note's turn to its own. */
private const val NOTE_TURN = -1f
private const val CORNER_TURN = 2f

/**
 * Grows the note out of the [corner] note as [NoteMotion.up] goes from 0 to 1: their top right
 * corners meet, at the corner note's width and turn, as the level opening shrinks into it. Before
 * the note knows its [own] place it is not drawn; with no corner note to grow from, it slides up.
 */
private fun Modifier.grow(motion: NoteMotion, corner: () -> Rect?, own: () -> Rect?): Modifier = graphicsLayer {
    val p = motion.up
    if (p >= 1f) return@graphicsLayer
    val from = corner()
    val to = own()
    when {
        from == null -> translationY = (1f - p) * size.height
        to == null || to.width <= 0f -> alpha = 0f
        else -> {
            val q = 1f - p
            val scale = 1f + (from.width / to.width - 1f) * q
            transformOrigin = TransformOrigin(1f, 0f)
            scaleX = scale
            scaleY = scale
            translationX = (from.right - to.right) * q
            translationY = (from.top - to.top) * q
            rotationZ = (CORNER_TURN - NOTE_TURN) * q
        }
    }
}

/** The kinds of special point a board can have, each with its own line in the level note. */
private enum class SpecialPoint { HOLE, ROCK, PEARL }

/**
 * A line for each kind of special point on [level]'s board, after the mark the board draws for it:
 * whether holes are safe or open (as on the Level card), what rocks and pearls do. Nothing on a
 * plain board. TalkBack reads each line once, its mark part of it.
 */
@Composable
private fun SpecialPoints(level: Level, style: Palette) {
    val holes = holesLine(level)
    val rocks = level.map.points(LevelMap.BLOCKED).isNotEmpty()
    val pearls = level.map.points(LevelMap.BONUS).isNotEmpty()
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
