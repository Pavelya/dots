package io.github.pavelya.dots.ads

import android.app.Activity
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.play.agesignals.AgeSignalsManager
import dots.campaign.Progress
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.MainActivity
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ReviewPrompt
import io.github.pavelya.dots.age.AgeRule
import io.github.pavelya.dots.age.FakeAge
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.ui.screen.BOARD_TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.lang.reflect.Proxy

/**
 * Google's consent form comes over the loading screen, before the title page of a first start,
 * Level 1 or the map, and never over them (docs/design/flows.md, "First launch"), however late Google answers. The whole game opens
 * here, with a made-up Google that answers when the test says so.
 */
@RunWith(RobolectricTestRunner::class)
class ConsentAtStartTest {
    /** Google, as slow as the test wants: asked by [start], it does nothing until the test calls [formArrives] or [over]. */
    private class SlowAds : Ads {
        override val state: StateFlow<AdsState> = MutableStateFlow(AdsState())

        /** The activities that asked, one for each question. */
        val asked = mutableListOf<Activity>()
        private var wait: ConsentWait? = null
        private var answered: () -> Unit = {}

        override fun start(activity: Activity, wait: ConsentWait, answered: () -> Unit) {
            asked += activity
            this.wait = wait
            this.answered = answered
        }

        /** The form has downloaded: true if it opens. */
        fun formArrives(): Boolean = checkNotNull(wait).formMayOpen()

        /** The player has answered the form, or none is needed. */
        fun over() {
            answered()
            checkNotNull(wait).over(stands = true)
        }

        /** Google can't be reached. */
        fun fails() = checkNotNull(wait).over()

        override fun load() = Unit

        override fun show(activity: Activity, shown: () -> Unit, earned: () -> Unit, closed: () -> Unit) = closed()

        override fun choices(activity: Activity) = Unit

        override fun forgetConsent() = Unit
    }

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication
    private val ads = SlowAds()
    private var scenario: ActivityScenario<MainActivity>? = null

    /** The compose clock when the game opened: the loading screen's limit runs on it. */
    private var openedAt = 0L
    private val sinceOpened get() = compose.mainClock.currentTime - openedAt

    private val loading get() = hasContentDescription(app.getString(R.string.loading))
    private val title get() = hasContentDescription(app.getString(R.string.title_spoken))
    private val board = hasTestTag(BOARD_TAG)
    private val map = hasText("Today’s puzzle")

    @Before
    fun `a made-up Google`() {
        app.reviews = ReviewPrompt { }
        app.ads = ads
        // The title page plays only as far as a test steps the clock.
        compose.mainClock.autoAdvance = false
    }

    @After
    fun close() {
        scenario?.close()
    }

    /** Opens the game: a new player's, or with [progress] saved. */
    private fun open(progress: Progress? = null) {
        progress?.let { runBlocking { app.progress.replace(it) } }
        openedAt = compose.mainClock.currentTime
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun shows(what: SemanticsMatcher) = compose.onAllNodes(what).fetchSemanticsNodes().isNotEmpty()

    /**
     * Lets the game run for [millis] on the clock the loading screen waits on, and its files be read
     * meanwhile. The clock moves in whole frames, so it is read each time, not counted.
     */
    private fun pass(millis: Long) {
        val end = compose.mainClock.currentTime + millis
        while (compose.mainClock.currentTime < end) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.mainClock.advanceTimeBy(minOf(100, end - compose.mainClock.currentTime))
            Thread.sleep(5)
            compose.waitForIdle()
        }
    }

    /** Runs the game, a frame at a time, until [done]; the loading screen's clock moves less than 4 seconds. */
    private fun until(what: String, done: () -> Boolean) {
        repeat(240) {
            if (done()) return
            Thread.sleep(20)
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        assertTrue(what, done())
    }

    /** Google has been asked, and the game has read its files: only Google holds the loading screen. */
    private fun waitsForGoogleOnly() = until("Google is asked, the game is loaded") {
        ads.asked.isNotEmpty() && app.games.loaded.value && app.progress.saved.value != null
    }

    private fun onlyLoading(moment: String) {
        assertTrue("$moment: the loading screen shows", shows(loading))
        assertFalse("$moment: no title page", shows(title))
        assertFalse("$moment: no board", shows(board))
        assertFalse("$moment: no map", shows(map))
    }

    private fun google(does: SlowAds.() -> Unit) {
        scenario!!.onActivity { ads.does() }
        compose.waitForIdle()
    }

    private fun formOpens(): Boolean {
        var opens = false
        google { opens = formArrives() }
        return opens
    }

    /** The form comes after 3 seconds and is read for 20: [next] shows only once it is answered. */
    private fun lateForm(next: SemanticsMatcher) {
        waitsForGoogleOnly()
        pass(3_000 - sinceOpened)
        onlyLoading("after 3 seconds")
        assertNull("Level 1 has not begun", app.games.saved(GameMode.CAMPAIGN))
        assertTrue("the form opens", formOpens())
        pass(20_000)
        onlyLoading("while the form is read")
        google { over() }
        until("the game opens once the form is answered") { shows(next) }
        assertFalse("no second form over the game", formOpens())
        until("remembered for the next start") { runBlocking { app.consentStands() } }
    }

    /** Google never answers: [next] shows after the limit, not before, and no form comes over it. */
    private fun noAnswer(next: SemanticsMatcher) {
        waitsForGoogleOnly()
        pass(ConsentWait.LIMIT_MILLIS - 200 - sinceOpened)
        onlyLoading("just before the limit")
        pass(400)
        until("the game opens after the limit") { shows(next) }
        assertFalse("a form that comes now stays away", formOpens())
        pass(1_000)
        assertTrue("the game goes on", shows(next))
    }

    @Test
    fun `a late form comes before the title page and Level 1`() {
        open()
        lateForm(next = title)
        until("Level 1 follows the title page") { shows(board) }
        assertFalse("no form over Level 1", formOpens())
        assertNotNull(app.games.saved(GameMode.CAMPAIGN))
    }

    @Test
    fun `a late form comes before the map`() {
        open(LEVEL_1_PASSED)
        lateForm(next = map)
    }

    @Test
    fun `with no answer the title page opens after the limit and no form comes over it or Level 1`() {
        open()
        noAnswer(next = title)
        until("Level 1 follows the title page") { shows(board) }
        assertFalse("no form over Level 1", formOpens())
    }

    @Test
    fun `with no answer the map opens after the limit and no form comes over it`() {
        open(LEVEL_1_PASSED)
        noAnswer(next = map)
    }

    @Test
    fun `where no form is needed the game opens as soon as Google says so`() {
        open()
        waitsForGoogleOnly()
        pass(1_000)
        onlyLoading("before Google's answer")
        google { over() }
        until("the first start goes on") { shows(title) }
        assertBeforeLimit()
    }

    @Test
    fun `when Google can't be reached the game opens at once and the next start asks again`() {
        open()
        waitsForGoogleOnly()
        google { fails() }
        until("the first start goes on") { shows(title) }
        assertBeforeLimit()
        assertFalse(runBlocking { app.consentStands() })
    }

    @Test
    fun `a player under 13 is not held and is never asked`() {
        app.ageSignals = { FakeAge.AGE_0_12.manager() }
        open()
        until("the first start goes on") { shows(title) }
        assertBeforeLimit()
        assertEquals(AgeRule.CHILD, app.age.value)
        assertEquals("Google is not asked", 0, ads.asked.size)
    }

    @Test
    fun `a returning player whose answer stands is not held`() {
        returning()
        app.ageSignals = { silentPlay() }
        open(LEVEL_1_PASSED)
        until("the map opens") { shows(map) }
        assertBeforeLimit()
        assertEquals("Google Play has not answered yet", AgeRule.ASKING, app.age.value)
    }

    @Test
    fun `a returning player's new form doesn't come over the map`() {
        returning()
        open(LEVEL_1_PASSED)
        until("the map opens") { shows(map) }
        until("Google is asked") { ads.asked.isNotEmpty() }
        assertFalse(formOpens())
    }

    @Test
    fun `turning the phone while the form is awaited asks again for the new screen`() {
        open()
        waitsForGoogleOnly()
        turn()
        onlyLoading("after the turn")
        assertTrue(formOpens())
        // Turned with the form open: Google's form closes with the old screen, and comes again.
        turn()
        onlyLoading("after the second turn")
        assertTrue(formOpens())
        google { over() }
        until("the first start goes on") { shows(title) }
    }

    /** Turns the phone, and waits until Google is asked for the new activity. */
    private fun turn() {
        val before = ads.asked.size
        scenario!!.recreate()
        until("asked again") { ads.asked.size > before }
        assertFalse("for the activity now on the screen", ads.asked.last().isDestroyed)
    }

    /** Google Play, never answering a question about the player's age. */
    private fun silentPlay() = Proxy.newProxyInstance(AgeSignalsManager::class.java.classLoader, arrayOf(AgeSignalsManager::class.java)) { _, _, _ ->
        TaskCompletionSource<Any>().task
    } as AgeSignalsManager

    /** The answer was given in an earlier start. */
    private fun returning() {
        app.consentWait.over(stands = true)
        until("remembered") { runBlocking { app.consentStands() } }
    }

    private fun assertBeforeLimit() = assertTrue("opened after $sinceOpened ms, before the limit", sinceOpened < ConsentWait.LIMIT_MILLIS)

    private companion object {
        val LEVEL_1_PASSED = Progress(mapOf("1-1" to 1))
    }
}
