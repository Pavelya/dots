package io.github.pavelya.dots.ui.screen

import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.os.Looper
import android.os.SystemClock
import androidx.compose.material3.Surface
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dots.ai.Ai
import dots.campaign.LevelRecord
import dots.engine.Action
import dots.engine.Booster
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.data.FirstMeeting
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.board.BoardGeometry
import io.github.pavelya.dots.ui.motion.Capturing
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import java.io.File
import java.io.FileOutputStream
import java.time.Duration
import kotlin.random.Random

/**
 * The store video's recorder (docs/store/README.md, "The video"): it plays each shot of
 * [StoreVideoShots] on the real game screen and view model, and writes it frame by frame, with no
 * status bar and no finger. `docs/store/video/make.py` edits the frames into the video.
 *
 * A shot opens the screen in the middle of a real game, stored as a [LevelRecord] line, and plays its
 * [Step]s as a person would: it drags each dot in, and uses each booster through its button, its aim
 * and its note. The computer plays its recorded moves ([Replayed]); the Hint shows the record's hint,
 * not one the level picks afresh. After each turn the screen's position must be the engine's after the
 * same moves, so every run draws the same frames. A player's capture of five dots or more must play
 * in full before the computer answers (motion.md, rule 2, and "Big capture"), or the shot fails.
 *
 * The screen is a 1280 x 600 dp screen held sideways at 1.5 px per dp: 1920 x 900, which the edit's
 * 180 px caption band makes a 16 : 9 frame of 1920 x 1080.
 *
 * **Two clocks.** The game's own waits (the computer's 500 ms, the hold for a capture) run on the main
 * thread's clock, the screen's animations on the screen's (A-37). Each video frame moves the screen's
 * clock on [STEP] ms and sets the main thread's to the same time. Two things in Robolectric move the
 * main thread's clock on by themselves, and the recorder stops both once the screen is open. Its
 * Choreographer moves the clock on by its frame delay (15 ms) each time a redraw is asked for: once
 * for each picture taken, several times for a tap; the recorder sets that delay to 1 ms. (Pausing the
 * Choreographer instead starves Compose's test, which waits for a Choreographer frame when idle.) And
 * a framework animator, such as a button's ripple, runs to its end within one frame, moving the clock
 * on by its whole length, about 50 ms; the recorder makes those animators end at once. Touches add
 * no time either: a drag's moves come at the frames' times, and a tap holds the finger down for three
 * frames, as a person's does. So a tap no longer moves the main thread's clock about 100 ms ahead.
 *
 * Each frame is written as a PNG to `build/store-video/<shot>/f0000.png ...`, with `shot.json` (the
 * frame count and the frame each cue starts on) and `timing.txt` (each step's frame, each move's, and
 * how far the clocks drifted). The recorder runs only when the environment variable `PINFOLD_VIDEO` is
 * set, so CI's test runs skip it.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h600dp-hdpi")
class StoreVideoTest(private val shot: Shot) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun shots(): List<Array<Any>> = StoreVideoShots.ALL.map { arrayOf<Any>(it) }

        /** One video frame: two of the screen's 16 ms frames. */
        const val STEP = 32L
    }

    @get:Rule
    val compose = createComposeRule()

    /** The computer's recorded moves after the screen opens, in order; then [after]'s, if a shot runs past the record. */
    private class Replayed(actions: List<Action>, private val after: Ai) : Ai {
        private val left = ArrayDeque(actions)

        override fun choose(state: GameState): Action = left.removeFirstOrNull() ?: after.choose(state)
    }

    private lateinit var out: File
    private lateinit var record: LevelRecord
    private lateinit var vm: GameViewModel

    /** Frames taken, and the first one the video shows ([Step.Roll]). */
    private var frames = 0
    private var firstShown = 0
    private var shooting = 0L
    private val cues = mutableMapOf<String, Int>()
    private val log = StringBuilder()

    /** The two clocks' times when the first frame was taken: the main thread's and the screen's. */
    private var looperZero = 0L
    private var screenZero = 0L

    /** The most the main thread's clock was ahead of the screen's when a frame was taken. */
    private var ahead = 0L

    /** The engine's position after each number of the record's moves, and the points each move captured. */
    private lateinit var positions: List<String>
    private lateinit var captures: List<Int>

    /** How many of the record's moves the screen shows, and the frame on which it first showed each. */
    private var shown = 0
    private val shownAt = mutableMapOf<Int, Int>()

    /** Where the board's points are on the screen, read before any note covers the board (A-36). */
    private lateinit var geometry: BoardGeometry
    private var boardAt = Offset.Zero

    /** The hint the Hint booster shows: the record's, not one the level picks afresh. */
    private var hint: Action.Hint? = null

    private fun position(state: GameState) =
        "${state.toAscii()}\n${state.toMove} ${state.score(Player.RED)}:${state.score(Player.BLUE)} " +
            Booster.entries.joinToString(" ") { "${state.boostersLeft(Player.RED, it)}" }

    private fun shoot() {
        val started = System.nanoTime()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "f%04d.png".format(frames++))).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        shooting += System.nanoTime() - started
    }

    /** One video frame: the screen's clock on by [STEP], the main thread's set to the same time, then the screen as it is. */
    private fun frame() {
        // What moved the main thread's clock since the last frame: a touch, or the picture taken.
        val jumped = SystemClock.uptimeMillis() - (looperZero + compose.mainClock.currentTime - screenZero)
        if (jumped > 1) log.append("frame $frames: the main thread's clock had run $jumped ms ahead\n")
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeBy(STEP)
        val target = looperZero + (compose.mainClock.currentTime - screenZero)
        val lag = target - SystemClock.uptimeMillis()
        if (lag > 0) shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(lag)) else shadowOf(Looper.getMainLooper()).idle()
        ahead = maxOf(ahead, SystemClock.uptimeMillis() - target)
        // The moves the screen has taken on since the last frame; a boss's two may come at once.
        val now = position(vm.ui.value.state)
        val k = (shown + 1..minOf(shown + 3, positions.lastIndex)).firstOrNull { positions[it] == now }
        if (k != null) {
            for (move in shown + 1..k) shownAt[move] = frames
            shown = k
        }
        shoot()
    }

    private fun hold(millis: Long) = repeat((millis / STEP).toInt()) { frame() }

    private fun at(pos: Pos): Offset = boardAt + geometry.center(pos)

    /** A point near [pos] on the board, where the finger starts its drag: a different side each move. */
    private fun near(pos: Pos): Pos {
        val (dx, dy) = listOf(2 to 3, -2 to 2, 1 to -3, -3 to -1, 3 to 1)[shown % 5]
        return Pos((pos.x + dx).coerceIn(0, record.level.map.width - 1), (pos.y + dy).coerceIn(0, record.level.map.height - 1))
    }

    /** A finger slides from near [to] to [to] over [millis] and lifts there: a dot placed, or a booster aimed, by drag. */
    private fun drag(to: Pos, millis: Long) {
        val start = at(near(to))
        val end = at(to)
        compose.onRoot().performTouchInput { down(start) }
        frame()
        val steps = (millis / STEP).toInt()
        for (i in 1..steps) {
            val p = start + (end - start) * (i.toFloat() / steps)
            // No delay: the move comes at the screen's time, and the frame moves the clock.
            compose.onRoot().performTouchInput { moveTo(p, delayMillis = 0) }
            frame()
        }
        hold(160)
        compose.onRoot().performTouchInput { up() }
    }

    /**
     * A finger taps [node]: down for three frames, then up. Compose's `performClick` would move the
     * screen's clock on 16 ms between down and up, outside the frames.
     */
    private fun tap(node: SemanticsNodeInteraction) {
        node.performTouchInput { down(center) }
        repeat(3) { frame() }
        node.performTouchInput { up() }
    }

    private fun tap(booster: Booster) {
        val name = mapOf(
            Booster.WALL to "Wall", Booster.HINT to "Hint", Booster.BOMB to "Bomb",
            Booster.DOUBLE_DOT to "Double dot", Booster.UNDO to "Undo",
        ).getValue(booster)
        // The booster can be used once the computer's move has played out.
        var waited = 0L
        while (booster !in vm.ui.value.usable) {
            assertTrue("$name can be used", waited < 5_000)
            frame()
            waited += STEP
        }
        if (booster == Booster.HINT) hint = record.actions[shown] as Action.Hint
        tap(compose.onNodeWithContentDescription("$name, ${vm.ui.value.state.boostersLeft(Player.RED, booster)} left"))
    }

    /** Frames until the screen shows the engine's position after [moves] moves; at most 8 s. */
    private fun answer(moves: Int) {
        var waited = 0L
        while (position(vm.ui.value.state) != positions[moves]) {
            assertTrue("the screen's position after $moves moves", waited < 8_000)
            frame()
            waited += STEP
        }
    }

    private fun play(step: Step) {
        when (step) {
            is Step.Hold -> hold(step.millis)
            is Step.Cue -> cues[step.name] = frames
            is Step.Roll -> firstShown = maxOf(0, frames - (step.leadMillis / STEP).toInt())
            is Step.Drag -> drag(step.pos, 450)
            is Step.Tap -> tap(step.booster)
            is Step.Aim -> drag(step.pos, 500)
            is Step.Confirm -> tap(compose.onNodeWithText(step.label))
            is Step.Answer -> answer(step.moves)
        }
    }

    @Test
    fun record() {
        assumeTrue("records the store video only when PINFOLD_VIDEO is set", System.getenv("PINFOLD_VIDEO") != null)
        out = File("build/store-video/${shot.name}")
        out.deleteRecursively()
        out.mkdirs()
        record = LevelRecord.parse(shot.game)
        val level = record.level
        var state = level.newGame()
        positions = listOf(position(state)) + record.actions.map { state = state.apply(it).state; position(state) }
        var replay = level.newGame()
        captures = record.actions.map { action -> replay.apply(action).also { replay = it.state }.captures.sumOf { it.dots.size } }
        val computer = StoreVideoShots.sides(record).drop(shot.opensAfter).filter { it.first == level.computer }.map { it.second }
        val start = levelGame(level, threatHighlight = true, now = 0).let { it.copy(record = it.record.withActions(record.actions.take(shot.opensAfter))) }
        val holdFor = { dots: Int -> if (dots == 0) 0L else Capturing.of(dots).length.toLong() }
        vm = GameViewModel(
            start = start,
            nextGame = { start },
            computerFor = { Replayed(computer, level.computer(Random(0))) },
            computerDispatcher = Dispatchers.Unconfined,
            clock = { 0L },
            placing = { PlacingMethod.DRAG },
            hintFor = { _, _ -> hint },
            // As the app: the computer answers once the player's capture has played (motion.md, rule 2).
            holdFor = { move -> holdFor(move.captures.sumOf { it.dots.size }) },
        )
        compose.setContent {
            DotsTheme(shot.theme, shot.dark) {
                Surface {
                    GameScreen(
                        vm, onToMap = {}, onRules = {}, sound = false, placing = PlacingMethod.DRAG,
                        guidesSkipped = true, meetingsSkipped = FirstMeeting.entries.toSet(),
                    )
                }
            }
        }
        // The level's opening plays out before the first frame.
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(hasContentDescription("Mission. ", substring = true) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals("the position the screen opens on", positions[shot.opensAfter], position(vm.ui.value.state))
        shown = shot.opensAfter
        val board = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().boundsInRoot
        boardAt = board.topLeft
        geometry = BoardGeometry(level.map.width, level.map.height, board.width, board.height)
        compose.mainClock.autoAdvance = false
        // A redraw moves the main thread's clock on by this much (see the class's comment). Pausing the
        // Choreographer instead would stop it: Compose's test waits for a Choreographer frame when idle.
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(1))
        // The framework's own animators, such as a button's ripple, end at once: run through the
        // Choreographer, each would move the main thread's clock on by its whole length within one
        // frame. The game's motion is Compose's, on the screen's clock, and the app's "Remove
        // animations" check reads the phone's setting, so neither changes.
        ValueAnimator::class.java.getMethod("setDurationScale", Float::class.javaPrimitiveType).invoke(null, 0f)
        looperZero = SystemClock.uptimeMillis()
        screenZero = compose.mainClock.currentTime
        val began = System.nanoTime()

        for (step in shot.steps) {
            log.append("frame $frames: $step\n")
            play(step)
        }
        val seconds = (System.nanoTime() - began) / 1e9

        // No big capture of the player's is cut short: the computer answers after it has played.
        for ((move, at) in shownAt.toSortedMap()) {
            val dots = captures[move - 1]
            val by = StoreVideoShots.sides(record)[move - 1].first
            val answeredAt = shownAt.filterKeys { it > move && StoreVideoShots.sides(record)[it - 1].first != by }.values.minOrNull()
            log.append("frame $at: the screen shows move $move${if (dots > 0) ", which captures $dots" else ""}\n")
            if (by == Player.RED && dots >= 5 && answeredAt != null) {
                val gap = (answeredAt - at) * STEP
                log.append("  the computer answers $gap ms later; the capture lasts ${holdFor(dots)} ms\n")
                assertTrue("move $move's capture of $dots plays in full before the computer answers ($gap ms)", gap >= holdFor(dots) - STEP)
            }
        }

        // The video starts at the roll: the frames before it go, and the rest are numbered from 0.
        for (i in 0 until firstShown) File(out, "f%04d.png".format(i)).delete()
        for (i in firstShown until frames) File(out, "f%04d.png".format(i)).renameTo(File(out, "f%04d.png".format(i - firstShown)))
        val kept = frames - firstShown
        val shownCues = cues.filterValues { it >= firstShown }.mapValues { it.value - firstShown }
        File(out, "shot.json").writeText(
            "{\"name\": \"${shot.name}\", \"frames\": $kept, \"frame_ms\": $STEP, \"cues\": {" +
                shownCues.entries.joinToString(", ") { "\"${it.key}\": ${it.value}" } + "}}\n",
        )
        File(out, "timing.txt").writeText(
            "${shot.name}: $frames frames recorded, the video shows $kept from frame $firstShown; " +
                "${"%.1f".format(seconds)} s, of which taking pictures ${"%.1f".format(shooting / 1e9)} s; " +
                "red ${vm.ui.value.state.score(Player.RED)}, blue ${vm.ui.value.state.score(Player.BLUE)}; " +
                "the main thread's clock was at most $ahead ms ahead of the screen's when a frame was taken\n$log",
        )
    }
}
