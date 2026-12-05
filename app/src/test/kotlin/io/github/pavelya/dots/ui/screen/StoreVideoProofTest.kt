package io.github.pavelya.dots.ui.screen

import android.graphics.Bitmap
import android.os.Looper
import android.os.SystemClock
import androidx.compose.material3.Surface
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dots.ai.Ai
import dots.campaign.LevelRecord
import dots.engine.Action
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
import io.github.pavelya.dots.ui.theme.ThemeCase
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * R-11's proof that the store video can be recorded from the game itself (docs/store/README.md,
 * "The video"): about five seconds of a real game, drawn frame by frame by the app's own game
 * screen, with no status bar and no finger. It is a proof, not the recorder.
 *
 * The game is 2-18, Few Seeds, as the strong stand-in and the level's computer played it with seed 1
 * (`cli` bench stand-in STRONG, `level.computer(Random(4001))`). The screen opens on its 28th move and the
 * player drags the 29th, f2, which closes a ring round seven of the computer's dots. The computer answers
 * with its recorded move, and the player places one more dot. The screen is a 1280 x 600 dp screen held
 * sideways at 1.5 px per dp: 1920 x 900, which a 180 px caption band above makes a 16 : 9 frame of 1920 x 1080.
 *
 * Both clocks move on together, 32 ms a frame: the screen's and the main thread's, which the game's
 * moves wait on (A-37). Drawing a frame moves the main thread's clock on too, so each frame sets it to
 * the screen's time rather than adding 32 ms; `timing.txt` says how far it ran ahead. Each frame is
 * written as a PNG to `build/store-video/<theme>/`; ffmpeg joins them at 31.25 frames a second. Runs only when the environment variable `PINFOLD_VIDEO` is set, so
 * CI's test runs skip it.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h600dp-hdpi")
class StoreVideoProofTest(private val case: ThemeCase) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes(): List<Array<Any>> = ThemeCase.parameters()

        /** The whole game, as `LevelRecord.toText` writes it. */
        const val GAME = "level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3 c4 d5 e5 c3 c5 b4 b3 d2"

        /** The screen opens after this many moves; the next is the player's f2. */
        const val OPENS_AFTER = 28

        /** One video frame: two of the screen's 16 ms frames. */
        const val STEP = 32L
    }

    @get:Rule
    val compose = createComposeRule()

    private val record = LevelRecord.parse(GAME)
    private val level = record.level

    /** The computer's recorded moves after the screen opens, in order. */
    private class Replayed(actions: List<Action>) : Ai {
        private val left = ArrayDeque(actions)

        override fun choose(state: GameState): Action = left.removeFirst()
    }

    private val dark = case == ThemeCase.NEON_ARCADE
    private val out = File("build/store-video/${case.key}${if (dark) "_dark" else ""}")
    private var frames = 0
    private var shooting = 0L

    /** The two clocks' times when the first frame was taken: the main thread's and the screen's. */
    private var looperZero = 0L
    private var screenZero = 0L

    /** The most the main thread's clock was ahead of the screen's after a frame, and its moves while shooting. */
    private var ahead = 0L
    private var shootMoves = 0L

    private fun shoot() {
        val started = System.nanoTime()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "f%04d.png".format(frames++))).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        shooting += System.nanoTime() - started
    }

    /** One video frame: the screen's clock on by [STEP], the main thread's set to the same time, then the screen as it is. */
    private fun frame() {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeBy(STEP)
        val target = looperZero + (compose.mainClock.currentTime - screenZero)
        val lag = target - SystemClock.uptimeMillis()
        if (lag > 0) shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(lag)) else shadowOf(Looper.getMainLooper()).idle()
        ahead = maxOf(ahead, SystemClock.uptimeMillis() - target)
        val before = SystemClock.uptimeMillis()
        shoot()
        shootMoves += SystemClock.uptimeMillis() - before
    }

    private fun hold(millis: Long) = repeat((millis / STEP).toInt()) { frame() }

    /** Where [pos] is on the screen, from the board's place in it. */
    private fun at(pos: Pos): Offset {
        val board = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().boundsInRoot
        return board.topLeft + BoardGeometry(level.map.width, level.map.height, board.width, board.height).center(pos)
    }

    /** A finger slides from [from] to [to] over [millis] and lifts there: the player's dot, placed by drag. */
    private fun drag(from: Pos, to: Pos, millis: Long) {
        val start = at(from)
        val end = at(to)
        compose.onRoot().performTouchInput { down(start) }
        frame()
        val steps = (millis / STEP).toInt()
        for (i in 1..steps) {
            val p = start + (end - start) * (i.toFloat() / steps)
            compose.onRoot().performTouchInput { moveTo(p) }
            frame()
        }
        hold(160)
        compose.onRoot().performTouchInput { up() }
    }

    private fun pos(action: Action) = (action as Action.Place).pos

    @Test
    fun proof() {
        assumeTrue("records the store video's proof only when PINFOLD_VIDEO is set", System.getenv("PINFOLD_VIDEO") != null)
        out.deleteRecursively()
        out.mkdirs()
        val actions = record.actions
        val start = levelGame(level, threatHighlight = true, now = 0).let { it.copy(record = it.record.withActions(actions.take(OPENS_AFTER))) }
        val vm = GameViewModel(
            start = start,
            nextGame = { start },
            computerFor = { Replayed(actions.drop(OPENS_AFTER + 1).filterIndexed { i, _ -> i % 2 == 0 }) },
            computerDispatcher = Dispatchers.Unconfined,
            clock = { 0L },
            placing = { PlacingMethod.DRAG },
            // As the app: the computer answers once the player's capture has played (motion.md, rule 2).
            holdFor = { move -> move.captures.sumOf { it.dots.size }.let { if (it == 0) 0L else Capturing.of(it).length.toLong() } },
        )
        compose.setContent {
            DotsTheme(case.theme, dark) {
                Surface {
                    GameScreen(vm, onToMap = {}, onRules = {}, sound = false, placing = PlacingMethod.DRAG, meetingsSkipped = FirstMeeting.entries.toSet())
                }
            }
        }
        // The level's opening plays out before the first frame.
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(hasContentDescription("Mission. ", substring = true) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.mainClock.autoAdvance = false
        looperZero = SystemClock.uptimeMillis()
        screenZero = compose.mainClock.currentTime
        val began = System.nanoTime()

        hold(500)
        val f2 = pos(actions[OPENS_AFTER])
        drag(Pos(f2.x + 2, f2.y + 3), f2, 600)
        // The player had 1 point from move 5; f2 closes a ring round seven of the computer's dots.
        assertEquals("the player's score after f2", 8, vm.ui.value.state.score(Player.RED))
        hold(2_600)
        val next = pos(actions[OPENS_AFTER + 2])
        drag(Pos(next.x + 1, next.y + 2), next, 400)
        hold(1_000)

        val seconds = (System.nanoTime() - began) / 1e9
        File(out, "timing.txt").writeText(
            "${case.key}: $frames frames in ${"%.1f".format(seconds)} s, of which capturing ${"%.1f".format(shooting / 1e9)} s; " +
                "red ${vm.ui.value.state.score(Player.RED)}, blue ${vm.ui.value.state.score(Player.BLUE)}; " +
                "main thread's clock at most $ahead ms ahead, moved ${shootMoves} ms in all while shooting\n",
        )
    }
}
