package io.github.pavelya.dots.ui

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.datastore.preferences.preferencesDataStoreFile
import dots.campaign.Progress
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.MainActivity
import io.github.pavelya.dots.ReviewPrompt
import io.github.pavelya.dots.data.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.concurrent.atomic.AtomicReference
import kotlin.random.Random

/** A damaged settings file never stops the game from starting: it opens with the default settings. */
@RunWith(RobolectricTestRunner::class)
class DamagedSettingsTest {
    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication

    /** Before the game starts: Level 1 passed, so it opens on the map, and a settings file of random bytes. */
    private val damage = object : ExternalResource() {
        override fun before() {
            app.reviews = ReviewPrompt { }
            runBlocking { app.progress.replace(Progress(mapOf("1-1" to 1))) }
            // The same bytes DamagedStoreTest shows a plain store cannot read.
            app.preferencesDataStoreFile("settings").apply { parentFile?.mkdirs() }.writeBytes(Random("settings".hashCode()).nextBytes(256))
        }
    }

    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(damage).around(compose)

    @Test
    fun `the game starts with a damaged settings file and shows the map`() {
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasContentDescription("Level 1-2, next")).fetchSemanticsNodes().isNotEmpty() }

        // The settings are the defaults, and save again. Read and saved off the main thread, where
        // DataStore runs the screens' saves: blocking it while one is queued would wait forever.
        val read = AtomicReference<AppSettings>()
        val saved = AtomicReference<AppSettings>()
        val work = CoroutineScope(Dispatchers.IO).launch {
            read.set(app.settings.settings.first())
            app.settings.update { it.copy(sound = false) }
            saved.set(app.settings.settings.first())
        }
        compose.waitUntil(timeoutMillis = 5_000) { work.isCompleted }
        assertEquals(AppSettings(), read.get())
        assertEquals(AppSettings(sound = false), saved.get())
    }
}
