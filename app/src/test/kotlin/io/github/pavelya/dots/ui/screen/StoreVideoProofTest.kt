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
import dots.engine.Notation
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
import kotlin.random.Random

/**
 * R-11's proof that the store video can be recorded from the game itself (docs/store/README.md,
 * "The video"): real games, drawn frame by frame by the app's own game screen, with no status bar
 * and no finger. It is a proof, not the recorder.
 *
 * Each shot is a real game, as a `cli` bench stand-in and the level's computer played it with a seed
 * (`Random(3000 + seed)` and `level.computer(Random(4000 + seed))`), stored as a [LevelRecord] line.
 * The screen opens after some of its moves; the test then plays the player's moves as a person would:
 * it drags each dot in, and uses each booster through its button, its aim and its note. The computer
 * plays its recorded moves ([Replayed]). After each turn the screen's position must be the engine's
 * after the same moves, so every run draws the same video. The shots, in the order of the shot list:
 * ten seconds of 2-18 ending in a capture of seven; 4-20's Kraken turns and the Bomb; 4-18's Hint;
 * 4-12's Double dot; 2-20's Wall against the Mole, and Undo in another game of it; 1-10 won with three stars.
 *
 * The screen is a 1280 x 600 dp screen held sideways at 1.5 px per dp: 1920 x 900, which a 180 px
 * caption band above makes a 16 : 9 frame of 1920 x 1080.
 *
 * Both clocks move on together, 32 ms a frame: the screen's and the main thread's, which the game's
 * moves wait on (A-37). Drawing a frame moves the main thread's clock on too, so each frame sets it to
 * the screen's time rather than adding 32 ms; `timing.txt` says how far it ran ahead, and the frame
 * each move starts on. Each frame is written as a PNG to `build/store-video/<shot>-<theme>/`; ffmpeg
 * joins them at 31.25 frames a second. Runs only when the environment variable `PINFOLD_VIDEO` is
 * set, so CI's test runs skip it.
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

    /** The computer's recorded moves after the screen opens, in order; then [after]'s, if a shot runs past the record. */
    private class Replayed(actions: List<Action>, private val after: Ai) : Ai {
        private val left = ArrayDeque(actions)

        override fun choose(state: GameState): Action = left.removeFirstOrNull() ?: after.choose(state)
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

    private lateinit var vm: GameViewModel
    private lateinit var steps: List<Pair<Player, Action>>

    /** The engine's position after each number of the record's moves, and the points each move captured. */
    private lateinit var positions: List<String>
    private lateinit var captured: List<Int>

    /** The hint the Hint booster shows: the record's, not one the level picks afresh. */
    private var hint: Action.Hint? = null
    private val cues = StringBuilder()

    private fun position(state: GameState) =
        "${state.toAscii()}\n${state.toMove} ${state.score(Player.RED)}:${state.score(Player.BLUE)} " +
            Booster.entries.joinToString(" ") { "${state.boostersLeft(Player.RED, it)}" }

    /**
     * Opens the game screen on [game] after [opensAfter] moves, in this test's theme, plays the player's
     * moves until [until] moves have been played, holds the last picture for [end] ms, and writes the
     * frames to `build/store-video/[shot]-<theme>/`.
     */
    private fun record(shot: String, game: String, opensAfter: Int, until: Int, end: Long = 1_500) {
        assumeTrue("records the store video's proof only when PINFOLD_VIDEO is set", System.getenv("PINFOLD_VIDEO") != null)
        out = File("build/store-video/$shot-${case.key}${if (dark) "_dark" else ""}")
        out.deleteRecursively()
        out.mkdirs()
        record = LevelRecord.parse(game)
        val level = record.level
        steps = sides(record)
        var state = level.newGame()
        positions = listOf(position(state)) + record.actions.map { state = state.apply(it).state; position(state) }
        var replay = level.newGame()
        captured = record.actions.map { action -> replay.apply(action).also { replay = it.state }.captures.sumOf { it.points } }
        assertEquals("the screen opens on the player's turn", Player.RED, steps[opensAfter].first)
        val computer = steps.drop(opensAfter).filter { it.first == level.computer }.map { it.second }
        val start = levelGame(level, threatHighlight = true, now = 0).let { it.copy(record = it.record.withActions(record.actions.take(opensAfter))) }
        vm = GameViewModel(
            start = start,
            nextGame = { start },
            computerFor = { Replayed(computer, level.computer(Random(0))) },
            computerDispatcher = Dispatchers.Unconfined,
            clock = { 0L },
            placing = { PlacingMethod.DRAG },
            hintFor = { _, _ -> hint },
            // As the app: the computer answers once the player's capture has played (motion.md, rule 2).
            holdFor = { move -> move.captures.sumOf { it.dots.size }.let { if (it == 0) 0L else Capturing.of(it).length.toLong() } },
        )
        compose.setContent {
            DotsTheme(case.theme, dark) {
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
        assertEquals("the position the screen opens on", positions[opensAfter], position(vm.ui.value.state))
        val board = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().boundsInRoot
        boardAt = board.topLeft
        geometry = BoardGeometry(level.map.width, level.map.height, board.width, board.height)
        compose.mainClock.autoAdvance = false
        looperZero = SystemClock.uptimeMillis()
        screenZero = compose.mainClock.currentTime
        val began = System.nanoTime()

        hold(700)
        var next = opensAfter
        while (next < until) {
            val (by, action) = steps[next]
            assertEquals("move ${next + 1} is the player's", Player.RED, by)
            cues.append("frame $frames: move ${next + 1}, ${action.words()}\n")
            perform(action, next)
            next++
            // The computer's answers, then a moment to see them.
            var answered = next
            while (answered < steps.size && steps[answered].first != Player.RED) answered++
            waitFor(answered, "after move $next and the computer's answers")
            val beat = when {
                action !is Action.Place -> afterBooster(action)
                (next until answered).any { captured[it] > 0 } -> 1_400L
                answered > next -> 500L
                captured[next - 1] > 0 -> 1_800L
                else -> 200L
            }
            hold(beat)
            next = answered
        }
        hold(end)

        val seconds = (System.nanoTime() - began) / 1e9
        File(out, "timing.txt").writeText(
            "$shot ${case.key}: $frames frames in ${"%.1f".format(seconds)} s, of which capturing ${"%.1f".format(shooting / 1e9)} s; " +
                "red ${vm.ui.value.state.score(Player.RED)}, blue ${vm.ui.value.state.score(Player.BLUE)}; " +
                "main thread's clock at most $ahead ms ahead, moved $shootMoves ms in all while shooting\n$cues",
        )
    }

    private fun Action.words() = when (this) {
        is Action.Place -> Notation.name(pos)
        else -> toString()
    }

    /** Frames until the screen shows the engine's position after [moves] moves; at most 8 s. */
    private fun waitFor(moves: Int, what: String) {
        var waited = 0L
        while (position(vm.ui.value.state) != positions[moves]) {
            assertTrue("the screen's position $what", waited < 8_000)
            frame()
            waited += STEP
        }
    }

    private fun afterBooster(action: Action): Long = when (action) {
        is Action.Bomb -> 1_400L
        is Action.Wall -> 1_000L
        is Action.Hint -> 1_400L
        Action.Undo -> 1_200L
        else -> 500L
    }

    /** A point near [pos] on the board, where the finger starts its drag: a different side each move. */
    private fun near(pos: Pos, move: Int): Pos {
        val (dx, dy) = listOf(2 to 3, -2 to 2, 1 to -3, -3 to -1, 3 to 1)[move % 5]
        return Pos((pos.x + dx).coerceIn(0, record.level.map.width - 1), (pos.y + dy).coerceIn(0, record.level.map.height - 1))
    }

    private fun tool(booster: Booster) {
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
        compose.onNodeWithContentDescription("$name, ${vm.ui.value.state.boostersLeft(Player.RED, booster)} left").performClick()
    }

    /** The player's [action], the [move]th, as a person makes it on the screen. */
    private fun perform(action: Action, move: Int) {
        when (action) {
            is Action.Place -> drag(near(action.pos, move), action.pos, 450)
            is Action.Bomb, is Action.Wall -> {
                val at = if (action is Action.Bomb) action.pos else (action as Action.Wall).pos
                tool((action as Action.UseBooster).booster)
                hold(600)
                drag(near(at, move), at, 500)
                hold(500)
                compose.onNodeWithText(if (action is Action.Bomb) "Bomb it" else "Block it").performClick()
            }
            is Action.Hint -> {
                hint = action
                tool(Booster.HINT)
                hold(800)
                compose.onNodeWithText("Show me").performClick()
            }
            Action.DoubleDot -> {
                tool(Booster.DOUBLE_DOT)
                hold(800)
                compose.onNodeWithText("Use it").performClick()
            }
            Action.Undo -> {
                tool(Booster.UNDO)
                hold(1_000)
                compose.onNodeWithText("Take back").performClick()
            }
            else -> error("no shot plays $action")
        }
    }

    @Test
    fun opening() = record(
        "1-opening",
        "level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3 c4 d5 e5 c3 c5 b4 b3 d2",
        opensAfter = 18,
        until = 30,
    )

    @Test
    fun krakenAndBomb() = record(
        "2-kraken-bomb",
        "level/2 4-20 | h5 g10 h4 f9 g5 i6 i3 h6 f5 e4 e5 j3 d3 k4 b4 bomb:j4 i4 d6 j5 g4 f4 h3 g3 e3 h2 f3 g2 i2 e2 h1 g1 f2 f1 j6 c3 e1 i1 j3 j2",
        opensAfter = 6,
        until = 19,
    )

    @Test
    fun hint() = record(
        "3-hint",
        "level/2 4-18 | f4 i5 j6 k6 i6 l6 l5 j7 m6 i7 h6 i4 j3 h5 g5 i3 e3 g4 i2 h3 f3 j2 k3 h2 i1 g2 h1 f2 e1 e2 g1 c4 f1 d3 hint:d2 d2 c3 d1 c2 b3 c5 d6",
        opensAfter = 30,
        until = 37,
    )

    @Test
    fun doubleDot() = record(
        "4-double-dot",
        "level/2 4-12 | e3 f4 c5 f5 d6 e6 f6 g4 g5 g3 f3 h4 i4 h3 j3 i3 e7 g6 h5 f7 h6 i5 i6 k6 g7 f8 g8 e9 i2 f10 double-dot g2 h2 f9 c11 e8 h7 j6 j7",
        opensAfter = 26,
        until = 36,
    )

    @Test
    fun wall() = record(
        "5-wall",
        "level/2 2-20 | j2 i3 i4 k2 l3 i2 j1 h3 k1 h2 h4 l2 j5 i5 h5 wall:i6 k5 l4 j6 h6 k6 l5 m4",
        opensAfter = 13,
        until = 22,
    )

    @Test
    fun undo() = record(
        "6-undo",
        "level/2 2-20 | l4 k5 j5 l5 k6 l6 i5 i4 j6 k7 l7 l9 l8 m10 m6 k12 j11 j12 l12 l13 j10 k9 m12 k8 k13 j9 m11 j7 i6 i8 j8 i7 h7 h6 g6 e4 h5 undo h5 g8 f9 i9 d9 i10",
        opensAfter = 30,
        until = 40,
    )

    @Test
    fun won() = record(
        "7-won",
        "level/2 1-10 | e5 g2 g3 e3 f5",
        opensAfter = 2,
        until = 5,
        end = 4_500,
    )
}
