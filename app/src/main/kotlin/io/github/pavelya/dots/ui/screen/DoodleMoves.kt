package io.github.pavelya.dots.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.pavelya.dots.ui.motion.DoodleMove
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * A picture on the map that moves: a doodle, or a world's start. [key] names it for the whole
 * visit. Its box is [width] by [height], its middle [x] of its row's width across, its top [top]
 * below the row's top; it may reach down past the row.
 */
@Immutable
internal class Spot(val key: Any, val move: DoodleMove, val x: Float, val top: Dp, val width: Dp, val height: Dp) {
    /** Its box in its row, [rowWidth] px wide; at least [least] each way round its middle. */
    fun box(rowWidth: Int, density: Density, least: Dp = 0.dp): Rect = with(density) {
        val w = maxOf(width, least).toPx()
        val h = maxOf(height, least).toPx()
        val middle = Offset(rowWidth * x, (top + height / 2).toPx())
        Rect(middle.x - w / 2, middle.y - h / 2, middle.x + w / 2, middle.y + h / 2)
    }
}

/**
 * The doodles' moves on the map (motion.md, "A map that comes alive"; V-34). A tap on a doodle
 * plays its move; a light doodle also plays it once per visit, the first time all of it comes into
 * view, unless it was on the screen when the map showed. At most [AT_ONCE] move on their own: one
 * that would be the next is skipped, not queued. A tap during a move does nothing. With animations
 * removed ([still]) nothing moves.
 *
 * Only drawing reads where a move stands ([time]), so the map's rows never recompose while one
 * plays, and nothing draws once the moves end. The rows tell this holder where their pictures are
 * ([place]); it keeps no state of its own that composition reads.
 */
@Stable
class DoodleMoves internal constructor(private val scope: CoroutineScope) {
    private val playing = mutableStateMapOf<Any, Animatable<Float, AnimationVector1D>>()
    private val alone = HashSet<Any>()
    private val seen = HashSet<Any>()
    private val rows = HashMap<String, Placed>()
    private var path: LayoutCoordinates? = null
    private var settled = false

    /** With animations removed, nothing moves. */
    internal var still = false

    /** How many pictures are moving now. */
    val moving: Int get() = playing.size

    /** How many of them move on their own, not under a tap. */
    val onTheirOwn: Int get() = alone.size

    /** The pictures that have moved on their own in this visit, in the order they woke. */
    val woken: List<Any> get() = wokeInOrder
    private val wokeInOrder = ArrayList<Any>()

    /** How many light pictures came into view while [AT_ONCE] others moved, and stayed still. */
    var skipped = 0
        private set

    /** The time into [key]'s move, in ms; -1 while it is still. Read it only while drawing. */
    internal fun time(key: Any): Float = playing[key]?.value ?: -1f

    /** The map's path, which takes the taps; the rows' places are read against it. */
    internal fun onPath(coordinates: LayoutCoordinates) {
        path = coordinates
    }

    /** A row [key] is placed at [coordinates] with its moving pictures, [spots]. */
    internal fun place(key: String, coordinates: LayoutCoordinates, spots: List<Spot>) {
        val now = rows[key]
        if (now == null || now.coordinates !== coordinates || now.spots !== spots) rows[key] = Placed(coordinates, spots)
    }

    /** The row [key] has left the screen. */
    internal fun leave(key: String) {
        rows.remove(key)
    }

    /**
     * The path has been laid out again: each light picture that is now in view in full, between
     * [top] px (the foot of the header) and the foot of the screen, for the first time in this
     * visit, moves on its own. The first look only notes what is in view as the map shows; while
     * the map is [busy] (an unlock), pictures are noted and stay still.
     */
    internal fun look(top: Float, busy: Boolean, density: Density) {
        val path = path?.takeIf { it.isAttached } ?: return
        val bottom = path.size.height.toFloat()
        for ((coordinates, spots) in rows.values) {
            if (!coordinates.isAttached) continue
            for (spot in spots) {
                if (spot.key in seen) continue
                val box = spot.box(coordinates.size.width, density)
                val from = path.localPositionOf(coordinates, box.topLeft).y
                val to = path.localPositionOf(coordinates, box.bottomLeft).y
                if (from < top || to > bottom) continue
                seen += spot.key
                when {
                    !settled || busy || still || !spot.move.wakes || spot.key in playing -> Unit
                    alone.size >= AT_ONCE -> skipped++
                    else -> play(spot, own = true)
                }
            }
        }
        settled = true
    }

    /**
     * A tap at [at] on the path, below [top] px (the header hides what is above): the picture under
     * it plays its move, unless it is moving. Each picture takes taps on its box grown to at least
     * [TAP_SIZE]; the stops and the chest take their taps first, so a stop always wins.
     */
    internal fun tap(at: Offset, top: Float, density: Density) {
        if (still || at.y < top) return
        val path = path?.takeIf { it.isAttached } ?: return
        var hit: Spot? = null
        var nearest = Float.MAX_VALUE
        for ((coordinates, spots) in rows.values) {
            if (!coordinates.isAttached) continue
            val local = coordinates.localPositionOf(path, at)
            for (spot in spots) {
                val box = spot.box(coordinates.size.width, density, TAP_SIZE)
                if (!box.contains(local)) continue
                val far = (box.center - local).getDistanceSquared()
                if (far < nearest) {
                    nearest = far
                    hit = spot
                }
            }
        }
        hit?.takeIf { it.key !in playing }?.let { play(it, own = false) }
    }

    /** Where the picture [key] is on the path, grown to [least] each way; null while it is off the screen. */
    internal fun boxOf(key: Any, density: Density, least: Dp = 0.dp): Rect? {
        val path = path?.takeIf { it.isAttached } ?: return null
        for ((coordinates, spots) in rows.values) {
            if (!coordinates.isAttached) continue
            val spot = spots.firstOrNull { it.key == key } ?: continue
            val box = spot.box(coordinates.size.width, density, least)
            return Rect(path.localPositionOf(coordinates, box.topLeft), path.localPositionOf(coordinates, box.bottomRight))
        }
        return null
    }

    /** The pictures of the rows on the screen now, with their moves. */
    internal fun onScreen(): List<Pair<Any, DoodleMove>> =
        rows.values.filter { it.coordinates.isAttached }.flatMap { placed -> placed.spots.map { it.key to it.move } }

    private fun play(spot: Spot, own: Boolean) {
        val clock = Animatable(0f)
        playing[spot.key] = clock
        if (own) {
            alone += spot.key
            wokeInOrder += spot.key
        }
        scope.launch {
            try {
                clock.animateTo(spot.move.length, tween(spot.move.length.toInt(), easing = LinearEasing))
            } finally {
                playing.remove(spot.key)
                alone.remove(spot.key)
            }
        }
    }

    private data class Placed(val coordinates: LayoutCoordinates, val spots: List<Spot>)

    companion object {
        /** At most this many pictures move on their own at once (motion.md, "Budgets"). */
        const val AT_ONCE = 2

        /** A picture takes taps on its box grown to at least this each way. */
        val TAP_SIZE = 32.dp
    }
}

/** The doodles' moves, kept while the map is on the screen: one visit. */
@Composable
fun rememberDoodleMoves(): DoodleMoves {
    val scope = rememberCoroutineScope()
    return remember { DoodleMoves(scope) }
}

/**
 * Told each time one of the map's rows with pictures composes. Tests count them: a move must only
 * draw, never compose a row again (motion.md, "Budgets", "Draw only").
 */
internal val LocalRowComposed = staticCompositionLocalOf<() -> Unit> { {} }
