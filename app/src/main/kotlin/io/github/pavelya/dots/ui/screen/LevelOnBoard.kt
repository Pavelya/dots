package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import dots.campaign.Level
import dots.campaign.Mission
import dots.campaign.MissionStatus
import dots.campaign.Outcome
import dots.campaign.StarReach
import dots.campaign.Stars
import dots.campaign.Tutorial
import dots.daily.DailyPuzzle
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.theme.Palette

/** The most boxes the mission note ticks; a bigger capture mission counts in words. */
private const val MAX_BOXES = 8

/**
 * The star counter's numbers for the mission note (game-screens.md, "Star targets"): the stars in
 * [reach] during play, or at the end the stars [earned].
 */
data class StarCounter(val reach: StarReach, val earned: Int? = null)

/**
 * What the corner note says during a level (canvas frames `game-threat`, `result-win`, `stars-*` and
 * `level-note-tap`): "Mission", or "Mission done" once passed ("The dots ran out" for a rescue passed
 * that way), the mission in one line, and how it stands. A capture mission has a box per dot, ticked
 * as they fall, and the moves left; a survive mission the moves still to go. On a level whose stars
 * count the dots or moves used, the last row is the star [counter]. While the mission is played, the
 * first row ends in an (i): a tap on the note opens the level note ([LevelNote]). TalkBack reads it
 * as one sentence.
 */
@Composable
fun MissionNoteContent(level: Level, status: MissionStatus, counter: StarCounter? = null) {
    val style = Palette.current
    val mission = level.mission
    val head = stringResource(
        when {
            ranOut(level, status) -> R.string.mission_dots_ran_out
            status.outcome == Outcome.PASSED -> R.string.mission_done
            else -> R.string.mission_head
        },
    )
    val text = missionText(mission)
    val capture = mission as? Mission.Capture
    val movesLeft = status.movesLeft?.takeIf { status.outcome == Outcome.PLAYING }
    val progress = capture?.let { stringResource(R.string.result_progress, status.captured.coerceAtMost(it.dots), it.dots) }
    val left = movesLeft?.let { pluralStringResource(R.plurals.mission_moves_left, it, it) }
    val stars = counter?.let { starCounterText(level, it.reach, it.earned) }
    val description = listOfNotNull(head, text, progress, left, stars).joinToString(". ")
    Column(Modifier.clearAndSetSemantics { contentDescription = description; liveRegion = LiveRegionMode.Polite }) {
        if (status.outcome == Outcome.PLAYING) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(head, style = NoteText.small, color = style.graphite, modifier = Modifier.weight(1f))
                InfoMark(style)
            }
        } else {
            Text(head, style = NoteText.small, color = style.graphite)
        }
        Text(text, style = NoteText.label, color = style.pencil)
        if (capture != null && capture.dots <= MAX_BOXES) {
            Boxes(capture.dots, status.captured.coerceAtMost(capture.dots), style, Modifier.padding(top = 3.dp))
        } else if (progress != null) {
            Text(progress, style = NoteText.small, color = style.red)
        }
        left?.let { Text(it, style = NoteText.small, color = style.graphite) }
        counter?.let { StarCounterRow(it, level, style, Modifier.padding(top = 5.dp)) }
    }
}

/** The (i), 14 dp in Graphite: the mission note opens the level note (game-screens.md, "The level note"). */
@Composable
private fun InfoMark(style: Palette) {
    Icon(
        remember(style) { Doodles.icon(Doodles.INFO, style.graphite, width = 2f) },
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = Modifier.size(14.dp),
    )
}

/**
 * The star counter (draw.py, `star_counter`): the stars still in reach, 14 dp, filled in red and the
 * rest in outline; then a small piece of the player's for each dot or move the best of them still
 * allows. At the end, the stars earned and no pieces. No words, so it reads the same in any language.
 */
@Composable
private fun StarCounterRow(counter: StarCounter, level: Level, style: Palette, modifier: Modifier) {
    val filled = counter.earned ?: counter.reach.stars
    val pieces = if (counter.earned != null) 0 else counter.reach.more
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Row {
            for (i in 1..Stars.MAX) {
                val on = i <= filled
                Icon(
                    remember(on, style) { Doodles.star(if (on) style.red else style.graphite, on) },
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        if (pieces > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(pieces) { Piece(level.human, style, Modifier.size(8.dp)) }
            }
        }
    }
}

/** One box per dot to capture, the first [ticked] filled red with a tick (draw.py, `mission_note`). */
@Composable
private fun Boxes(count: Int, ticked: Int, style: Palette, modifier: Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gap = 3.dp
        val side = min(12.dp, (maxWidth - gap * (count - 1)) / count)
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            repeat(count) { i -> MissionBox(i < ticked, style, Modifier.size(side)) }
        }
    }
}

@Composable
private fun MissionBox(ticked: Boolean, style: Palette, modifier: Modifier) {
    Canvas(modifier) {
        val u = size.width / 12f
        val inset = 0.75f * u
        val boxSize = Size(size.width - 2 * inset, size.height - 2 * inset)
        val corner = CornerRadius(2.5f * u)
        if (ticked) {
            drawRoundRect(style.red, Offset(inset, inset), boxSize, corner)
            val tick = Path().apply {
                moveTo(2.5f * u, 6.5f * u)
                lineTo(5f * u, 9f * u)
                lineTo(10f * u, 3f * u)
            }
            drawPath(tick, style.paper, style = Stroke(width = 1.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        } else {
            drawRoundRect(style.graphite, Offset(inset, inset), boxSize, corner, style = Stroke(width = 1.5f * u))
        }
    }
}

/**
 * The level opening (canvas frames `game-start`, `stars-2-05-opening` and `level-note-opening`): a
 * taped note over the board with the level's name, its mission (for a rescue, how a dot is saved)
 * and the computer's head start, and a boss's rule. On a level whose stars count the dots or moves
 * used, the two- and three-star targets follow. When it [teaches], until the player first opens the
 * level note, its last line says the mission note brings it back. It shows for a moment and takes no
 * taps, so the board under it does; then the mission sits in the corner note. TalkBack reads it as
 * it appears.
 */
@Composable
fun LevelOpening(level: Level, modifier: Modifier = Modifier, teaches: Boolean = false) {
    val style = Palette.current
    TapedNote(style, modifier.semantics { liveRegion = LiveRegionMode.Polite }, angle = -1.5f) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.level_title, level.world, level.number), style = NoteText.label, color = style.graphite)
            Text(level.name, style = NoteText.display, color = if (level.rule != null) style.red else style.blue, textAlign = TextAlign.Center)
            MissionLine(level, style, Modifier.padding(top = 4.dp), TextAlign.Center)
            RescueHow(level, style, TextAlign.Center, Modifier.padding(top = 2.dp))
            Text(
                headStartSentence(level),
                style = NoteText.body,
                color = style.graphite,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )
            level.rule?.let {
                Text(ruleText(it), style = NoteText.body, color = style.red, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            }
            if (level.starBudget != null) StarTargetRows(level, style, from = 2, Modifier.padding(top = 6.dp))
            if (teaches) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    InfoMark(style)
                    Text(stringResource(R.string.level_note_teach), style = NoteText.small, color = style.graphite, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/**
 * Whether [level]'s opening ends with the line on the level note: from 1-4, the first level after
 * the tutorial, until the player has [opened] the note once, and only for a player who [skipped]
 * the guided steps. Every other player learns the tap from the step ([stepTeachesLevelNote]). The
 * tutorial's levels keep their own notes.
 */
fun teachesLevelNote(level: Level, opened: Boolean, skipped: Boolean): Boolean =
    !opened && skipped && Tutorial.lesson(level) == null

/**
 * Whether [level]'s first turn may show the step that teaches the tap on the mission note (A-38;
 * game-screens.md, "The step that teaches the tap"): from 1-4, until the player has [opened] the
 * note once, unless the guided steps are [skipped].
 */
fun stepTeachesLevelNote(level: Level, opened: Boolean, skipped: Boolean): Boolean =
    !opened && !skipped && Tutorial.lesson(level) == null

/** How a rescue is won, in Graphite under its mission (game-screens.md, "Star targets"); nothing for other missions. */
@Composable
internal fun RescueHow(level: Level, style: Palette, align: TextAlign, modifier: Modifier = Modifier) {
    if (level.mission !is Mission.Rescue) return
    Text(stringResource(R.string.mission_rescue_how), style = NoteText.body, color = style.graphite, textAlign = align, modifier = modifier)
}

/**
 * Star targets, one row each, [from] the given number of stars to three: a row of stars, then the
 * words. The Level card shows all three, the level opening two and three.
 */
@Composable
internal fun StarTargetRows(level: Level, style: Palette, from: Int, modifier: Modifier = Modifier) {
    val rows = if (level.stars == null) 1 else Stars.MAX
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier) {
        for (stars in from..rows) {
            val text = starTargetText(level, stars)
            val description = stringResource(R.string.stars_row, stars, text)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            ) {
                Row {
                    for (i in 1..Stars.MAX) {
                        val filled = i <= stars
                        Icon(
                            remember(filled, style) { Doodles.star(if (filled) style.red else style.graphite, filled) },
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(text, style = NoteText.body, color = style.pencil)
            }
        }
    }
}

/**
 * The daily puzzle's opening, as a level's ([LevelOpening]): a taped note over the board with
 * "Today's puzzle", its number and its mission, for a moment. Takes no taps.
 */
@Composable
fun DailyOpening(puzzle: DailyPuzzle, modifier: Modifier = Modifier) {
    val style = Palette.current
    TapedNote(style, modifier.semantics { liveRegion = LiveRegionMode.Polite }, angle = -1.5f) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.daily_title), style = NoteText.label, color = style.graphite)
            Text(stringResource(R.string.daily_number, puzzle.number), style = NoteText.display, color = style.red, textAlign = TextAlign.Center)
            MissionLine(puzzle.level, style, Modifier.padding(top = 4.dp))
            Text(
                stringResource(R.string.daily_same_for_everyone),
                style = NoteText.body,
                color = style.graphite,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** The mission in one line after the red target icon, as the Level card and the opening show it. */
@Composable
internal fun MissionLine(level: Level, style: Palette, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        Icon(
            remember(style) { Doodles.icon(Doodles.TARGET, style.red) },
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp),
        )
        Text(missionText(level.mission), style = NoteText.title, color = style.pencil, textAlign = align)
    }
}
