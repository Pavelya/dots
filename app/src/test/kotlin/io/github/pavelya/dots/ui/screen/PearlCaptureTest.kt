package io.github.pavelya.dots.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dots.ai.Hints
import dots.campaign.Campaign
import dots.campaign.Level
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.R
import io.github.pavelya.dots.game.BoardMoment
import io.github.pavelya.dots.game.Ending
import io.github.pavelya.dots.game.GameUiState
import io.github.pavelya.dots.game.LastCapture
import io.github.pavelya.dots.game.OpponentLook
import io.github.pavelya.dots.ui.board.BoardInput
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.Timeline
import io.github.pavelya.dots.ui.motion.length
import io.github.pavelya.dots.ui.motion.onPearl
import io.github.pavelya.dots.ui.motion.rememberMomentTimeline
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import io.github.pavelya.dots.ui.theme.Palette
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The capture on a pearl (V-32; motion.md, "Capture on a pearl"; rocks-and-pearls.md, "The capture
 * says why"), on D-37's canvas frame `pearls-capture`: 4-2 Oyster, where the player's d9 closes the
 * ring round the computer's two dots, the lower one on the pearl, for 3 points. Each frame holds the
 * moment's clock at the time in its name, to the millisecond: the 850 ms frame is the canvas
 * frame's. The computer's capture of a red dot on a pearl plays the same in blue. Like the frame,
 * the screen is the app's height between the system bars, 360 x 720 dp. Reference images in
 * app/src/test/screenshots; they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class PearlCaptureTest {
    @get:Rule
    val compose = createComposeRule()

    private val human = Player.RED

    private val oyster: Level = Campaign.level(4, 2)

    /** The closing dot of the ring round the pair: d9. */
    private val d9 = Pos(3, 8)

    /** The same pair the other way round: red's pair, the lower dot on the pearl, and blue round it but d9. */
    private val redPair: GameState = GameState.fromAscii(
        """
        ..........
        ..........
        ...#..+...
        ..........
        ..+....#..
        ..#B...+..
        ..BRB.....
        ..BPB.#...
        ..........
        ..........
        """,
        dotsPerPlayer = 20,
        first = Player.BLUE,
    )

    private fun inDanger(state: GameState, player: Player) = Hints.dangers(state, player, maxDots = 1).isNotEmpty()

    /**
     * The screen as the view model makes it once [before]'s side to move has played [dot], with the
     * capture's moment. A level is over once its mission passes, and its end waits for the capture
     * to play out: the face is the one in play until then.
     */
    private fun landing(level: Level?, before: GameState, dot: Pos): GameUiState {
        val by = before.toMove
        val move = before.play(dot)
        val state = move.state
        val capture = LastCapture(by, move.captures.sumOf { it.points })
        val mission = level?.status(state)
        val over = state.isOver || (level != null && level.isPassed(state))
        val inPlay = OpponentLook.of(state, human, capture, humanInDanger = false, ending = null)
        val moment = BoardMoment(
            id = 1,
            dot = dot,
            by = by,
            announced = by != human,
            captures = move.captures,
            missionBefore = level?.status(before),
            opponentBefore = OpponentLook.of(before, human, null, inDanger(before, human), ending = null, computerInDanger = inDanger(before, human.opponent)),
        )
        return GameUiState(
            state = state,
            lastMove = dot,
            thinking = !over && state.toMove != human,
            vsComputer = true,
            opponent = if (over) OpponentLook.of(state, human, capture, humanInDanger = false, ending = Ending.WON) else OpponentLook.of(state, human, capture, inDanger(state, human), ending = null, computerInDanger = inDanger(state, human.opponent)),
            opponentInPlay = inPlay.takeIf { over },
            strength = level?.strength,
            isOver = over,
            level = level,
            mission = mission,
            moment = moment,
        )
    }

    /** Oyster after the player's d9. */
    private val oysterCapture: GameUiState get() = landing(oyster, oyster.newGame(), d9)

    /** The computer's d9 round the player's pair, against the computer in a free game. */
    private val computersCapture: GameUiState get() = landing(null, redPair, d9)

    /** The game screen as GameScreen lays it, the moment's clock held by [clock]. */
    @Composable
    private fun Screen(ui: GameUiState, clock: Animatable<Float, AnimationVector1D>?) {
        val scope = rememberCoroutineScope()
        val moment = if (clock == null) rememberMomentTimeline(ui.moment) else remember { Timeline(clock, ui.moment!!.length, scope) }
        val ending = remember { Timeline(Animatable(0f), 10_000f, scope) }
        val level = ui.level
        val mission = ui.mission
        val campaign = if (level == null || mission == null) {
            null
        } else {
            CampaignParts(
                title = stringResource(R.string.level_number, level.number),
                mission = missionNote(level, mission, starCounter(level, ui, mission)),
                boosters = { BoosterBar(boosterTools(ui, human), Palette.current) {} },
                missionBefore = missionWhileCapturing(level, ui, counted = true),
                world = level.world,
            )
        }
        GameBoard(ui, human, campaign, BoardInput.NONE, onUndo = {}, onPause = {}, moment = moment, ending = ending.takeIf { ui.isOver })
    }

    private fun show(ui: GameUiState, clock: Animatable<Float, AnimationVector1D>?, dark: Boolean = false, reduce: Boolean = false) {
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides reduce) {
                DotsTheme(GameTheme.NOTEBOOK, dark) { Surface { Screen(ui, clock) } }
            }
        }
        if (compose.mainClock.autoAdvance) compose.waitForIdle()
    }

    /** Shows [ui] with its moment's clock at each of [times] ms, and captures each frame as `motion_[name]_<time>`. */
    private fun frames(name: String, ui: GameUiState, dark: Boolean, vararg times: Long) {
        val clock = Animatable(times.first().toFloat())
        show(ui, clock, dark)
        for (time in times) {
            compose.runOnUiThread { runBlocking { clock.snapTo(time.toFloat()) } }
            compose.waitForIdle()
            compose.onRoot().captureRoboImage("src/test/screenshots/motion_${name}_$time${if (dark) "_dark" else ""}.png")
        }
    }

    @Test
    fun theCaptureCountsThePearl() {
        val moment = oysterCapture.moment!!
        assertEquals("two dots captured", 2, moment.captured)
        assertEquals("worth 3", 3, moment.points)
        assertTrue("on a pearl", moment.onPearl)
        val computers = computersCapture.moment!!
        assertEquals("the computer's capture is worth 3 too", 3, computers.points)
        assertEquals(Player.BLUE, computers.by)
    }

    /** The canvas frame's moment, 850 ms on, and the steps around it: the pearl swells, the words grow in, stay and fade. */
    @Test
    fun pearlCapture() = frames("pearl_capture", oysterCapture, dark = false, 650, 750, 850, 1050, 1200)

    @Test
    fun pearlCaptureDark() = frames("pearl_capture", oysterCapture, dark = true, 850)

    /** The computer's capture of the player's dot on a pearl plays the same in blue. */
    @Test
    fun computersPearlCapture() = frames("pearl_capture_computer", computersCapture, dark = false, 850)

    /**
     * Until the points land the mission note shows the move as spent (A-43): the moves left and the
     * stars come from the position after d9, the capture counted, as on the canvas frame; only the
     * boxes wait. Then the note says the mission is done.
     */
    @Test
    fun noteCountsTheMoveAtOnce() {
        val clock = Animatable(850f)
        show(oysterCapture, clock)
        compose.onNode(hasContentDescription("Mission. Capture 3 dots in 3 moves. Captured 0 of 3. 2 moves left. Three stars earned")).assertExists()
        compose.runOnUiThread { runBlocking { clock.snapTo(1_100f) } }
        compose.waitForIdle()
        compose.onNode(hasContentDescription("Mission done. Capture 3 dots in 3 moves. Captured 3 of 3. Three stars earned")).assertExists()
    }

    /** TalkBack reads why with the captor's new score, once the points land; not before. */
    @Test
    fun talkBackSaysWhy() {
        val clock = Animatable(850f)
        show(oysterCapture, clock)
        compose.onNode(hasContentDescription("A pearl counts double", substring = true)).assertDoesNotExist()
        compose.runOnUiThread { runBlocking { clock.snapTo(1_100f) } }
        compose.waitForIdle()
        compose.onNode(hasContentDescription("You, score 3", substring = true) and hasContentDescription("A pearl counts double", substring = true)).assertExists()
    }

    @Test
    fun talkBackSaysWhyForTheComputer() {
        show(computersCapture, Animatable(1_250f))
        compose.onNode(hasContentDescription("Computer, score 3", substring = true) and hasContentDescription("A pearl counts double", substring = true)).assertExists()
        compose.onNode(hasContentDescription("You, score 0", substring = true) and hasContentDescription("A pearl counts double", substring = true)).assertDoesNotExist()
    }

    /** With animations removed, the words show with the end state for 1000 ms, then go. */
    @Test
    fun animationsRemoved() {
        compose.mainClock.autoAdvance = false
        show(oysterCapture, clock = null, reduce = true)
        compose.mainClock.advanceTimeBy(100)
        compose.onRoot().captureRoboImage("src/test/screenshots/motion_pearl_capture_animations_off.png")
        val shown = compose.onRoot().captureToImage().toPixelMap().let { map -> (0 until map.height).sumOf { y -> (0 until map.width).count { x -> map[x, y] != map[0, 0] } } }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onRoot().captureRoboImage("src/test/screenshots/motion_pearl_capture_animations_off_1100.png")
        val gone = compose.onRoot().captureToImage().toPixelMap().let { map -> (0 until map.height).sumOf { y -> (0 until map.width).count { x -> map[x, y] != map[0, 0] } } }
        assertNotEquals("the words are gone after 1000 ms", shown, gone)
        assertTrue("fewer inked pixels once the words go", gone < shown)
        compose.mainClock.autoAdvance = true
    }
}
