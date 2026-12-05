package io.github.pavelya.dots.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import dots.campaign.Campaign
import dots.campaign.Progress
import dots.campaign.Solver
import dots.daily.Daily
import dots.daily.DailyClock
import dots.daily.Day
import dots.log.PlayerStats
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.ReviewPrompt
import io.github.pavelya.dots.data.DailyRepository
import io.github.pavelya.dots.data.ProgressRepository
import io.github.pavelya.dots.data.PuzzleClock
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.TimeZone

/**
 * The longest daily streak on Stats (A-48): it counts the daily puzzles saved as solved, and it
 * follows the saved progress, also when that is read after Stats opens.
 */
@RunWith(RobolectricTestRunner::class)
class StatsStreakTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val folder = TemporaryFolder()

    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication

    // Monday 4 January 2027 starts a week.
    private val monday = Day(2027, 1, 4)

    /** Noon on [monday], in UTC. */
    private val noon = monday.epochDay * DailyClock.DAY_MILLIS + 12 * 3_600_000L

    private lateinit var nav: NavHostController

    @Before
    fun `no review prompt, and a clock on Monday`() {
        app.reviews = ReviewPrompt { }
        app.clock = PuzzleClock(millis = { noon }, zone = { TimeZone.getTimeZone("UTC") })
    }

    /** The saves have to finish off the main thread, where DataStore would wait for itself (NavigationTest). */
    @After
    fun `forget the progress`() {
        val reset = CoroutineScope(Dispatchers.IO).launch {
            app.progress.replace(Progress.NONE)
            app.daily.clear()
        }
        compose.waitUntil(timeoutMillis = 10_000) { reset.isCompleted }
        app.clock = PuzzleClock()
    }

    /** Saves the daily puzzles of [days] as solved, by their solutions, as Result does; waits until they are saved. */
    private fun solve(daily: DailyRepository, vararg days: Day) {
        val saved = CoroutineScope(Dispatchers.IO).launch {
            for (day in days) {
                val puzzle = Daily.puzzle(day)!!
                daily.finished(puzzle, noon, Solver().solve(puzzle.level).line.map { it.action }, passed = true)
            }
        }
        compose.waitUntil(timeoutMillis = 10_000) { saved.isCompleted }
    }

    private fun waitForTile(description: String) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasContentDescription(description)).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun `after one solved daily puzzle Stats shows a longest streak of 1, and after three days in a row 3`() {
        val opened = CoroutineScope(Dispatchers.IO).launch { app.progress.replace(Progress(mapOf("1-1" to 1))) }
        compose.waitUntil(timeoutMillis = 10_000) { opened.isCompleted }
        solve(app.daily, monday)
        compose.setContent {
            nav = rememberNavController()
            DotsApp(nav)
        }
        compose.waitUntil(timeoutMillis = 5_000) { nav.currentDestination?.route == Routes.MAP }
        compose.waitForIdle()
        compose.onNode(hasText("Stats") or hasContentDescription("Stats")).performClick()
        waitForTile("longest streak: 1")

        // Tuesday and Wednesday, solved while Stats is open: it follows at once.
        solve(app.daily, monday + 1, monday + 2)
        waitForTile("longest streak: 3")
    }

    @Test
    fun `Stats opened before the saved progress is read shows the streak once it is read`() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = ProgressRepository.store(scope) { folder.root.resolve("progress.preferences_pb") }
            solve(DailyRepository(store, scope) { app.clock }, monday)
            // The same file, read only once the test lets it: as on a slow phone, after Stats opens.
            val read = CompletableDeferred<Unit>()
            val late = DailyRepository(LateStore(store, read), scope) { app.clock }
            compose.setContent {
                DotsTheme(GameTheme.NOTEBOOK, false) {
                    Surface {
                        StatsRoute(MutableStateFlow(Campaign.map(Progress.NONE)), MutableStateFlow(PlayerStats.NONE), late.saved, onBack = {})
                    }
                }
            }
            compose.onNodeWithContentDescription("longest streak: 0").assertExists()

            read.complete(Unit)
            waitForTile("longest streak: 1")
        } finally {
            scope.cancel()
        }
    }

    /** [store], whose data comes only once [read] is complete. */
    private class LateStore(private val store: DataStore<Preferences>, private val read: CompletableDeferred<Unit>) : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow {
            read.await()
            emitAll(store.data)
        }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = store.updateData(transform)
    }
}
