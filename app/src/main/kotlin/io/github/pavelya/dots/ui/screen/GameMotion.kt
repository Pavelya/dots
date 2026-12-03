package io.github.pavelya.dots.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dots.engine.Booster
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.R
import io.github.pavelya.dots.game.BoardMoment
import io.github.pavelya.dots.game.BoosterMoment
import io.github.pavelya.dots.ui.board.BoardGeometry
import io.github.pavelya.dots.ui.motion.Capturing
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.RunningOut
import io.github.pavelya.dots.ui.motion.Timeline
import io.github.pavelya.dots.ui.motion.UndoEffect
import io.github.pavelya.dots.ui.motion.capturing
import io.github.pavelya.dots.ui.motion.onPearl
import io.github.pavelya.dots.ui.motion.rememberChangeTimeline
import io.github.pavelya.dots.ui.motion.writeIn
import io.github.pavelya.dots.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max

/**
 * Where the parts a capture's "+N" flies between sit on the screen: the game screen, the board and
 * each side's tally. Kept up to date by layout; read while drawing.
 */
internal class Spots {
    var screen: LayoutCoordinates? = null
    var board: LayoutCoordinates? = null
    val tally = HashMap<Player, LayoutCoordinates>()
    val tools = HashMap<Booster, LayoutCoordinates>()
}

/**
 * What the tool bar's boosters play (motion.md, "Boosters"): each reports where it sits ([spots]),
 * its count swells by [scale] as it is used or given back, and a booster Undo gives back shows its
 * old count until it lands ([held]).
 */
internal class ToolMotion(val spots: Spots, val scale: (Booster) -> Float, val held: (Booster) -> Boolean)

/** The tool bar's motion, given by the game board to the boosters in its tool bar; null elsewhere. */
internal val LocalToolMotion = staticCompositionLocalOf<ToolMotion?> { null }

/**
 * Over the whole game screen, the booster an Undo gives back (motion.md, Boosters: Undo): its icon
 * flies from where it was used on the board (or the player's dot) to its button in the tool bar.
 */
@Composable
internal fun GivenBackOverlay(used: BoosterMoment?, clock: Timeline, columns: Int, rows: Int, spots: Spots) {
    val undone = used?.undone ?: return
    val booster = undone.givenBack ?: return
    val from = undone.givenBackAt ?: undone.own.firstOrNull() ?: return
    val style = Palette.current
    val size = if (booster == Booster.DOUBLE_DOT) DpSize(30.dp, 16.dp) else DpSize(28.dp, 28.dp)
    Box(
        Modifier.size(size).graphicsLayer {
            val t = clock.now
            val screen = spots.screen
            val board = spots.board
            val tool = spots.tools[booster]
            if (t < UndoEffect.FLIGHT_FROM || t >= UndoEffect.FLIGHT_TO || screen == null || board == null || tool == null ||
                !screen.isAttached || !board.isAttached || !tool.isAttached
            ) {
                scaleX = 0f
                scaleY = 0f
                return@graphicsLayer
            }
            val geometry = BoardGeometry(columns, rows, board.size.width.toFloat(), board.size.height.toFloat())
            val start = screen.localPositionOf(board, geometry.center(from))
            val end = screen.localPositionOf(tool, Offset(tool.size.width / 2f, tool.size.height / 2f))
            val p = UndoEffect.flight(t)
            scaleX = 1f
            scaleY = 1f
            translationX = start.x + (end.x - start.x) * p - this.size.width / 2
            translationY = start.y + (end.y - start.y) * p - this.size.height / 2
        },
    ) {
        BoosterIcon(booster, style.blue, Modifier.fillMaxSize())
    }
}

/**
 * Over the whole game screen, a capture's "+N" (motion.md, "Capture" and "Big capture"): it grows
 * in over the area in the captor's ink, then flies along a curve to the captor's tally, shrinking
 * to 55%. A big capture's +N is bigger and below the area, with the dots counted in words under it
 * ("Six at once!"), which stay a little longer and shrink away.
 *
 * A capture that takes a dot on a pearl (motion.md, "Capture on a pearl") grows its +N in beside
 * the area instead, with "A pearl counts double!" under it, where the two cover no dot, rock or
 * pearl ([besideTheArea]); the words stay by the area while the +N flies and fade out as the points
 * land. A big capture keeps "Six at once!" and has no pearl words. With animations removed the
 * words show with the end state for [Capturing.PEARL_WORDS_HELD] ms, then go.
 */
@Composable
internal fun CaptureOverlay(moment: BoardMoment?, clock: Timeline, state: GameState, spots: Spots, style: Palette) {
    val timing = moment?.capturing ?: return
    val first = moment.captures.first()
    val ink = style.ink(first.by)
    val measurer = rememberTextMeasurer()
    val plusStyle = if (timing.big) NoteText.score.copy(fontSize = 40.sp, color = ink) else NoteText.score.copy(color = ink)
    val wordsStyle = NoteText.display.copy(fontSize = NoteText.headline.fontSize, lineHeight = NoteText.headline.lineHeight, color = ink)
    val words = if (timing.big) bigCaptureWords(moment.captured) else null
    val pearl = if (moment.onPearl && !timing.big) stringResource(R.string.capture_pearl_words) else null
    // Both lines 28 sp high, as on the canvas frame, so the pair takes no more room than it shows.
    val pearlStyle = HAND.copy(color = ink, lineHeight = PEARL_LINE)
    val pearlPlusStyle = plusStyle.copy(lineHeight = PEARL_LINE)
    val reduce = LocalReduceMotion.current
    // With animations removed the clock is at its end at once: the pearl words are held for a while.
    var held by remember(moment.id) { mutableStateOf(reduce && pearl != null) }
    if (held) {
        LaunchedEffect(moment.id) {
            delay(Capturing.PEARL_WORDS_HELD.toLong())
            held = false
        }
    }
    val spot = remember(moment.id, state) { PearlSpot() }
    val plus = "+${moment.points}"
    Canvas(Modifier.fillMaxSize()) {
        val t = clock.now
        val playing = t >= timing.plusIn && t < timing.length
        if (!playing && !held) return@Canvas
        val screen = spots.screen ?: return@Canvas
        val board = spots.board ?: return@Canvas
        if (!screen.isAttached || !board.isAttached) return@Canvas
        val geometry = BoardGeometry(state.width, state.height, board.size.width.toFloat(), board.size.height.toFloat())
        val ring = first.ring.map(geometry::center)
        val cx = ring.sumOf { it.x.toDouble() }.toFloat() / ring.size
        val cy = ring.sumOf { it.y.toDouble() }.toFloat() / ring.size
        val bottom = ring.maxOf { it.y }
        // A big capture's +N sits below the area, to the lower right, clear of the words under it.
        val right = ring.maxOf { it.x }
        var plusOnBoard = if (timing.big) Offset((cx + right) / 2 + geometry.spacing, bottom + geometry.spacing * 0.6f) else Offset(cx, cy)
        var pearlAt: Offset? = null
        if (pearl != null) {
            // The +N and the words under it, as one block beside the area; turned -4°, so it reaches a little further.
            val plusLayout = measurer.measure(plus, pearlPlusStyle)
            val wordsLayout = measurer.measure(pearl, pearlStyle)
            val block = Size(
                max(plusLayout.size.width, wordsLayout.size.width) + 2 * PEARL_REACH_X.toPx(),
                plusLayout.size.height + wordsLayout.size.height + 2 * PEARL_REACH_Y.toPx(),
            )
            val centre = spot.at(geometry, block) { besideTheArea(state, moment.captures.map { it.ring }, geometry, block) }
            val top = centre.y - (plusLayout.size.height + wordsLayout.size.height) / 2f
            plusOnBoard = Offset(centre.x, top + plusLayout.size.height / 2f)
            pearlAt = screen.localPositionOf(board, Offset(centre.x, top + plusLayout.size.height + wordsLayout.size.height / 2f))
        }
        val anchor = screen.localPositionOf(board, plusOnBoard)
        if (!playing) {
            // Animations removed: the words alone, with the end state.
            pearlAt?.let { at -> rotate(PEARL_TURN, at) { drawCentred(measurer, pearl!!, pearlStyle, at, 1f) } }
            return@Canvas
        }
        val tally = spots.tally[first.by]?.takeIf { it.isAttached }
        val target = tally?.let { screen.localPositionOf(it, Offset(it.size.width / 2f, it.size.height / 2f)) } ?: anchor
        if (t < timing.plusLands) {
            val fly = timing.plusFlight(t)
            val control = Offset((anchor.x + target.x) / 2 + 40.dp.toPx(), minOf(anchor.y, target.y) - 24.dp.toPx())
            val at = quadratic(anchor, control, target, fly)
            drawCentred(measurer, plus, if (pearl != null) pearlPlusStyle else plusStyle, at, timing.plusGrow(t) * (1f - 0.45f * fly))
        }
        if (words != null) {
            val size = timing.words(t)
            if (size > 0f) {
                val under = Offset(anchor.x, anchor.y + 34.dp.toPx())
                rotate(-6f, under) { drawCentred(measurer, words, wordsStyle, under, size) }
            }
        }
        pearlAt?.let { at ->
            rotate(PEARL_TURN, at) { drawCentred(measurer, pearl!!, pearlStyle, at, timing.pearlWords(t), timing.pearlWordsInk(t)) }
        }
    }
}

/** The pearl words are turned a little, as the canvas frame draws them. */
private const val PEARL_TURN = -4f

/** The height of each line of the +N and the pearl words. */
private val PEARL_LINE = 28.sp

/** How far past its box the turned block of +N and pearl words reaches, each side. */
private val PEARL_REACH_X = 2.dp
private val PEARL_REACH_Y = 6.dp

/** Where the pearl words went for one moment: worked out once for a board size and block size. */
private class PearlSpot {
    private var key: List<Float>? = null
    private var spot = Offset.Zero

    fun at(geometry: BoardGeometry, block: Size, find: () -> Offset): Offset {
        val now = listOf(geometry.width, geometry.height, block.width, block.height)
        if (now != key) {
            spot = find()
            key = now
        }
        return spot
    }
}

/**
 * Where a capture on a pearl puts its +N with the words under it (rocks-and-pearls.md, "The
 * capture says why"): the centre, in the board's pixels, of a [block] of that size beside the
 * captured areas, whose [rings] are given. The block stays across the board, reaching at most a
 * quarter of the spacing past its top or bottom, covers no part of an area, so the swelling pearl
 * shows, and covers no dot, rock or pearl (nothing within [PEARL_CLEAR] of the spacing from such a
 * point). Of the places on a lattice of a quarter of the spacing, it takes the one nearest the
 * areas, then nearest their middle; where none is clear, each point covered counts as 4 spacings
 * further, so a crowded board still gets a place near the area.
 */
internal fun besideTheArea(state: GameState, rings: List<List<Pos>>, geometry: BoardGeometry, block: Size): Offset {
    val polygons = rings.filter { it.isNotEmpty() }.map { ring -> ring.map(geometry::center) }
    val corners = polygons.flatten()
    val middle = if (corners.isEmpty()) {
        Offset(geometry.width / 2, geometry.height / 2)
    } else {
        Offset(corners.sumOf { it.x.toDouble() }.toFloat() / corners.size, corners.sumOf { it.y.toDouble() }.toFloat() / corners.size)
    }
    val marks = ArrayList<Offset>()
    for (y in 0 until state.height) for (x in 0 until state.width) {
        val taken = state.ownerAt(x, y) != null || (state.isBlocked(x, y) && !state.isHole(x, y)) || (state.isBonus(x, y) && !state.isHole(x, y))
        if (taken) marks += geometry.center(x, y)
    }
    val clear = PEARL_CLEAR * geometry.spacing
    val step = geometry.spacing / 4
    val halfW = block.width / 2
    val halfH = block.height / 2
    val slack = geometry.spacing / 4
    if (2 * halfW > geometry.width || 2 * halfH > geometry.height + 2 * slack) return middle
    var best = middle
    var bestCost = Float.MAX_VALUE
    var x = halfW
    while (x <= geometry.width - halfW + 0.01f) {
        var y = halfH - slack
        while (y <= geometry.height - halfH + slack + 0.01f) {
            val box = Rect(x - halfW, y - halfH, x + halfW, y + halfH)
            val covered = marks.count { box.distanceTo(it) < clear }
            val overArea = polygons.any { it.overlaps(box, step / 2) }
            val gap = corners.minOfOrNull { box.distanceTo(it) } ?: 0f
            val near = hypot(x - middle.x, y - middle.y)
            // Never over an area; each point covered as bad as 4 spacings further; then the gap, then the middle.
            val cost = (if (overArea) 1e9f else 0f) + covered * 4 * geometry.spacing + gap + near / 1_000f
            if (cost < bestCost) {
                bestCost = cost
                best = Offset(x, y)
            }
            y += step
        }
        x += step
    }
    return best
}

/** How far a block of words keeps from a dot, rock or pearl's point, as a share of the spacing. */
internal const val PEARL_CLEAR = 0.5f

/** The distance from [point] to this rectangle: 0 inside it. */
private fun Rect.distanceTo(point: Offset): Float {
    val dx = max(max(left - point.x, 0f), point.x - right)
    val dy = max(max(top - point.y, 0f), point.y - bottom)
    return hypot(dx, dy)
}

/** Whether this polygon and [box] overlap: a corner or the middle of the box inside it, or an edge through the box (checked every [step]). */
private fun List<Offset>.overlaps(box: Rect, step: Float): Boolean {
    val probes = listOf(box.topLeft, box.topRight, box.bottomLeft, box.bottomRight, box.center)
    if (probes.any { contains(it) }) return true
    for (i in indices) {
        val a = this[i]
        val b = this[(i + 1) % size]
        val n = max(1, ceil(hypot(b.x - a.x, b.y - a.y) / step).toInt())
        for (k in 0..n) {
            val p = Offset(a.x + (b.x - a.x) * k / n, a.y + (b.y - a.y) * k / n)
            if (box.contains(p)) return true
        }
    }
    return false
}

/** Whether [p] lies inside this polygon (even-odd rule). */
private fun List<Offset>.contains(p: Offset): Boolean {
    var odd = false
    for (i in indices) {
        val a = this[i]
        val b = this[(i + 1) % size]
        if ((a.y > p.y) != (b.y > p.y) && p.x < a.x + (p.y - a.y) * (b.x - a.x) / (b.y - a.y)) odd = !odd
    }
    return odd
}

private fun quadratic(a: Offset, c: Offset, b: Offset, p: Float): Offset {
    val q = 1 - p
    return Offset(q * q * a.x + 2 * q * p * c.x + p * p * b.x, q * q * a.y + 2 * q * p * c.y + p * p * b.y)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCentred(measurer: TextMeasurer, text: String, style: TextStyle, at: Offset, size: Float, ink: Float = 1f) {
    if (size <= 0f || ink <= 0f) return
    val layout = measurer.measure(text, style)
    scale(size, size, pivot = at) {
        val topLeft = Offset(at.x - layout.size.width / 2f, at.y - layout.size.height / 2f)
        if (ink >= 1f) drawText(layout, topLeft = topLeft) else drawText(layout, topLeft = topLeft, alpha = ink)
    }
}

/** A big capture's count in words: "Six at once!". Handwriting is never used for figures. */
@Composable
private fun bigCaptureWords(dots: Int): String {
    val words = stringArrayResource(R.array.big_capture_words)
    return words.getOrNull(dots - Capturing.BIG) ?: stringResource(R.string.big_capture_many)
}

/**
 * The dots the player below the board has left: a big number and a label. From 5 left (motion.md,
 * "Dots running out") the number turns Highlighter, and a row of small pieces in the side's shape
 * and ink shows the last dots: it writes in when the count reaches 5, and with each dot after that
 * the number swells and the last small piece shrinks away. At 1 left, "Last dot!" writes in in
 * place of the number. TalkBack reads the count.
 */
@Composable
internal fun DotsLeft(left: Int, player: Player, style: Palette) {
    val description = pluralStringResource(R.plurals.game_dots_left, left, left)
    val low = left in 1..RunningOut.LOW
    val clock = rememberChangeTimeline(left, RunningOut.LENGTH) { old, new -> new < old && new in 1..RunningOut.LOW }
    val reduce = LocalReduceMotion.current
    val shrinking by remember(clock) { derivedStateOf { clock.now < RunningOut.PIECE } }
    val ink by animateColorAsState(if (low) style.highlighter else style.pencil, if (reduce) snap() else tween(RunningOut.COLOUR.toInt()), label = "dots left")
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
    ) {
        if (low) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                // The row writes in when the count reaches 5; after that the piece just used shrinks away.
                val shown = if (left < RunningOut.LOW && shrinking) left + 1 else left
                for (i in 0 until shown) {
                    Piece(
                        player,
                        style,
                        Modifier.size(8.dp).graphicsLayer {
                            val size = when {
                                i == left -> RunningOut.pieceOut(clock.now)
                                left == RunningOut.LOW -> RunningOut.pieceIn(clock.now, i)
                                else -> 1f
                            }
                            scaleX = size
                            scaleY = size
                        },
                    )
                }
            }
        }
        if (left == 1) {
            Text(
                stringResource(R.string.game_last_dot),
                style = HAND,
                color = style.highlighter,
                modifier = Modifier.writeIn { RunningOut.lastDot(clock.now) },
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    left.toString(),
                    style = NoteText.score,
                    color = ink,
                    modifier = Modifier.alignByBaseline().graphicsLayer {
                        val size = if (left < RunningOut.LOW) RunningOut.numberScale(clock.now) else 1f
                        scaleX = size
                        scaleY = size
                    },
                )
                Text(
                    pluralStringResource(R.plurals.game_dots_left_label, left),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = style.graphite,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
    }
}

/**
 * The computer's dots left, at the right end of its line in a level (game-screens.md, "The
 * computer's dots left"): quieter than the player's [DotsLeft], the number in 18 sp extra bold and
 * "dots left" in 12 sp, both Graphite. It never turns Highlighter, has no row of small pieces and
 * never says "Last dot!": only the player acts on their own count. Its number just changes as each
 * of the computer's turns begins. Beside the photo and in the top row it is [short]: "18 left".
 * TalkBack reads it with the computer's line, so it has no description of its own.
 */
@Composable
internal fun ComputerDotsLeft(left: Int, short: Boolean, style: Palette, modifier: Modifier = Modifier) {
    val label = if (short) stringResource(R.string.game_dots_left_short) else pluralStringResource(R.plurals.game_dots_left_label, left)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.clearAndSetSemantics {}) {
        Text(
            left.toString(),
            style = NoteText.score.copy(fontSize = 18.sp, lineHeight = 24.sp),
            color = style.graphite,
            maxLines = 1,
            modifier = Modifier.alignByBaseline(),
        )
        Text(label, style = NoteText.small, color = style.graphite, maxLines = 1, modifier = Modifier.alignByBaseline())
    }
}
