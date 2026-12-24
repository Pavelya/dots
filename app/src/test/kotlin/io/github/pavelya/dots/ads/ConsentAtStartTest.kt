package io.github.pavelya.dots.ads

import android.app.Activity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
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
 * Google's consent form comes over the loading screen, before Level 1 or the map, and never over
 * them (docs/design/flows.md, "First launch"), however late Google answers. The whole game opens
 * here, with a made-up Google that answers when the test says so.
 */
@RunWith(RobolectricTestRunner::class)
class ConsentAtStartTest {
    /** Google, as slow as the test wants: asked by [start], it does nothing until the test calls [formArrives] or [over]. */
    private class SlowAds : Ads {
        override val state: StateFlow<AdsState> = MutableStateFlow(AdsState())

        /** The activities that asked, one for each question. */
        val asked = mutableListOf<Activity>()
        private var answered: () -> Unit = {}

        override fun start(activity: Activity, answered: () -> Unit) {
            asked += activity
            this.answered = answered
        }

        /** The form has downloaded: true if it opens. */
        fun formArrives(): Boolean = true // loadAndShowConsentFormIfRequired shows it wherever the player is

        /** The player has answered the form, or none is needed. */
        fun over() {
            answered()
        }

        /** Google can't be reached. */
        fun fails() = Unit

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
    private val board = hasTestTag(BOARD_TAG)
    private val map = hasText("Today’s puzzle")

    @Before
    fun `a made-up Google`() {
        app.reviews = ReviewPrompt { }
        app.ads = ads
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

    /** Lets the game run for [millis] on the clock the loading screen waits on, and its files be read meanwhile. */
    private fun pass(millis: Long) {
        repeat((millis / 100).toInt()) {
            compose.mainClock.advanceTimeBy(100)
            Thread.sleep(10)
            compose.waitForIdle()
        }
    }

    /** Runs the game, a frame at a time, until [done]; the loading screen's clock moves less than 4 seconds. */
    private fun until(what: String, done: () -> Boolean) {
        repeat(240) {
            if (done()) return
            Thread.sleep(20)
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
    }

    /** Google never answers: [next] shows after the limit, not before, and no form comes over it. */
    private fun noAnswer(next: SemanticsMatcher) {
        waitsForGoogleOnly()
        pass(5_000L - 200 - sinceOpened)
        onlyLoading("just before the limit")
        pass(400)
        until("the game opens after the limit") { shows(next) }
        assertFalse("a form that comes now stays away", formOpens())
        pass(1_000)
        assertTrue("the game goes on", shows(next))
    }

    @Test
    fun `a late form comes before Level 1`() {
        open()
        lateForm(next = board)
        assertNotNull(app.games.saved(GameMode.CAMPAIGN))
    }

    @Test
    fun `a late form comes before the map`() {
        open(LEVEL_1_PASSED)
        lateForm(next = map)
    }

    @Test
    fun `with no answer Level 1 opens after the limit and no form comes over it`() {
        open()
        noAnswer(next = board)
    }

    @Test
    fun `with no answer the map opens after the limit and no form comes over it`() {
        open(LEVEL_1_PASSED)
        noAnswer(next = map)
    }

    private companion object {
        val LEVEL_1_PASSED = Progress(mapOf("1-1" to 1))
    }
}
