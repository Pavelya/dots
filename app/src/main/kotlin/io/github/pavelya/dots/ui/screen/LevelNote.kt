package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dots.campaign.Level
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
 * settles. While it leaves, the board takes taps again. It is no wider than [noteWidth] ([noWiderThan]).
 */
@Composable
internal fun LevelNote(
    level: Level,
    daily: DailyPuzzle?,
    onResume: () -> Unit,
    motion: NoteMotion,
    corner: () -> Rect?,
    noteWidth: Dp = Dp.Unspecified,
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
                .noWiderThan(noteWidth)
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
