package io.github.pavelya.dots.ui.screen

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.pavelya.dots.R
import io.github.pavelya.dots.audio.LocalAudio
import io.github.pavelya.dots.audio.Sounding
import io.github.pavelya.dots.ui.board.BoardStyle
import io.github.pavelya.dots.ui.board.TitleCapture
import io.github.pavelya.dots.ui.board.drawTitleCapture
import io.github.pavelya.dots.ui.motion.Cues
import io.github.pavelya.dots.ui.motion.Ease
import io.github.pavelya.dots.ui.motion.FirstStart
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.writeIn
import io.github.pavelya.dots.ui.theme.GameTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The title page of the very first start (docs/design/first-start.md), between the loading screen and
 * Level 1: the loading screen gives way to a page of squares, one capture plays on it, and the goal
 * writes in under the name. It asks for nothing. [onOver] runs once: when the page has sat its time,
 * or, with skipped true, at a tap anywhere, which also stops its sounds. [outside] is the part of the
 * window around this screen, as for [LoadingScreen].
 *
 * A phone turned meanwhile draws the page again, and it plays on from where it was.
 */
@Composable
fun TitlePage(onOver: (skipped: Boolean) -> Unit, outside: WindowInsets = WindowInsets(0)) {
    val still = LocalReduceMotion.current
    val context = LocalContext.current
    val stays = remember(still) { FirstStart.stays(still, talkBackOn(context)) }
    val audio = LocalAudio.current
    val over by rememberUpdatedState(onOver)
    val clock = rememberSaveable(saver = ClockSaver) { Animatable(0f) }
    var skipped by remember { mutableStateOf(false) }
    val sounding = remember { ArrayList<Sounding>() }
    LaunchedEffect(skipped) {
        if (skipped) {
            sounding.forEach(Sounding::fadeOut)
        } else if (still) {
            delay(stays.toLong())
        } else {
            val from = clock.value
            launch {
                var t = from
                for (cue in Cues.firstStart(still = false).filter { it.at >= from }) {
                    delay((cue.at - t).toLong())
                    t = cue.at
                    sounding += audio.play(cue.effect, cue.rate, share = cue.share)
                }
            }
            clock.animateTo(stays, tween((stays - from).roundToInt(), easing = Ease.LINEAR))
        }
        over(skipped)
    }

    val words = stringResource(R.string.title_spoken)
    val skip = stringResource(R.string.title_skip)
    TitlePicture(
        time = { if (still) FirstStart.SITS else clock.value },
        outside = outside,
        modifier = Modifier
            .clearAndSetSemantics {
                contentDescription = words
                liveRegion = LiveRegionMode.Polite
                onClick(label = skip) {
                    skipped = true
                    true
                }
            }
            .pointerInput(Unit) { detectTapGestures { skipped = true } },
    )
}

/**
 * The finished title page over Level 1, which fades in under it (motion.md, 3500 to 3800 ms). The
 * board has no touch until the page has gone: a tap shows Level 1 at once and is not a move.
 */
@Composable
fun TitleLeaving(onGone: () -> Unit, outside: WindowInsets = WindowInsets(0)) {
    val left = remember { Animatable(1f) }
    val gone by rememberUpdatedState(onGone)
    LaunchedEffect(Unit) {
        left.animateTo(0f, tween((FirstStart.LEVEL - FirstStart.SITS).roundToInt(), easing = Ease.LINEAR))
        gone()
    }
    TitlePicture(
        time = { FirstStart.SITS },
        outside = outside,
        modifier = Modifier
            .graphicsLayer { alpha = left.value }
            .clearAndSetSemantics { testTag = TITLE_LEAVING_TAG }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown().consume()
                    gone()
                }
            },
    )
}

/** The title page while Level 1 fades in under it; TalkBack doesn't read it. */
const val TITLE_LEAVING_TAG = "title-leaving"

/** Keeps how far the page has played while the phone turns. */
private val ClockSaver = Saver<Animatable<Float, AnimationVector1D>, Float>(save = { it.value }, restore = { Animatable(it) })

/** Whether TalkBack, or another reader that explores by touch, is on. */
private fun talkBackOn(context: Context): Boolean =
    context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true

/** The squares and the name's size, in dp and sp: on a tall window, and on one under [TALL] dp high. */
private val SQUARE = 52.dp
private val SQUARE_SHORT = 40.dp
private const val NAME_SP = 76f
private const val NAME_SHORT_SP = 64f
private val TALL = 640.dp

/** A phone held sideways: a window this low and this wide has the picture on the left and the words right of it. */
private val SIDEWAYS_HEIGHT = 480.dp
private val SIDEWAYS_WIDTH = 560.dp

/** From one row of the line to the next. */
private const val ROW_SP = 34f

/** What stays free at each side of the words, and under them. */
private val SIDE = 16.dp
private val FOOT = 8.dp

/**
 * The title page [time] ms after the loading screen left; read only while drawing. At 0 it is the
 * loading screen as it leaves, so one takes over from the other without a jump: the name keeps its
 * place in the middle and only grows. Words in large text shrink until they fit the page.
 */
@Composable
internal fun TitlePicture(time: () -> Float, modifier: Modifier = Modifier, outside: WindowInsets = WindowInsets(0)) {
    // Always Notebook's look: a new player has no other theme.
    val board = BoardStyle.of(GameTheme.NOTEBOOK, GameTheme.isDark)
    val rows = listOf(stringResource(R.string.title_line_1), stringResource(R.string.title_line_2))
    Layout(
        content = {
            Canvas(Modifier) { drawTitleCapture(time(), board) }
            // Over the squares, so they show only as it fades.
            LoadingIcon(ring = { 1f }, lastDot = { 1f }, Modifier.graphicsLayer { alpha = 1f - FirstStart.leave(time()) })
            LoadingName()
            rows.forEachIndexed { i, row ->
                Text(
                    row,
                    style = NoteText.headline.copy(lineHeight = TextUnit.Unspecified),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    softWrap = false,
                    maxLines = 1,
                    modifier = Modifier.writeIn { rowWritten(rows, i, FirstStart.line(time())) },
                )
            }
        },
        modifier = modifier.fillMaxSize().background(colorResource(R.color.paper)),
    ) { drawn, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val windowWidth = (width + outside.getLeft(this, layoutDirection) + outside.getRight(this, layoutDirection)).toDp()
        val windowHeight = (height + outside.getTop(this) + outside.getBottom(this)).toDp()
        val middle = windowMiddle(width, height, outside)
        val sideways = windowHeight < SIDEWAYS_HEIGHT && windowWidth >= SIDEWAYS_WIDTH
        val square = (if (windowHeight < TALL) SQUARE_SHORT else SQUARE).toPx()

        val page = drawn[0].measure((TitleCapture.POINTS * square).roundToInt().let { Constraints.fixed(it, it) })
        val icon = drawn[1].measure(Constraints())
        val name = drawn[2].measure(Constraints(maxWidth = width))
        val line = drawn.drop(3).map { it.measure(Constraints()) }

        // The words, no wider than the page has room for.
        val nameX = middle.x + if (sideways) 130.dp.toPx() else 0f
        val room = 2 * min(nameX, width - nameX) - 2 * SIDE.toPx()
        val grown = min((if (windowHeight < TALL) NAME_SHORT_SP else NAME_SP) / LOADING_NAME_SP, room / name.width)
        val half = grown * name.height / 2
        val row = ROW_SP.sp.toPx()
        val fitAcross = min(1f, room / line.maxOf { it.width })
        val foot = height - FOOT.toPx()

        // The name's middle: where the loading screen has it, and where the title has it, higher only if the line needs it.
        val nameTop = middle.y + nameDrop()
        val from = nameTop + name.height / 2f
        val under = if (sideways) max(54.dp.toPx(), half + 6.dp.toPx()) else max(58.dp.toPx(), half + 10.dp.toPx())
        val nameY = if (sideways) middle.y - 42.dp.toPx() else min(from, foot - row * fitAcross * line.size - under)

        val pageX = middle.x - if (sideways) 150.dp.toPx() else 0f
        val pageY = if (sideways) middle.y.toFloat() else nameY - max(48.dp.toPx(), half) - page.height / 2f

        val top = nameY + under
        val fit = min(fitAcross, (foot - top) / (row * line.size)).coerceAtLeast(0f)

        layout(width, height) {
            page.place((pageX - page.width / 2f).roundToInt(), (pageY - page.height / 2f).roundToInt())
            icon.place(middle.x - icon.width / 2, middle.y - icon.height / 2)
            name.placeWithLayer(middle.x - name.width / 2, nameTop) {
                val p = FirstStart.leave(time())
                val scale = 1f + (grown - 1f) * p
                scaleX = scale
                scaleY = scale
                translationX = (nameX - middle.x) * p
                translationY = (nameY - from) * p
            }
            line.forEachIndexed { i, words ->
                val y = top + row * fit * (i + 0.5f)
                words.placeWithLayer((nameX - words.width / 2f).roundToInt(), (y - words.height / 2f).roundToInt()) {
                    scaleX = fit
                    scaleY = fit
                }
            }
        }
    }
}

/** How much of row [i] of the line has been written, when [written] of all [rows] has: one row after the other, at one speed. */
internal fun rowWritten(rows: List<String>, i: Int, written: Float): Float {
    val before = rows.take(i).sumOf { it.length }
    return ((written * rows.sumOf { it.length } - before) / rows[i].length).coerceIn(0f, 1f)
}
