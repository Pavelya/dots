package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.Chest
import dots.campaign.Level
import dots.campaign.Progress
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.MapNudge
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The map points the way (motion.md, "A map that comes alive"; V-35): the calls on arrival, one at
 * a time and only those that apply, and the nudge when the map sits still, at 6 s and 16 s and
 * then never until a touch. Frames of the calls, named after their time from the map showing, are
 * in app/src/test/screenshots, recorded in CI (CLAUDE.md, "Recording screenshots"); compare them
 * with docs/design/motion/alive-arrive-light.gif.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class MapCallsTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var calls: MapCalls
    private var progress by mutableStateOf(Progress.NONE)
    private var arrival by mutableStateOf<MapArrival?>(null)
    private var covered by mutableStateOf(false)

    /** Each new round shows the map afresh, as when it comes back from another screen. */
    private var round by mutableIntStateOf(0)
    private var arrived = 0

    /** The time the map showed, on the test's clock. */
    private var shown = 0L

    private val actions = MapActions(onLevel = {}, onDaily = {}, onPlay = {}, onRules = {}, onStats = {}, onShop = {}, onSettings = {})

    private fun show(start: Progress, coming: MapArrival? = null, reduce: Boolean = false, unlock: Unlock? = null) {
        progress = start
        arrival = coming
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides reduce) {
                DotsTheme {
                    Surface {
                        key(round) {
                            calls = rememberMapCalls()
                            MapScreen(
                                Campaign.map(progress),
                                actions,
                                unlock = unlock,
                                covered = covered,
                                arrival = arrival,
                                onArrived = { arrived++; arrival = null },
                                calls = calls,
                            )
                        }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        shown = compose.mainClock.currentTime
    }

    /** Shows [start] again with a new [coming] arrival, as the app does after the map was left. */
    private fun again(start: Progress, coming: MapArrival?) {
        progress = start
        arrival = coming
        round++
        settle()
        shown = compose.mainClock.currentTime
    }

    /**
     * Lets the map see a change made outside it (the test's state, a touch's count) and draws a
     * frame. The phone's main thread sends the snapshot's news; the test's clock does not.
     */
    private fun settle() {
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    /** Steps the clock to [ms] after the map showed. */
    private fun at(ms: Long) {
        val now = compose.mainClock.currentTime - shown
        check(ms >= now) { "$ms ms is before $now ms" }
        compose.mainClock.advanceTimeBy(ms - now, ignoreFrameDuration = true)
    }

    /** A finger down and up on the map's left margin, away from the path and the notes. */
    private fun touch() {
        compose.onRoot().performTouchInput {
            down(Offset(width * 0.05f, height * 0.4f))
            up()
        }
        settle()
    }

    /** Every level up to and including [last] passed with 3 stars, and no chest opened. */
    private fun through(last: Level): Progress =
        Progress(Campaign.levels.takeWhile { it != last }.associate { it.code to 3 } + (last.code to 3))

    /** Level 1-10 passed and its chest not opened: 1-11 is next, with the ready chest right below it. */
    private val chestReady = through(Campaign.level(1, 10))

    /** Passed through 1-7: 1-8 is next, and no chest is ready. */
    private val midWorld = through(Campaign.level(1, 7))

    private fun nudgesAt(times: List<Long>, count: (Long) -> Int) {
        for (time in times) {
            at(time)
            assertEquals("nudges at $time ms", count(time), calls.nudges)
        }
    }

    @Test
    fun `without a touch the next level is circled again at 6 s and at 16 s, and then never`() {
        show(midWorld)
        nudgesAt(listOf(5_900, 6_100, 15_900, 16_100, 40_000, 60_000)) { t -> if (t < 6_000) 0 else if (t < 16_000) 1 else 2 }
    }

    @Test
    fun `a touch starts the count again`() {
        show(midWorld)
        at(4_000)
        touch()
        val touched = compose.mainClock.currentTime - shown
        nudgesAt(listOf(6_100, touched + 5_900, touched + 6_100, touched + 15_900, touched + 16_100, touched + 40_000)) { t ->
            if (t < touched + 6_000) 0 else if (t < touched + 16_000) 1 else 2
        }
        // After the second nudge the map waits for a touch; one starts the count again.
        touch()
        val second = compose.mainClock.currentTime - shown
        nudgesAt(listOf(second + 5_900, second + 6_100)) { t -> if (t < second + 6_000) 2 else 3 }
    }

    @Test
    fun `nothing nudges under a note, and the count starts when it closes`() {
        covered = true
        show(midWorld)
        at(30_000)
        assertEquals(0, calls.nudges)
        covered = false
        settle()
        val closed = compose.mainClock.currentTime - shown
        nudgesAt(listOf(closed + 5_900, closed + 6_100)) { t -> if (t < closed + 6_000) 0 else 1 }
        // A lock note over the map is a note too.
        compose.onNodeWithContentDescription("Level 1-9, locked").performClick()
        settle()
        val noted = compose.mainClock.currentTime - shown
        at(noted + 30_000)
        assertEquals(1, calls.nudges)
    }

    @Test
    fun `with animations removed nothing nudges and the calls are over at once`() {
        show(chestReady, MapArrival(puzzle = true), reduce = true)
        at(100)
        assertNotNull(calls.arrival)
        assertFalse(calls.calling)
        at(60_000)
        assertEquals(0, calls.nudges)
    }

    @Test
    fun `on arrival the next level, the ready chest and Today's puzzle call one after another, then the map is still`() {
        show(chestReady, MapArrival(puzzle = true))
        at(50)
        val made = calls.arrival
        assertNotNull("the calls start as the map shows", made)
        assertEquals(1, arrived)
        assertEquals(300f, made!!.nextAt)
        assertEquals(900f, made.chestAt)
        assertEquals(1700f, made.puzzleAt)
        assertTrue(calls.calling)
        at(2_450)
        assertFalse(calls.calling)
        // The count to the nudge starts once the calls are over.
        nudgesAt(listOf(2_400 + 5_900, 2_400 + 6_150)) { t -> if (t < 2_400 + 6_000) 0 else 1 }
    }

    @Test
    fun `a call that does not apply is skipped, as with no chest ready or the puzzle played`() {
        show(midWorld, MapArrival(puzzle = false))
        at(50)
        val made = calls.arrival!!
        assertEquals(300f, made.nextAt)
        assertNull(made.chestAt)
        assertNull(made.puzzleAt)
        assertEquals(600f, made.length)
        // A ready chest out of view does not call either: 1-10's, with 2-5 next.
        again(through(Campaign.levels.first { it.world == 2 && it.number == 4 }), MapArrival(puzzle = true))
        at(50)
        val far = calls.arrival!!
        assertNull(far.chestAt)
        assertEquals(900f, far.puzzleAt)
    }

    @Test
    fun `a touch ends the calls at once`() {
        show(chestReady, MapArrival(puzzle = true))
        at(1_000)
        assertTrue(calls.calling)
        touch()
        assertFalse(calls.calling)
    }

    @Test
    fun `without an arrival nothing calls, as back from Settings`() {
        show(midWorld)
        at(3_000)
        assertNull(calls.arrival)
        assertEquals(0, arrived)
    }

    @Test
    fun `after a passed level the unlock plays and nothing calls`() {
        val level7 = Campaign.level(1, 7)
        val unlock = Unlock(level7, starsBefore = 0, stars = 2, next = Campaign.level(1, 8), worldOpens = false)
        show(midWorld, MapArrival(puzzle = true), unlock = unlock)
        at(50)
        assertEquals(1, arrived)
        assertNull(calls.arrival)
    }

    @Test
    fun `the calls read the next level and the chest from any world's map`() {
        show(Progress.NONE, MapArrival(puzzle = false))
        at(50)
        assertNotNull("level 1-1 is circled again", calls.arrival?.nextAt)
        for (world in Campaign.worlds) {
            val last = Campaign.levels.filter { it.world < world.number }.lastOrNull() ?: continue
            again(through(last), MapArrival(puzzle = false))
            at(50)
            assertNotNull("world ${world.number}'s first level is circled again", calls.arrival?.nextAt)
        }
        val inWorld = Campaign.chests.filter { Campaign.after(it.after)?.world == it.after.world }
        assertTrue(inWorld.map { it.after.world }.distinct().size > 1)
        for (chest: Chest in inWorld) {
            again(through(chest.after), MapArrival(puzzle = false))
            at(50)
            assertNotNull("the chest after ${chest.after.code} rattles", calls.arrival?.chestAt)
            assertNotNull("the level after ${chest.after.code} is circled again", calls.arrival?.nextAt)
        }
    }

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")

    /**
     * Frames of the calls on arrival (alive-arrive-light.gif), with 1-11 next and the chest after 1-10
     * ready: the ring and "next!" half drawn again, the chest at +5°, Today's puzzle lifted and
     * squashed, and the nudge 6 s after the calls.
     */
    @Test
    fun framesOfTheCalls() {
        show(chestReady, MapArrival(puzzle = true))
        for (time in listOf(450L, 1_075L, 1_910L, 2_400L)) {
            at(time)
            capture("map_calls_$time")
        }
        at(2_400 + MapNudge.STILL.toLong() + 150)
        assertEquals(1, calls.nudges)
        capture("map_calls_nudge")
    }
}
