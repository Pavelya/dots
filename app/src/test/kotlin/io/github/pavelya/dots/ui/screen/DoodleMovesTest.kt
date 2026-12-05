package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.Level
import dots.campaign.Progress
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.motion.DoodleMove
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The doodles on the map move and answer a tap (motion.md, "A map that comes alive"; V-34): a tap
 * plays a picture's move once, a light doodle wakes once per visit as it scrolls into view, never
 * more than two on their own, nothing with animations removed, a stop wins a tap near it, and the
 * map's rows never compose again while a move plays. Frames of every world's doodles caught in
 * their moves are in app/src/test/screenshots (`map_doodles_*`), recorded in CI (CLAUDE.md,
 * "Recording screenshots"); compare them with docs/design/motion/alive-tap-light.gif.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class DoodleMovesTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var doodles: DoodleMoves
    private var opened: Level? = null

    /** How many times the map's rows with pictures have composed. */
    private var composed = 0

    private val actions = MapActions(onLevel = { opened = it }, onDaily = {}, onPlay = {}, onRules = {}, onStats = {}, onShop = {}, onSettings = {})

    private fun show(start: Progress, reduce: Boolean = false) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides reduce, LocalRowComposed provides { composed++ }) {
                DotsTheme {
                    Surface {
                        doodles = rememberDoodleMoves()
                        MapScreen(Campaign.map(start), actions, doodles = doodles)
                    }
                }
            }
        }
        repeat(3) { settle() }
    }

    /**
     * Lets the map see a change made outside it (a scroll, a touch) and draws a frame. The phone's
     * main thread sends the snapshot's news; the test's clock does not.
     */
    private fun settle() {
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    /** [ms] of frames, each one settled. */
    private fun frames(ms: Long, each: () -> Unit = {}) {
        val end = compose.mainClock.currentTime + ms
        while (compose.mainClock.currentTime < end) {
            settle()
            each()
        }
    }

    /** Every level up to and including [last] passed with 3 stars, and no chest opened. */
    private fun through(last: Level): Progress =
        Progress(Campaign.levels.takeWhile { it != last }.associate { it.code to 3 } + (last.code to 3))

    /** The doodle of [world] drawn with the picture [light], first in its list. */
    private fun doodle(world: Int, light: Int): Doodle = MapPages.of(world)!!.doodles.first { it.picture.light == light }

    private fun boxOf(key: Any, least: Boolean = false): Rect? =
        doodles.boxOf(key, compose.density, if (least) DoodleMoves.TAP_SIZE else 0.dp)

    /** Where [key] is, on the screen; it must be. */
    private fun shown(key: Any, least: Boolean = false): Rect = boxOf(key, least) ?: throw AssertionError("$key is not on the screen")

    private fun tap(at: Offset) {
        compose.onRoot().performTouchInput { click(at) }
        settle()
    }

    private val header get() = with(compose.density) { 124.dp.toPx() }
    private val screen get() = compose.onRoot().fetchSemanticsNode().size.height.toFloat()

    /** The pictures on the screen now in full, below the header. */
    private fun inView(): Set<Any> = doodles.onScreen().map { it.first }.filter { key ->
        val box = boxOf(key) ?: return@filter false
        box.top >= header && box.bottom <= screen
    }.toSet()

    /** A finger drags the path [steps] times by [by] px, a frame each, and rests [rest] ms before it lifts. */
    private fun drag(steps: Int, by: Float, rest: Long = 0, each: () -> Unit = {}) {
        compose.onRoot().performTouchInput { down(Offset(width * 0.5f, height * 0.5f)) }
        settle()
        repeat(steps) {
            compose.onRoot().performTouchInput { moveBy(Offset(0f, by)) }
            settle()
            each()
        }
        frames(rest, each)
        compose.onRoot().performTouchInput { up() }
        settle()
    }

    /** 1-8 next: the round tree at 1-8 is on the screen. */
    private val midWorld get() = through(Campaign.level(1, 7))

    @Test
    fun `a tap plays the doodle's move once, and a tap during it does nothing`() {
        show(midWorld)
        val tree = doodle(1, R.drawable.map_world_1_nature_tree)
        val box = shown(tree)
        tap(box.center)
        assertEquals(1, doodles.moving)
        assertEquals(0, doodles.onTheirOwn)
        frames(400)
        val into = doodles.time(tree)
        assertTrue("the tree sways: $into ms", into > 300f)
        tap(box.center)
        assertTrue("a tap during the move does not start it again", doodles.time(tree) > into)
        frames((DoodleMove.SWAY.length - into).toLong() + 50)
        assertEquals(-1f, doodles.time(tree))
        frames(3_000) { assertEquals("the move plays once", 0, doodles.moving) }
        assertNull(opened)
    }

    @Test
    fun `a doodle takes taps on its box grown to 32 dp, and a heavy one only gives`() {
        show(Progress.NONE)
        // The start picture, a flag, and the hill beside it: both only give a little.
        val flag = MapPages.of(1)!!.start
        val hill = doodle(1, R.drawable.map_world_1_nature_hill)
        for (key in listOf(flag, hill)) {
            tap(shown(key).center)
            assertTrue("$key gives under a tap", doodles.time(key) >= 0f)
        }
        frames(300)
        assertEquals(0, doodles.moving)
        // A small grass tuft takes taps just outside its picture.
        val grass = doodle(1, R.drawable.map_world_1_nature_grass_short)
        val picture = shown(grass)
        val grown = shown(grass, least = true)
        assertTrue("its picture is under 32 dp wide", picture.width < grown.width)
        tap(Offset((grown.left + picture.left) / 2, grown.center.y))
        assertTrue("the grass sways", doodles.time(grass) >= 0f)
        assertNull("a doodle opens nothing", opened)
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-xhdpi")
    fun `a tap near a stop opens the stop, and the doodle beside it stays still`() {
        // On a 320 dp phone the grass tuft by 1-14 grows into 1-14's 56 dp target.
        show(through(Campaign.level(1, 13)))
        val grass = MapPages.of(1)!!.doodles.first { it.level == 14 && it.picture.light == R.drawable.map_world_1_nature_grass_small }
        val grown = shown(grass, least = true)
        val stop = compose.onNodeWithContentDescription("Level 1-14", substring = true).fetchSemanticsNode().boundsInRoot
        assertTrue("the grass's box ($grown) reaches into 1-14's target ($stop)", grown.overlaps(stop))
        tap(grown.intersect(stop).center)
        assertEquals(Campaign.level(1, 14), opened)
        assertEquals(-1f, doodles.time(grass))
        // Away from the stop, the same tuft sways.
        opened = null
        tap(Offset((grown.left + stop.left) / 2, grown.center.y))
        assertTrue("the grass sways", doodles.time(grass) >= 0f)
        assertNull(opened)
    }

    @Test
    fun `a light doodle wakes once as it scrolls into view, and one on the screen as the map shows does not`() {
        show(midWorld)
        val atFirst = inView()
        assertTrue("some pictures are in view: ${doodles.onScreen()}", atFirst.isNotEmpty())
        frames(2_000)
        assertEquals("nothing moves as the map shows", 0, doodles.moving)
        // Up the path and back down, twice.
        repeat(2) {
            drag(16, 40f, rest = 2_000)
            drag(16, -40f, rest = 2_000)
        }
        val woken = doodles.woken
        assertTrue("doodles woke as they came into view", woken.isNotEmpty())
        assertEquals("each woke at most once: $woken", woken.distinct(), woken)
        for (key in woken) {
            assertTrue("$key was on the screen as the map showed", key !in atFirst)
            assertTrue("$key is light", (key as Doodle).picture.move!!.wakes)
        }
    }

    @Test
    fun `a fast scroll never has more than 2 doodles moving on their own, and skips the rest`() {
        show(midWorld)
        var most = 0
        drag(40, 120f) { most = maxOf(most, doodles.onTheirOwn) }
        frames(2_000) { most = maxOf(most, doodles.onTheirOwn) }
        assertEquals("at most 2 move on their own", DoodleMoves.AT_ONCE, most)
        assertTrue("a third is skipped, not queued: ${doodles.skipped}", doodles.skipped > 0)
        assertEquals(0, doodles.moving)
    }

    @Test
    fun `with animations removed nothing moves, under a tap or a scroll`() {
        show(midWorld, reduce = true)
        val tree = doodle(1, R.drawable.map_world_1_nature_tree)
        tap(shown(tree).center)
        drag(16, 40f) { assertEquals(0, doodles.moving) }
        frames(1_000) { assertEquals(0, doodles.moving) }
        assertTrue(doodles.woken.isEmpty())
        assertNull(opened)
    }

    @Test
    fun `the map's rows compose 0 times while a move plays`() {
        show(midWorld)
        frames(500)
        val before = composed
        assertTrue("the rows were counted", before > 0)
        val tree = doodle(1, R.drawable.map_world_1_nature_tree)
        tap(shown(tree).center)
        var moved = 0
        frames(1_000) { if (doodles.time(tree) > 0f) moved++ }
        assertTrue("the tree moved over several frames: $moved", moved > 10)
        assertEquals("rows composed while the tree swayed", before, composed)
        // Woken by a scroll that has stopped: the moves still play, and nothing composes.
        drag(9, 40f, rest = 150)
        assertTrue("a doodle woke near the end of the scroll", doodles.onTheirOwn > 0)
        val rested = composed
        frames(1_600)
        assertEquals(0, doodles.moving)
        assertEquals("rows composed while woken doodles moved", rested, composed)
    }

    /**
     * Each world's map with every picture in view tapped one after another, caught 200 ms after the
     * first tap: the sways near their first swing, the press back up, the rest on their way.
     */
    @Test
    fun framesOfTheMoves() {
        var world by mutableIntStateOf(1)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DotsTheme {
                Surface {
                    key(world) {
                        doodles = rememberDoodleMoves()
                        MapScreen(Campaign.map(through(Campaign.level(world, 7))), actions, doodles = doodles)
                    }
                }
            }
        }
        repeat(3) { settle() }
        for (number in Campaign.worlds.map { it.number }.filter { MapPages.of(it) != null }) {
            compose.runOnUiThread {
                world = number
                Snapshot.sendApplyNotifications()
            }
            frames(2_000)
            val start = compose.mainClock.currentTime
            for (key in inView()) tap(shown(key).center)
            assertTrue("World $number: pictures move", doodles.moving > 0)
            frames(200 - (compose.mainClock.currentTime - start))
            compose.onRoot().captureRoboImage("src/test/screenshots/map_doodles_world_$number.png")
        }
    }
}
