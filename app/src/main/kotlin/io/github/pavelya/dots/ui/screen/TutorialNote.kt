package io.github.pavelya.dots.ui.screen

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dots.campaign.Tutorial
import dots.campaign.Tutorial.Lesson
import dots.campaign.Tutorial.Prompt
import io.github.pavelya.dots.R
import io.github.pavelya.dots.data.FirstMeeting
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.ui.theme.Palette

/**
 * The tutorial's step note (the wireframes' "Tutorial level"): the step and its lesson in small
 * capitals, one sentence in handwriting, and Skip. In level 1, when dots are placed by drag, the
 * default, a line says that two taps can be chosen in Settings (decision 0026). The sentence
 * follows the placing [method], so the tutorial works with either. TalkBack reads each new sentence.
 */
@Composable
internal fun TutorialNote(step: Tutorial.Step, method: PlacingMethod, style: Palette, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    StepNote(
        label = stringResource(R.string.tutorial_step, step.number, Tutorial.LESSONS, stringResource(lessonName(step.lesson))),
        sentence = stringResource(sentence(step, method)),
        style = style,
        onSkip = onSkip,
        modifier = modifier,
        extra = stringResource(R.string.tutorial_two_taps_in_settings).takeIf { step.lesson == Lesson.PLACING && method == PlacingMethod.DRAG },
    )
}

/**
 * The step that teaches the tap on the mission note (A-38; game-screens.md, "The step that teaches
 * the tap"): the tutorial's step note, labelled "One more step · The rules", with one sentence for
 * both placing methods. It lies over the player's line and the tool bar, at least [LEVEL_STEP_HEIGHT] tall.
 */
@Composable
internal fun LevelNoteStep(style: Palette, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    StepNote(
        label = stringResource(R.string.level_note_step_label),
        sentence = stringResource(R.string.level_note_step),
        style = style,
        onSkip = onSkip,
        modifier = modifier.heightIn(min = LEVEL_STEP_HEIGHT),
    )
}

/**
 * The step that teaches rocks on 4-1 or pearls on 4-2 (A-40; rocks-and-pearls.md, "First meeting"):
 * the tutorial's step note, labelled "New · Rocks" or "New · Pearls", with one sentence. It lies
 * where the level note's step lies, over the player's line and the tool bar.
 */
@Composable
internal fun MeetingStep(meeting: FirstMeeting, style: Palette, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    val (label, sentence) = when (meeting) {
        FirstMeeting.ROCKS -> R.string.meeting_rocks_label to R.string.meeting_rocks
        FirstMeeting.PEARLS -> R.string.meeting_pearls_label to R.string.meeting_pearls
    }
    StepNote(
        label = stringResource(label),
        sentence = stringResource(sentence),
        style = style,
        onSkip = onSkip,
        modifier = modifier.heightIn(min = LEVEL_STEP_HEIGHT),
    )
}

/** The level note's step covers the player's line and the tool bar (draw.py, `step_note`). */
internal val LEVEL_STEP_HEIGHT = 110.dp

/** A guided step's note: its [label] in small capitals, the [sentence] in handwriting, an [extra] line under it, and Skip. */
@Composable
private fun StepNote(label: String, sentence: String, style: Palette, onSkip: () -> Unit, modifier: Modifier = Modifier, extra: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .rotate(-1f)
            .shadow(4.dp, RectangleShape, clip = false)
            .background(style.card)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(label.uppercase(), style = STEP_LABEL, color = style.graphite)
            Text(sentence, style = SENTENCE, color = style.pencil)
            if (extra != null) Text(extra, style = NoteText.small, color = style.graphite)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onSkip)
                .padding(horizontal = 10.dp),
        ) {
            Text(stringResource(R.string.tutorial_skip), style = NoteText.label, color = style.graphite, textDecoration = TextDecoration.Underline)
        }
    }
}

/** The wireframe's step label: 11 sp, extra bold, spaced out. */
private val STEP_LABEL: TextStyle
    @Composable @ReadOnlyComposable
    get() = NoteText.small.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.06.em)

/** The step's sentence in handwriting (Caveat 24 on the wireframe). */
private val SENTENCE: TextStyle
    @Composable @ReadOnlyComposable
    get() = HAND.copy(lineHeight = 28.sp)

@StringRes
private fun lessonName(lesson: Lesson): Int = when (lesson) {
    Lesson.PLACING -> R.string.tutorial_lesson_placing
    Lesson.LINKING -> R.string.tutorial_lesson_linking
    Lesson.CAPTURING -> R.string.tutorial_lesson_capturing
}

/** The sentence for [step] when dots are placed by [method]. */
@StringRes
internal fun sentence(step: Tutorial.Step, method: PlacingMethod): Int {
    val drag = method == PlacingMethod.DRAG
    return when (step.prompt) {
        Prompt.PLACE -> if (drag) R.string.tutorial_place_drag else R.string.tutorial_place
        Prompt.CONFIRM -> if (drag) R.string.tutorial_confirm_drag else R.string.tutorial_confirm
        Prompt.JOIN -> if (drag) R.string.tutorial_join_drag else R.string.tutorial_join
        Prompt.CLOSE -> if (drag) R.string.tutorial_close_drag else R.string.tutorial_close
        Prompt.BLOCK -> R.string.tutorial_block
        Prompt.SURROUND -> when {
            step.point == null -> R.string.tutorial_surround_anywhere
            drag -> R.string.tutorial_surround_drag
            else -> R.string.tutorial_surround
        }
    }
}
