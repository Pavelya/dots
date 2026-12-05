package io.github.pavelya.dots.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import io.github.pavelya.dots.ui.motion.ArrivalCalls
import io.github.pavelya.dots.ui.motion.MapNudge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The map shows after the app opens or after a level not passed: it calls for attention
 * (motion.md, "The calls on arrival"). Today's [puzzle] lifts when it is the first time the map
 * shows on a day whose puzzle is not played.
 */
class MapArrival(val puzzle: Boolean)

/**
 * The map's calls for attention (motion.md, "A map that comes alive"): the calls on arrival, one
 * after another, and the nudge when the map sits still. Only drawing reads where they stand, so
 * the map's rows never recompose while they play. A touch ends the calls at once ([touched]).
 */
@Stable
class MapCalls internal constructor(private val scope: CoroutineScope) {
    /** The calls of this visit, once the map has shown; null before, or when none were made. */
    var arrival: ArrivalCalls? by mutableStateOf(null)
        private set

    /** The ready chest's row on the path, which rattles; set with [arrival], which is read first. */
    private var chestRow: String? = null

    private val arriving = Animatable(0f)
    private val nudging = Animatable(MapNudge.LENGTH)

    /** How many times the next level has been circled again since the map showed, after its calls. */
    var nudges by mutableIntStateOf(0)
        private set

    /** How many touches the map has had; each starts the count to the nudge again. */
    internal var touches by mutableIntStateOf(0)
        private set

    /** True while the calls on arrival play. */
    val calling: Boolean get() = arrival.let { it != null && arriving.value < it.length }

    /**
     * Plays [calls]: the next level's, when it is in view, and the ready chest's in the row [chest].
     * With animations removed ([still]) they are over at once.
     */
    internal fun arrive(calls: ArrivalCalls, chest: String?, still: Boolean) {
        chestRow = chest
        arrival = calls
        scope.launch {
            arriving.snapTo(if (still) calls.length else 0f)
            arriving.animateTo(calls.length, tween(calls.length.toInt(), easing = LinearEasing))
        }
    }

    /** The next level is circled again. */
    internal fun nudge() {
        nudges++
        scope.launch {
            nudging.snapTo(0f)
            nudging.animateTo(MapNudge.LENGTH, tween(MapNudge.LENGTH.toInt(), easing = LinearEasing))
        }
    }

    /** A touch anywhere on the map: the calls end at once, and the count to the nudge starts again. */
    internal fun touched() {
        touches++
        arrival?.let { calls -> if (calling) scope.launch { arriving.snapTo(calls.length) } }
    }

    /** The time into the next level's circling, in ms: past [MapNudge.LENGTH] while it is not being circled. */
    internal fun circling(): Float {
        val call = arrival?.nextAt?.let { arriving.value - it }
        return if (call != null && call >= 0f && call < MapNudge.LENGTH) call else nudging.value
    }

    /** The time into the rattle of the ready chest in [row], in ms; outside it, the chest is still. */
    internal fun rattling(row: String): Float {
        val start = arrival?.chestAt ?: return -1f
        return if (row == chestRow) arriving.value - start else -1f
    }

    /** The time into Today's puzzle lifting, in ms; outside it, the note is still. */
    internal fun lifting(): Float = arrival?.puzzleAt?.let { arriving.value - it } ?: -1f
}

/** The map's calls for attention, kept while the map is on the screen. */
@Composable
fun rememberMapCalls(): MapCalls {
    val scope = rememberCoroutineScope()
    return remember { MapCalls(scope) }
}

/** Tells [calls] of every finger that goes down on this part of the screen, before anything under it takes it. */
internal fun Modifier.touches(calls: MapCalls): Modifier = pointerInput(calls) {
    awaitPointerEventScope {
        while (true) {
            if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) calls.touched()
        }
    }
}
