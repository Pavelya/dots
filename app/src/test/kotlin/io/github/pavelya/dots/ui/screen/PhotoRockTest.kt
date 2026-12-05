package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import dots.campaign.Campaign
import dots.campaign.Level
import dots.campaign.Tutorial
import dots.engine.Booster
import dots.engine.MoveResult
import dots.engine.Player
import io.github.pavelya.dots.R
import io.github.pavelya.dots.game.Bubble
import io.github.pavelya.dots.game.GameUiState
import io.github.pavelya.dots.game.Mood
import io.github.pavelya.dots.game.OpponentLook
import io.github.pavelya.dots.ui.board.BoardInput
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.PhotoRock
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The opponent's photo rocks round its tape as its face changes (motion.md, "The photo rocks when
 * the face changes"; V-36): 2° and back in 300 ms, at every photo size (game-screens.md, "When the
 * photo doesn't fit", and held sideways), for the computer and a boss alike, and never while the
 * face stays the same. With animations removed the face just changes.
 *
 * The turn is read from the box round the turned photo: a square turned by a is (cos a + sin a)
 * times as wide. The photo leans 3° to the left at rest, and the rock turns it towards straight.
 */
@RunWith(RobolectricTestRunner::class)
class PhotoRockTest {
    @get:Rule
    val compose = createComposeRule()

    private val human = Player.RED

    private lateinit var shown: MutableState<GameUiState>

    /** The game of [level] as it opens, as the view model makes it. */
    private fun opening(level: Level): GameUiState {
        val state = level.newGame()
        val usable = if (state.toMove == human) Booster.entries.filter { state.canUse(it) }.toSet() else emptySet()
        return CanvasGame.ui(MoveResult(state, emptyList()), human, lastMove = null).copy(
            strength = level.strength,
            level = level,
            mission = level.status(state),
            usable = usable,
            guided = Tutorial.lesson(level) != null,
            guide = Tutorial.step(level, state),
        )
    }

    /** The game screen of [level] showing [ui], laid out as GameScreen lays it. */
    @Composable
    private fun Game(level: Level, ui: GameUiState) {
        GameBoard(
            ui = ui,
            human = human,
            campaign = CampaignParts(
                title = stringResource(R.string.level_number, level.number),
                mission = missionNote(level, ui.mission!!, starCounter(level, ui, ui.mission!!)),
                boosters = BoosterParts(boosterTools(ui, human)) {},
                world = level.world,
            ),
            input = BoardInput.NONE,
            onUndo = {},
            onPause = {},
            guided = ui.guided,
            guide = ui.guide,
        )
    }

    /** Opens level [code] (world-number) on the test's screen, the clock stepped by hand. */
    private fun show(code: String, reduce: Boolean = false) {
        val level = code.split("-").map(String::toInt).let { (world, number) -> Campaign.level(world, number) }
        shown = mutableStateOf(opening(level))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides reduce) {
                DotsTheme(GameTheme.NOTEBOOK, false) { Surface { Game(level, shown.value) } }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
    }

    /** Where the photo stands: its lean to the left in degrees, and the middle of its top edge, under the tape, in px. */
    private class Pose(val lean: Float, val tape: Offset)

    private fun pose(): Pose {
        val node = compose.onNodeWithTag(OPPONENT_PHOTO_TAG).fetchSemanticsNode()
        val side = node.size.width.toDouble()
        val box = node.boundsInRoot
        val lean = Math.toDegrees(asin(box.width / side / sqrt(2.0))) - 45.0
        // Turned by -lean, the top edge's middle sits (side / 2) from the photo's middle, at (sin, -cos).
        val a = -lean * PI / 180.0
        val tape = Offset((box.center.x + side / 2 * sin(a)).toFloat(), (box.center.y - side / 2 * cos(a)).toFloat())
        return Pose(lean.toFloat(), tape)
    }

    /** The photo's size in dp. */
    private fun photoSize(): Int = (compose.onNodeWithTag(OPPONENT_PHOTO_TAG).fetchSemanticsNode().size.width / compose.density.density).roundToInt()

    /**
     * Shows [look] (or nothing new, when null) and follows the photo for 400 ms, a frame at a
     * time. Returns its rock at each frame: how far it has turned from its lean at rest, in
     * degrees. Its tape stays put all along.
     */
    private fun follow(look: OpponentLook? = null): List<Float> {
        val rest = pose()
        assertEquals("the photo leans 3° at rest", 3f, rest.lean, 0.01f)
        if (look != null) {
            compose.runOnUiThread {
                shown.value = shown.value.copy(opponent = look)
                Snapshot.sendApplyNotifications()
            }
        }
        return List(25) {
            compose.mainClock.advanceTimeByFrame()
            val now = pose()
            assertEquals("the tape stays put, across", rest.tape.x, now.tape.x, 0.5f)
            assertEquals("the tape stays put, down", rest.tape.y, now.tape.y, 0.5f)
            rest.lean - now.lean
        }
    }

    /** The photo rocked once: 2° towards straight at most, for about 300 ms, and it is back at its lean. */
    private fun assertRocked(rocks: List<Float>) {
        assertEquals("it turns 2° at the middle: $rocks", PhotoRock.TURN, rocks.max(), 0.1f)
        val moving = rocks.count { it > 0.01f } * 16
        assertTrue("it turns for about 300 ms, a 16 ms frame at a time, not $moving ms: $rocks", moving in 256..330)
        assertTrue("it never turns past its lean: $rocks", rocks.all { it > -0.01f })
        assertEquals("it is back at its lean", 0f, rocks.last(), 0.01f)
    }

    private fun assertStill(rocks: List<Float>, why: String) = assertTrue("$why: $rocks", rocks.all { abs(it) < 0.01f })

    /** The full photo: it stays still as the game opens, rocks at each new face, and not for a new bubble or a mood with the same face. */
    @Test
    @Config(qualifiers = "w412dp-h800dp-xhdpi")
    fun theFullPhotoRocksAtEachNewFace() {
        show("1-06")
        assertEquals("the full photo", 124, photoSize())
        assertStill(follow(), "no rock as the game opens")
        assertRocked(follow(OpponentLook(Mood.SURPRISED, Bubble.HEY)))
        assertStill(follow(OpponentLook(Mood.SURPRISED, Bubble.OUCH)), "a new bubble, the same face")
        assertStill(follow(OpponentLook(Mood.SURPRISED)), "the bubble gone, the same face")
        assertRocked(follow(OpponentLook(Mood.SMUG)))
        assertStill(follow(OpponentLook(Mood.ATTACKING)), "the computer attacking keeps its smug face")
        assertRocked(follow(OpponentLook(Mood.DETERMINED)))
        assertEquals("the photo keeps its size", 124, photoSize())
    }

    /** A smaller photo rocks the same. */
    @Test
    @Config(qualifiers = "w360dp-h720dp-xhdpi")
    fun aSmallerPhotoRocks() {
        show("1-06")
        assertEquals("a smaller photo", 116, photoSize())
        assertRocked(follow(OpponentLook(Mood.WORRIED)))
        assertRocked(follow(OpponentLook(Mood.HAPPY)))
    }

    /** The 62 dp photo beside the opponent's line rocks the same. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun thePhotoBesideTheLineRocks() {
        show("1-06")
        assertEquals("the photo beside the line", 62, photoSize())
        assertRocked(follow(OpponentLook(Mood.UPSET)))
    }

    /** Held sideways, the photo in the column beside the board rocks the same: on a phone, and the full one on a tablet. */
    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun thePhotoBesideTheBoardRocks() {
        show("1-06")
        assertRocked(follow(OpponentLook(Mood.SULKY)))
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-xhdpi")
    fun theFullPhotoBesideTheBoardRocks() {
        show("1-06")
        assertEquals("the full photo", 124, photoSize())
        assertRocked(follow(OpponentLook(Mood.SURPRISED)))
    }

    /** A boss rocks as its own faces change, and not when one face stands for two moods: no code per face. */
    @Test
    @Config(qualifiers = "w412dp-h800dp-xhdpi")
    fun aBossRocksAtEachOfItsFaces() {
        show("1-15")
        assertRocked(follow(OpponentLook(Mood.SURPRISED)))
        assertStill(follow(OpponentLook(Mood.UPSET)), "the boss's one beaten face for surprised and upset")
        assertRocked(follow(OpponentLook(Mood.ATTACKING)))
        assertRocked(follow(OpponentLook(Mood.SMUG)))
    }

    /** With Remove animations on, the face just changes. */
    @Test
    @Config(qualifiers = "w412dp-h800dp-xhdpi")
    fun withAnimationsRemovedThePhotoStaysStill() {
        show("1-06", reduce = true)
        assertStill(follow(OpponentLook(Mood.SURPRISED)), "animations removed")
        assertStill(follow(OpponentLook(Mood.SMUG)), "animations removed")
    }
}
