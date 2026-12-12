package io.github.pavelya.dots.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Where a note or card over the map or the board stands (motion.md, "Level opening, notes and
 * cards"). While [open] it comes up from below in [NoteSlide.IN] ms; once closed it goes down in
 * [NoteSlide.OUT] ms, and then it is [gone]. A note closed while still coming up goes down from
 * where it got to, and one opened again while leaving comes up from there. With animations
 * removed it is in place, or gone, at once. Other [times], such as the level note's [NoteGrow],
 * come and go at their own pace.
 */
@Stable
class NoteMotion internal constructor(open: Boolean, still: Boolean, private val times: NoteTimes = NoteSlide) {
    /** Milliseconds since the note was last opened or closed. */
    private val clock = Animatable(if (still || !open) end(open) else 0f)

    /** Milliseconds since the note was last opened or closed. */
    val now: Float get() = clock.value

    /** Whether the note is meant to be up. */
    var open by mutableStateOf(open)
        private set

    /** How far up the note was when it was last opened or closed. */
    private var from by mutableFloatStateOf(if (open) 0f else 1f)

    /** How far up the note is, from 0 (below the screen, the background clear) to 1 (in place, the background dimmed). */
    val up: Float
        get() = if (open) from + (1f - from) * times.coming(clock.value) else from * times.leaving(clock.value)

    /** True once a closed note has gone down; it is then no longer drawn. */
    val gone: Boolean by derivedStateOf { !this.open && clock.value >= times.outMillis }

    internal suspend fun go(open: Boolean, still: Boolean) {
        if (open != this.open) {
            from = up
            this.open = open
            clock.snapTo(0f)
        }
        val end = end(open)
        if (still) {
            clock.snapTo(end)
        } else if (clock.value < end) {
            clock.animateTo(end, tween((end - clock.value).toInt(), easing = LinearEasing))
        }
    }

    private fun end(open: Boolean): Float = if (open) times.inMillis else times.outMillis
}

/**
 * The motion of a note that is up while [open]. A note opened with the screen (a note in its own
 * window, Pause after Rules) comes up as it first shows.
 */
@Composable
fun rememberNoteMotion(open: Boolean = true, times: NoteTimes = NoteSlide): NoteMotion {
    val still = LocalReduceMotion.current
    val motion = remember { NoteMotion(open, still, times) }
    LaunchedEffect(open, still) { motion.go(open, still) }
    return motion
}

/**
 * The motion between two states of one note, such as 1 vs 1's two steps ([VsStep]): it stands at
 * rest where [open] puts it when first shown, also when the screen is recreated, and moves with
 * [times] at each change. A new [key] starts it again at rest.
 */
@Composable
fun rememberStepMotion(open: Boolean, times: NoteTimes, key: Any? = null): NoteMotion {
    val still = LocalReduceMotion.current
    val motion = remember(key) { NoteMotion(open, still = true, times) }
    LaunchedEffect(motion, open, still) { motion.go(open, still) }
    return motion
}

/**
 * Slides this note below the bottom of the screen as [up] goes from 1 to 0. Put it on the part
 * that sits on the screen's bottom edge, before its padding, so that the whole note, its shadow
 * and its slant go out of sight.
 */
fun Modifier.slideUp(up: () -> Float): Modifier = graphicsLayer {
    val p = up()
    translationY = if (p >= 1f) 0f else (1f - p) * size.height
}

/** The background behind a note, dimmed by [scrim] as far as the note is [up]. */
fun Modifier.dim(scrim: Color, up: () -> Float): Modifier = drawBehind { drawRect(scrim, alpha = up()) }

/**
 * How far a note that hands over to another one still dims the background, [t] ms after the
 * handover began (motion.md, "A lock note's button"). The other note dims the same background by a
 * [scrim] of this opacity as it comes up ([NoteSlide]); together they keep it dimmed as by one
 * note, and once the other is up this one dims nothing.
 */
fun handingOver(t: Float, scrim: Float): Float {
    val other = scrim * NoteSlide.coming(t)
    if (scrim <= 0f || other >= scrim) return 0f
    return (1f - (1f - scrim) / (1f - other)) / scrim
}
