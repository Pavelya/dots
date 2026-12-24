package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.Progress
import dots.campaign.Title
import dots.log.PlayerStats
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Stats (A-11), as the wireframes' frame "Stats" draws it: the title, six totals and the stars of
 * each world. The frame's Leaderboards and Achievements are left out (decision 0047). Reference
 * images in app/src/test/screenshots; they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class StatsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    /** World 1's first nine levels passed: 21 stars, Apprentice, as the wireframe. */
    private val progress = Progress(Campaign.levels.take(9).withIndex().associate { (i, it) -> it.code to listOf(3, 2, 2)[i % 3] })

    private val stats = PlayerStats(played = 48, won = 31, captured = 212, bestCapture = 9)

    private var backs = 0

    /**
     * Draws Stats as the phone would: 24 dp of status bar at the top, 12 dp of gesture bar at the
     * bottom.
     */
    private fun show(dark: Boolean = false, stats: PlayerStats = this.stats, longestStreak: Int = 12, progress: Progress = this.progress) {
        compose.setContent {
            DotsTheme(GameTheme.NOTEBOOK, dark) {
                Surface {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 12.dp)) {
                        StatsScreen(
                            map = Campaign.map(progress),
                            stats = stats,
                            longestStreak = longestStreak,
                            onBack = { backs++ },
                        )
                    }
                }
            }
        }
    }

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")

    @Test
    fun `Stats shows the title, the totals and the stars of each world`() {
        show()

        compose.onNodeWithText("Stats").assertIsDisplayed()
        // The title card is read as one sentence.
        compose.onNodeWithContentDescription("Your title: Apprentice. Stars: 21. Strategist at 45.").assertIsDisplayed()
        for (total in listOf("games played: 48", "games won: 31", "dots captured: 212", "best capture: 9", "longest streak: 12", "stars: 21")) {
            compose.onNodeWithContentDescription(total).assertIsDisplayed()
        }
        compose.onNodeWithText("Stars per world").assertIsDisplayed()
        val first = Campaign.worlds.first()
        compose.onNodeWithContentDescription("World 1: 21 of ${first.maxStars} stars").assertIsDisplayed()
        compose.onNodeWithContentDescription("World 2: 0 of ${Campaign.worlds[1].maxStars} stars").assertIsDisplayed()
        capture("stats_screen")
    }

    @Test
    fun `a new player sees zeros`() {
        show(stats = PlayerStats.NONE, longestStreak = 0, progress = Progress.NONE)

        compose.onNodeWithContentDescription("Your title: Novice. Stars: 0. Apprentice at 10.").assertIsDisplayed()
        compose.onNodeWithContentDescription("games played: 0").assertIsDisplayed()
        compose.onNodeWithContentDescription("stars: 0").assertIsDisplayed()
        capture("stats_new_player")
    }

    @Test
    fun `a new player's Stats, dark`() {
        show(dark = true, stats = PlayerStats.NONE, longestStreak = 0, progress = Progress.NONE)
        capture("stats_new_player_dark")
    }

    @Test
    fun `Stats at the highest title`() {
        show(progress = Progress(Campaign.levels.associate { it.code to 3 }))

        compose.onNodeWithContentDescription("Your title: Grandmaster, the highest.").assertIsDisplayed()
        capture("stats_highest_title")
    }

    @Test
    fun `Stats has no Leaderboards or Achievements, and Back returns to the map`() {
        show()

        compose.onNodeWithText("Leaderboards").assertDoesNotExist()
        compose.onNodeWithText("Achievements").assertDoesNotExist()
        compose.onNodeWithContentDescription("Back to the map").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun `Stats, dark`() {
        show(dark = true)
        capture("stats_dark")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun `Stats on a small phone`() {
        show()
        compose.onNodeWithContentDescription("Back to the map").assertIsDisplayed()
        capture("stats_small_phone")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun `the longest title stays on one line on a small phone with the largest text`() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                DotsTheme(GameTheme.NOTEBOOK, false) {
                    // The card's width on Stats: 64 dp are left free on the left and 16 dp on the right.
                    Surface {
                        Column(Modifier.width(240.dp).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            TitleCard(Title.GRANDMASTER.stars - 80)
                            TitleCard(Title.GRANDMASTER.stars)
                        }
                    }
                }
            }
        }
        capture("stats_title_large_text")
    }
}
