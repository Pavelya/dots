package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.Surface
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dots.ai.Ai
import dots.campaign.Campaign
import dots.campaign.Level
import dots.engine.Action
import dots.engine.GameState
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The steps that teach rocks and pearls (A-40), as D-37's canvas frames show them: 4-1 Rocks on its
 * first turn with the hand under the rock at d6 (`pearls-rock-step`), and 4-2 Oyster with the hand
 * under the computer's dot on the pearl (`pearls-pearl-step`, `small-pearls-pearl-step`). The step
 * note lies over the player's line and the tool bar; nothing is circled; no speech bubble. Like the
 * frames, each screen is the app's height between the system bars, 360 x 720 dp, and 320 x 532 dp
 * for a 320 x 568 phone. Notebook, light and dark. Reference images in app/src/test/screenshots;
 * they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class MeetingStepScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val noReply = object : Ai {
        override fun choose(state: GameState): Action = error("the computer does not move on the first turn")
    }

    private fun show(level: Level, dark: Boolean) {
        val vm = GameViewModel(
            start = levelGame(level, threatHighlight = false, now = 0),
            nextGame = { levelGame(level, threatHighlight = false, now = 0) },
            computerFor = { noReply },
            computerDispatcher = Dispatchers.Unconfined,
            replyDelayMillis = 0,
        )
        compose.setContent {
            DotsTheme(dark = dark) { Surface { GameScreen(vm, onToMap = {}, onRules = {}, levelNoteOpened = false, levelPassed = false) } }
        }
    }

    /** [level] on its first turn, once the opening has gone and the step note has come up. */
    private fun step(level: Level, sentence: String, label: String, dark: Boolean, name: String) {
        show(level, dark)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText(sentence)).fetchSemanticsNodes().isNotEmpty() }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        compose.onNode(hasText(label)).assertExists()
        compose.onNode(hasText("Tap the mission note to see the rules again.")).assertDoesNotExist()
        compose.onNode(hasContentDescription("Undo, ", substring = true)).assertDoesNotExist() // the tool bar has slid away
        compose.onRoot().captureRoboImage("src/test/screenshots/$name${if (dark) "_dark" else ""}.png")
    }

    private fun rocks(dark: Boolean, name: String) =
        step(Campaign.level(4, 1), "No dot can go on a rock, but a ring can pass over one.", "NEW · ROCKS", dark, name)

    private fun pearls(dark: Boolean, name: String) =
        step(Campaign.level(4, 2), "This dot is on a pearl: capture it and it counts as 2 dots.", "NEW · PEARLS", dark, name)

    @Test
    fun rockStep() = rocks(dark = false, "meeting_rocks_4_01")

    @Test
    fun rockStepDark() = rocks(dark = true, "meeting_rocks_4_01")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun rockStepSmall() = rocks(dark = false, "meeting_rocks_4_01_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun rockStepSmallDark() = rocks(dark = true, "meeting_rocks_4_01_320x532")

    @Test
    fun pearlStep() = pearls(dark = false, "meeting_pearls_4_02")

    @Test
    fun pearlStepDark() = pearls(dark = true, "meeting_pearls_4_02")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun pearlStepSmall() = pearls(dark = false, "meeting_pearls_4_02_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun pearlStepSmallDark() = pearls(dark = true, "meeting_pearls_4_02_320x532")
}
