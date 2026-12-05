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
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
import io.github.pavelya.dots.ui.theme.ThemeCase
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
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * R-11's proof that the store video can be recorded from the game itself (docs/store/README.md,
 * "The video"): about five seconds of a real game, drawn frame by frame by the app's own game
 * screen, with no status bar and no finger. It is a proof, not the recorder.
 *
 * Two shots, each a real game as the strong stand-in and the level's computer played it with a seed
 * (`cli` bench stand-in STRONG with `Random(3000 + seed)`, `level.computer(Random(4000 + seed))`):
 * - [bigCapture]: 2-18, Few Seeds, seed 1. The screen opens on its 28th move; the player drags the
 *   29th, f2, which closes a ring round seven of the computer's dots; the computer answers; the
 *   player places one more dot.
 * - [bombAndKraken]: 4-20, the Kraken, seed 3, with the player's Bomb at j4 as its 16th move. The
 *   player taps Bomb, drags the aim to j4 and taps Bomb it: four dots go and two of the Kraken's
 *   captures are taken back. The player places i4, and the Kraken places its two dots.
 *
 * The computer plays its moves from the record ([Replayed]), so every run draws the same video. The
 * screen is a 1280 x 600 dp screen held sideways at 1.5 px per dp: 1920 x 900, which a 180 px caption
 * band above makes a 16 : 9 frame of 1920 x 1080.
 *
 * Both clocks move on together, 32 ms a frame: the screen's and the main thread's, which the game's
 * moves wait on (A-37). Drawing a frame moves the main thread's clock on too, so each frame sets it to
 * the screen's time rather than adding 32 ms; `timing.txt` says how far it ran ahead. Each frame is
 * written as a PNG to `build/store-video/<shot>-<theme>/`; ffmpeg joins them at 31.25 frames a second. Runs only when the environment variable `PINFOLD_VIDEO` is set, so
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

        /** One video frame: two of the screen's 16 ms frames. */
        const val STEP = 32L
    }

    @get:Rule
    val compose = createComposeRule()

    /** The computer's recorded moves after the screen opens, in order. */
    private class Replayed(actions: List<Action>) : Ai {
        private val left = ArrayDeque(actions)

        override fun choose(state: GameState): Action = left.removeFirst()
    }

    private val dark = case == ThemeCase.NEON_ARCADE
    private lateinit var out: File
    private lateinit var record: LevelRecord
    private var frames = 0
    private var shooting = 0L

    /** The two clocks' times when the first frame was taken: the main thread's and the screen's. */
    private var looperZero = 0L
    private var screenZero = 0L

    /** The most the main thread's clock was ahead of the screen's after a frame, and its moves while shooting. */
    private var ahead = 0L
    private var shootMoves = 0L

    /** Where the board's points are on the screen, read before any note covers the board (A-36). */
    private lateinit var geometry: BoardGeometry
    private var boardAt = Offset.Zero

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

    private fun at(pos: Pos): Offset = boardAt + geometry.center(pos)

    /** A finger slides from [from] to [to] over [millis] and lifts there: a dot placed, or a booster aimed, by drag. */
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

    /** Each of [record]'s moves with the side that made it: a boss's turn of two is two moves by one side. */
    private fun sides(record: LevelRecord): List<Pair<Player, Action>> {
        var state = record.level.newGame()
        return record.actions.map { action -> (state.toMove to action).also { state = state.apply(action).state } }
    }

    /**
     * Opens the game screen on [game] after [opensAfter] moves, in this test's theme, plays [script]
     * while taking the frames, and writes them to `build/store-video/[shot]-<theme>/`.
     */
    private fun record(shot: String, game: String, opensAfter: Int, script: (GameViewModel) -> Unit) {
        assumeTrue("records the store video's proof only when PINFOLD_VIDEO is set", System.getenv("PINFOLD_VIDEO") != null)
        out = File("build/store-video/$shot-${case.key}${if (dark) "_dark" else ""}")
        out.deleteRecursively()
        out.mkdirs()
        record = LevelRecord.parse(game)
        val level = record.level
        val computer = sides(record).drop(opensAfter).filter { it.first == level.computer }.map { it.second }
        val start = levelGame(level, threatHighlight = true, now = 0).let { it.copy(record = it.record.withActions(record.actions.take(opensAfter))) }
        val vm = GameViewModel(
            start = start,
            nextGame = { start },
            computerFor = { Replayed(computer) },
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
        val board = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().boundsInRoot
        boardAt = board.topLeft
        geometry = BoardGeometry(level.map.width, level.map.height, board.width, board.height)
        compose.mainClock.autoAdvance = false
        looperZero = SystemClock.uptimeMillis()
        screenZero = compose.mainClock.currentTime
        val began = System.nanoTime()

        script(vm)

        val seconds = (System.nanoTime() - began) / 1e9
        File(out, "timing.txt").writeText(
            "$shot ${case.key}: $frames frames in ${"%.1f".format(seconds)} s, of which capturing ${"%.1f".format(shooting / 1e9)} s; " +
                "red ${vm.ui.value.state.score(Player.RED)}, blue ${vm.ui.value.state.score(Player.BLUE)}; " +
                "main thread's clock at most $ahead ms ahead, moved $shootMoves ms in all while shooting\n",
        )
    }

    private fun pos(action: Action) = (action as Action.Place).pos

    @Test
    fun bigCapture() = record(
        "big-capture",
        "level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3 c4 d5 e5 c3 c5 b4 b3 d2",
        opensAfter = 28,
    ) { vm ->
        hold(500)
        val f2 = pos(record.actions[28])
        drag(Pos(f2.x + 2, f2.y + 3), f2, 600)
        // The player had 1 point from move 5; f2 closes a ring round seven of the computer's dots.
        assertEquals("the player's score after f2", 8, vm.ui.value.state.score(Player.RED))
        hold(2_600)
        val next = pos(record.actions[30])
        drag(Pos(next.x + 1, next.y + 2), next, 400)
        hold(1_000)
    }

    @Test
    fun bombAndKraken() = record(
        "bomb-kraken",
        "level/2 4-20 | h5 g10 h4 f9 g5 i6 i3 h6 f5 e4 e5 j3 d3 k4 b4 bomb:j4 i4 d6 j5 g4 f4 h3 g3 e3 h2 f3 g2 i2 e2 h1 g1 f2 f1 j6 c3 e1 i1 j3 j2",
        opensAfter = 15,
    ) { vm ->
        val bomb = (record.actions[15] as Action.Bomb).pos
        val blueBefore = vm.ui.value.state.score(Player.BLUE)
        hold(500)
        compose.onNodeWithContentDescription("Bomb, 1 left").performClick()
        hold(600)
        drag(Pos(bomb.x + 2, bomb.y + 3), bomb, 500)
        hold(500)
        compose.onNodeWithText("Bomb it").performClick()
        hold(1_400)
        assertEquals("the bomb is used", 0, vm.ui.value.state.boostersLeft(Player.RED, Booster.BOMB))
        assertTrue("the Kraken's captures are taken back", vm.ui.value.state.score(Player.BLUE) < blueBefore)
        val i4 = pos(record.actions[16])
        drag(Pos(i4.x - 1, i4.y + 3), i4, 400)
        hold(2_800)
        assertEquals("the Kraken placed its two dots", record.actions[18], Action.Place(vm.ui.value.state.lastPlaced(Player.BLUE)!!))
    }
}
