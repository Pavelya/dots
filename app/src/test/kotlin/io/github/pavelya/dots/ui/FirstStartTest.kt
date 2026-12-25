package io.github.pavelya.dots.ui

import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import dots.campaign.Campaign
import dots.campaign.Progress
import dots.engine.Player
import dots.engine.Pos
import dots.engine.areas
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.MainActivity
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ReviewPrompt
import io.github.pavelya.dots.audio.Audio
import io.github.pavelya.dots.audio.Effect
import io.github.pavelya.dots.audio.Sounding
import io.github.pavelya.dots.audio.Track
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.haptics.Buzz
import io.github.pavelya.dots.haptics.Haptics
import io.github.pavelya.dots.ui.board.BoardGeometry
import io.github.pavelya.dots.ui.board.TitleCapture
import io.github.pavelya.dots.ui.motion.Cues
import io.github.pavelya.dots.ui.motion.FirstStart
import io.github.pavelya.dots.ui.screen.BOARD_TAG
import io.github.pavelya.dots.ui.screen.TITLE_LEAVING_TAG
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Collections

/**
 * The very first start (docs/design/first-start.md): the title page plays once between the loading
 * screen and Level 1, on the whole game. The clock moves only a frame at a time, by [frame]. That
 * the consent form comes before it is in ConsentAtStartTest, and a restored game in RestoredGameTest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class FirstStartTest {
    /** Notes the music asked for, and each effect with the time it started on the test clock. */
    private inner class Recorder : Audio {
        val effects: MutableList<Pair<Effect, Long>> = Collections.synchronizedList(ArrayList())
        val tracks: MutableList<Track?> = Collections.synchronizedList(ArrayList())

        @Volatile
        var faded = 0

        override fun play(effect: Effect, rate: Float, file: String, share: Float): Sounding {
            effects += effect to compose.mainClock.currentTime
            return Sounding { faded++ }
        }

        override fun music(track: Track?) {
            tracks += track
        }

        override fun settings(sound: Boolean, musicVolume: Int, effectsVolume: Int) = Unit
        override fun onScreen(shown: Boolean) = Unit
    }

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication
    private val audio = Recorder()
    private val buzzes: MutableList<Buzz> = Collections.synchronizedList(ArrayList())
    private var scenario: ActivityScenario<MainActivity>? = null

    private val title get() = hasContentDescription("Pinfold. Ring their dots before they ring yours.")
    private val board = hasTestTag(BOARD_TAG)
    private val leaving = hasTestTag(TITLE_LEAVING_TAG)
    private val map get() = hasContentDescription("Level 1-2, next")

    @Before
    fun `a quiet phone`() {
        app.reviews = ReviewPrompt { }
        app.audio = audio
        app.haptics = object : Haptics {
            override fun buzz(buzz: Buzz) {
                buzzes += buzz
            }

            override fun settings(vibration: Boolean) = Unit
        }
        compose.mainClock.autoAdvance = false
    }

    @After
    fun close() {
        scenario?.close()
    }

    private fun open() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    private val now get() = compose.mainClock.currentTime
    private val moves get() = app.games.saved(GameMode.CAMPAIGN)?.record?.actions.orEmpty()

    private fun shows(what: SemanticsMatcher) = compose.onAllNodes(what).fetchSemanticsNodes().isNotEmpty()

    private fun frame() {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private fun until(what: String, done: () -> Boolean) {
        repeat(500) {
            if (done()) return
            Thread.sleep(5)
            frame()
        }
        assertTrue(what, done())
    }

    private fun pass(millis: Long) {
        val end = now + millis
        while (now < end) frame()
    }

    /** Opens the game as a new player and stops at the title page's first frame; the time it came. */
    private fun openTitle(): Long {
        open()
        until("the title page shows") { shows(title) }
        assertFalse("no board under it", shows(board))
        return now
    }

    /** [actual] ms is [expected], give or take the few frames the clock moves in. */
    private fun near(what: String, expected: Float, actual: Long) =
        assertTrue("$what: after $actual ms, not $expected", actual in (expected.toLong() - 40)..(expected.toLong() + 90))

    /** Opens the game and runs it until [next]: the title page must not show on the way. */
    private fun opensWithoutTitle(next: SemanticsMatcher) {
        open()
        until("the game opens") {
            assertFalse("no title page", shows(title))
            shows(next)
        }
        assertFalse("nothing fades over it", shows(leaving))
    }

    /** The drag that wins Level 1: to the point under the computer's dot. */
    private fun dragToTheClosingPoint() = compose.onNodeWithTag(BOARD_TAG).performTouchInput {
        val points = BoardGeometry(7, 7, width.toFloat(), height.toFloat())
        down(points.center(0, 0))
        moveTo(points.center(3, 4))
        up()
    }

    @Test
    fun `the first start plays the title page once, then Level 1 after 3800 ms`() {
        val start = openTitle()
        assertTrue("saved before it starts", runBlocking { app.settings.settings.first() }.titleShown)
        until("Level 1 comes") { shows(board) }
        near("Level 1 starts to fade in", FirstStart.SITS, now - start)
        assertTrue("under the title page", shows(leaving))
        until("the title page has gone") { !shows(leaving) }
        near("Level 1 is on the screen", FirstStart.LEVEL, now - start)
        assertEquals("the title page places nothing", 0, moves.size)

        scenario!!.close()
        opensWithoutTitle(next = board)
    }

    @Test
    fun `closing the game during the title page counts, and Back closes it`() {
        openTitle()
        pass(500)
        scenario!!.onActivity {
            it.onBackPressedDispatcher.onBackPressed()
            assertTrue("Back closes the game", it.isFinishing)
        }
        scenario!!.close()
        opensWithoutTitle(next = board)
    }

    @Test
    fun `a saved game of Level 1 opens with no title page`() {
        app.games.start(levelGame(Campaign.levels.first(), threatHighlight = false, now = 0))
        opensWithoutTitle(next = board)
    }

    @Test
    fun `a player past Level 1 gets the map with no title page`() {
        runBlocking { app.progress.replace(Progress(mapOf("1-1" to 1))) }
        opensWithoutTitle(next = map)
    }

    @Test
    fun `a tap shows Level 1 at once and is not a move, and stops the sounds but not the music`() {
        openTitle()
        pass(1_000)
        val played = audio.effects.size
        assertEquals("the blue dot and three red ones", 4, played)
        compose.onNode(title).performTouchInput { click() }
        val tapped = now
        until("Level 1 comes") { shows(board) }
        assertTrue("at once: after ${now - tapped} ms", now - tapped <= 80)
        assertFalse("with no fade", shows(leaving))
        pass(2_000)
        assertEquals("the tap is not a move", 0, moves.size)
        assertEquals("no more of the title's sounds", played, audio.effects.size)
        assertEquals("those playing fade out", played, audio.faded)
        assertEquals("the music runs on", listOf(null, Track.NOTEBOOK), audio.tracks.toList())
    }

    @Test
    fun `a touch while Level 1 fades in shows it at once and is not a move`() {
        openTitle()
        until("Level 1 comes") { shows(board) }
        frame()
        assertTrue(shows(leaving))
        dragToTheClosingPoint()
        repeat(3) { frame() }
        assertFalse("Level 1 is on the screen", shows(leaving))
        pass(1_000)
        assertEquals("not a move", 0, moves.size)

        dragToTheClosingPoint()
        until("the next one is a move") { moves.isNotEmpty() || app.games.saved(GameMode.CAMPAIGN) == null }
    }

    @Test
    fun `the title's dots sound as they land, the ring as it closes, the music runs into Level 1, and nothing vibrates`() {
        val start = openTitle()
        until("Level 1 comes") { shows(board) }
        until("the title page has gone") { !shows(leaving) }
        val cues = Cues.firstStart(still = false)
        val heard = audio.effects.toList()
        assertEquals(cues.map { it.effect }, heard.map { it.first })
        for ((cue, sound) in cues.zip(heard)) near(cue.effect.name, cue.at, sound.second - start)
        assertEquals("one track, without a break", listOf(null, Track.NOTEBOOK), audio.tracks.toList())
        assertEquals("no vibration", 0, buzzes.size)
    }

    @Test
    fun `with animations removed the finished page stays 2 seconds and Level 1 replaces it, with music only`() {
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val start = openTitle()
        until("Level 1 comes") { shows(board) }
        near("Level 1", FirstStart.STILL, now - start)
        assertFalse("with no fade", shows(leaving))
        assertEquals("no effects", 0, audio.effects.size)
        assertEquals(listOf(null, Track.NOTEBOOK), audio.tracks.toList())
    }

    @Test
    fun `with TalkBack the page stays 5 seconds, and a double tap skips it`() {
        shadowOf(app.getSystemService(AccessibilityManager::class.java)).setTouchExplorationEnabled(true)
        openTitle()
        pass(4_800)
        assertTrue("the page still stays", shows(title))
        assertFalse(shows(board))
        // TalkBack's double tap is the page's click action.
        compose.onNode(title).performSemanticsAction(SemanticsActions.OnClick)
        repeat(5) { frame() }
        assertTrue("Level 1 comes at once", shows(board))
        assertFalse(shows(leaving))
    }

    @Test
    fun `a phone turned during the title page plays it on from where it was`() {
        val start = openTitle()
        pass(2_000)
        val played = audio.effects.size
        scenario!!.recreate()
        until("the title page is back") { shows(title) }
        until("Level 1 comes") { shows(board) }
        assertTrue("not from the beginning: after ${now - start} ms", now - start < FirstStart.SITS + 400)
        assertEquals("no sound twice", played, audio.effects.size)
    }

    @Test
    fun `the title page's dots stand where Level 1 has them, and the fourth makes the capture it asks for`() {
        val opening = Campaign.levels.first().newGame()
        val dx = opening.width / 2 - TitleCapture.BLUE.x
        val dy = opening.height / 2 - TitleCapture.BLUE.y
        fun inLevel(x: Int, y: Int) = Pos(x + dx, y + dy)
        assertEquals(Player.BLUE, opening.ownerAt(inLevel(TitleCapture.BLUE.x, TitleCapture.BLUE.y)))
        val reds = TitleCapture.REDS.map { inLevel(it.x, it.y) }
        assertEquals("three are there", List(3) { Player.RED }, reds.take(3).map { opening.ownerAt(it) })
        val area = opening.play(reds.last()).state.areas().single()
        assertEquals(TitleCapture.AREA.ring.map { inLevel(it.x, it.y) }, area.ring)
        assertEquals(TitleCapture.AREA.region.map { inLevel(it.x, it.y) }, area.region)
    }
}
