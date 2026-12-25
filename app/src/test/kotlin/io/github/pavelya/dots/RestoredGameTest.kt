package io.github.pavelya.dots

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.os.Looper
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.play.agesignals.AgeSignalsManager
import dots.campaign.Progress
import io.github.pavelya.dots.ads.Ads
import io.github.pavelya.dots.ads.AdsState
import io.github.pavelya.dots.ads.ConsentWait
import io.github.pavelya.dots.age.AgeRule
import io.github.pavelya.dots.age.FakeAge
import io.github.pavelya.dots.ui.screen.BOARD_TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import java.io.File
import java.lang.reflect.Proxy
import java.time.Duration

/**
 * Android ends the game's process in the background, and the player comes back through the recent
 * apps: the screen they left returns in a new process, with no loading screen. Google Play's age
 * question, the ads and Analytics must start there too, and no consent form may open over the game.
 *
 * Each test opens the game, saves its screen as Android does, and restores it with a new
 * [DotsApplication] that reads a copy of the first one's files ([restoreInNewProcess]).
 */
@RunWith(RobolectricTestRunner::class)
class RestoredGameTest {
    /** Google's ads and consent form, which do nothing until the test says so. */
    private class SlowAds : Ads {
        override val state: StateFlow<AdsState> = MutableStateFlow(AdsState())

        /** The activities that asked, one for each start. */
        val starts = mutableListOf<Activity>()
        private var wait: ConsentWait? = null
        private var answered: () -> Unit = {}

        override fun start(activity: Activity, wait: ConsentWait, answered: () -> Unit) {
            starts += activity
            this.wait = wait
            this.answered = answered
        }

        /** The form has downloaded: true if it opens. Too late, the next start must ask again. */
        fun formArrives(): Boolean = checkNotNull(wait).let { wait -> wait.formMayOpen().also { if (!it) wait.over(stands = false) } }

        /** Google has the player's answer from before, or none is needed. */
        fun settled() {
            answered()
            checkNotNull(wait).over(stands = true)
        }

        override fun load() = Unit

        override fun show(activity: Activity, shown: () -> Unit, earned: () -> Unit, closed: () -> Unit) = closed()

        override fun choices(activity: Activity) = Unit

        override fun forgetConsent() = Unit
    }

    /** What a new process finds on the phone: the same installation, with its files in [files]. */
    private class NewProcess(phone: Context, private val files: File) : ContextWrapper(phone) {
        var app: Context? = null

        override fun getApplicationContext(): Context = app ?: super.getApplicationContext()

        override fun getFilesDir(): File = files
    }

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication
    private lateinit var screen: ActivityController<MainActivity>

    // What the new process does.
    private val ads = SlowAds()
    private val collection = mutableListOf<Boolean>()
    private var ageQuestions = 0

    private val loading get() = hasContentDescription(app.getString(R.string.loading))
    private val title get() = hasContentDescription(app.getString(R.string.title_spoken))
    private val board = hasTestTag(BOARD_TAG)
    private val map = hasText("Today’s puzzle")

    @After
    fun close() {
        screen.pause().stop().destroy()
    }

    private fun shows(what: SemanticsMatcher) = compose.onAllNodes(what).fetchSemanticsNodes().isNotEmpty()

    /** Runs the game, a frame at a time, until [done], for about 5 seconds at most. */
    private fun until(what: String, done: () -> Boolean) {
        repeat(240) {
            if (done()) return
            Thread.sleep(20)
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        assertTrue(what, done())
    }

    /** Lets the game run for a second, for what must not happen to go wrong. */
    private fun aWhile() = repeat(50) {
        Thread.sleep(20)
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private fun open() {
        screen = Robolectric.buildActivity(MainActivity::class.java).setup()
    }

    /** The first process: a player on the map. */
    private fun openMap() {
        runBlocking { app.progress.replace(Progress(mapOf("1-1" to 1))) }
        app.reviews = ReviewPrompt { }
        open()
        until("the map opens") { shows(map) }
    }

    /** The first process: a new player in Level 1, whose game is saved. */
    private fun openLevel1() {
        app.reviews = ReviewPrompt { }
        open()
        until("Level 1 opens") { shows(board) }
        until("the game is saved") { File(app.filesDir, "games/saved-campaign.json").exists() }
    }

    /**
     * Android ends the process in the background, and the player comes back to the screen they left.
     * The new process has its own copy of the files, because the first one still holds its own open
     * here. [play] is what Google Play answers about the player's age.
     */
    private fun restoreInNewProcess(play: AgeSignalsManager) {
        val saved = Bundle()
        screen.pause().stop().saveInstanceState(saved).destroy()

        val before = app
        val files = File(before.cacheDir, "new-process")
        before.filesDir.copyRecursively(files, overwrite = true) { _, _ -> OnErrorAction.SKIP }
        val process = NewProcess(before.baseContext, files)
        val next = Instrumentation.newApplication(DotsApplication::class.java, process) as DotsApplication
        process.app = next
        // The next activity gets this one: Robolectric gives each the application in this field.
        @Suppress("DEPRECATION")
        RuntimeEnvironment.application = next

        next.reviews = ReviewPrompt { }
        next.ads = ads
        next.analyticsCollection = { on -> collection += on }
        next.ageSignals = {
            ageQuestions++
            play
        }
        next.onCreate()
        screen = Robolectric.buildActivity(MainActivity::class.java).setup(saved)

        assertNotSame("a new process", before, app)
        assertEquals("the screen has the new application", next, screen.get().application)
        compose.waitForIdle()
        assertFalse("the player's screen comes back, not the loading screen", shows(loading))
    }

    /** Google Play, never answering a question about the player's age. */
    private fun silentPlay() = Proxy.newProxyInstance(AgeSignalsManager::class.java.classLoader, arrayOf(AgeSignalsManager::class.java)) { _, _, _ ->
        TaskCompletionSource<Any>().task
    } as AgeSignalsManager

    @Test
    fun `a restored game asks for the age range and starts the ads and Analytics`() {
        openMap()
        restoreInNewProcess(FakeAge.NOT_IN_A_STATE.manager())
        until("the map is back") { shows(map) }
        until("the ads start") { ads.starts.isNotEmpty() }
        assertEquals("the age range is asked for once", 1, ageQuestions)
        assertEquals(AgeRule.NO_LIMIT, app.age.value)
        assertEquals("Analytics waits for Google's answer about consent", emptyList<Boolean>(), collection)
        ads.settled()
        assertEquals("Analytics collects", listOf(true), collection)
        aWhile()
        assertEquals("the ads start once", 1, ads.starts.size)
    }

    @Test
    fun `a restored game of a player under 13 starts no ads and no Analytics`() {
        openMap()
        restoreInNewProcess(FakeAge.AGE_0_12.manager())
        until("the age range is known") { app.age.value == AgeRule.CHILD }
        aWhile()
        assertEquals("the ads don't start", 0, ads.starts.size)
        assertEquals("Analytics is off", listOf(false), collection)
        assertTrue("the map stays", shows(map))
    }

    @Test
    fun `no consent form opens over a restored game and the next start asks again`() {
        openLevel1()
        restoreInNewProcess(FakeAge.NOT_IN_A_STATE.manager())
        until("Level 1 is back") { shows(board) }
        until("Google is asked") { ads.starts.isNotEmpty() }
        assertFalse("the form stays away", ads.formArrives())
        aWhile()
        assertTrue("the game goes on", shows(board))
        assertEquals("Analytics waits for the answer", emptyList<Boolean>(), collection)

        // The player closes the game and opens it again: the form comes over the loading screen.
        screen.pause().stop().destroy()
        open()
        until("Google is asked again") { ads.starts.size == 2 }
        assertTrue("the loading screen waits", shows(loading))
        assertTrue("the form opens", ads.formArrives())
    }

    @Test
    fun `a first start restored during the title page opens Level 1 with no title`() {
        compose.mainClock.autoAdvance = false
        app.reviews = ReviewPrompt { }
        open()
        until("the title page shows") { shows(title) }
        until("Level 1 and the title are saved") {
            File(app.filesDir, "games/saved-campaign.json").exists() && runBlocking { app.settings.settings.first() }.titleShown
        }
        restoreInNewProcess(FakeAge.NOT_IN_A_STATE.manager())
        until("Level 1 is there") {
            assertFalse("no title page", shows(title))
            shows(board)
        }
    }

    @Test
    fun `turning the phone after the game was restored asks nothing again`() {
        openMap()
        restoreInNewProcess(FakeAge.NOT_IN_A_STATE.manager())
        until("the ads start") { ads.starts.isNotEmpty() }
        ads.settled()
        repeat(2) {
            screen.recreate()
            aWhile()
            assertTrue("the map stays", shows(map))
        }
        assertEquals("the age range is asked for once", 1, ageQuestions)
        assertEquals("the ads start once", 1, ads.starts.size)
        assertEquals("Analytics is turned on once", listOf(true), collection)
    }

    @Test
    fun `turning the phone before Google Play answers still lets the ads start`() {
        openMap()
        restoreInNewProcess(silentPlay())
        until("the map is back") { shows(map) }
        screen.recreate()
        aWhile()
        assertEquals("nothing starts before the age rule is known", 0, ads.starts.size)
        // No answer within 10 seconds counts as none (decision 0044).
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(11))
        until("the ads start") { ads.starts.isNotEmpty() }
        aWhile()
        assertEquals("the age range is asked for once", 1, ageQuestions)
        assertEquals("the ads start once", 1, ads.starts.size)
        assertFalse("for the screen now shown", ads.starts.single().isDestroyed)
    }
}
