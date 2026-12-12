package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.Surface
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dots.campaign.Campaign
import dots.campaign.Progress
import io.github.pavelya.dots.data.SampleProgress
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Scratch (D-53): the lock notes as the testers saw them. Never merged. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class LockNoteTodayTest {
    @get:Rule
    val compose = createComposeRule()

    private val canvas = Progress(Campaign.levels.take(6).associate { it.code to if (it.number == 6) 1 else if (it.number == 5) 2 else 3 })

    private fun show(progress: Progress, dark: Boolean) {
        val map = Campaign.map(progress)
        val actions = MapActions(onLevel = {}, onDaily = {}, onPlay = {}, onRules = {}, onStats = {}, onShop = {}, onSettings = {}, onChest = {})
        compose.setContent { DotsTheme(GameTheme.NOTEBOOK, dark) { Surface { MapScreen(map, actions) } } }
        compose.mainClock.advanceTimeBy(5_000)
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        captureScreenRoboImage("build/today/$name.png")
    }

    private fun level(dark: Boolean) {
        show(canvas, dark)
        compose.onNodeWithContentDescription("Level 1-12, locked").performClick()
        shot("today-level-" + if (dark) "dark" else "light")
    }

    private fun chest(dark: Boolean) {
        show(canvas, dark)
        compose.onNodeWithTag(MAP_PATH_TAG).performScrollToNode(hasContentDescription("Chest after level 1-10", substring = true))
        compose.onNodeWithContentDescription("Chest after level 1-10, locked").performClick()
        shot("today-chest-" + if (dark) "dark" else "light")
    }

    private fun world(dark: Boolean) {
        show(SampleProgress.worldNeedsStars, dark)
        compose.onNodeWithText("Garden").performClick()
        shot("today-world-stars-" + if (dark) "dark" else "light")
    }

    private fun worldBoss(dark: Boolean) {
        show(Progress(Campaign.levels.take(14).associate { it.code to 2 }), dark)
        compose.onNodeWithTag(MAP_PATH_TAG).performScrollToNode(hasContentDescription("World 2", substring = true))
        compose.onNodeWithText("Garden").performClick()
        shot("today-world-boss-" + if (dark) "dark" else "light")
    }

    @Test fun levelLight() = level(false)
    @Test fun levelDark() = level(true)
    @Test fun chestLight() = chest(false)
    @Test fun chestDark() = chest(true)
    @Test fun worldLight() = world(false)
    @Test fun worldDark() = world(true)
    @Test fun worldBossLight() = worldBoss(false)
    @Test fun worldBossDark() = worldBoss(true)
}
