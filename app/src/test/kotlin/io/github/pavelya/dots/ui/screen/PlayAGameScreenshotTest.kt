package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.Progress
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.BoardSize
import io.github.pavelya.dots.data.FreeSetup
import io.github.pavelya.dots.data.GameLength
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.game.FreeGame
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 1 vs 1 over the map, its two steps as the canvas frames `vs-*` draw them (D-39), light and dark,
 * on a 360 x 800 phone and a 320 x 568 one (`small-vs-*`). As on the canvas, Against the computer
 * remembers 15 x 15 and Short, Two players 20 x 20 and Open-ended, and the saved game is free
 * play's. Each shot is named after its frame and shown next to it in the PR. Reference images in
 * app/src/test/screenshots; they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class PlayAGameScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** What each mode remembers in the frames. */
    private val setups = AppSettings(
        computerSetup = FreeSetup(BoardSize.STANDARD, GameLength.SHORT),
        twoPlayerSetup = FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED),
    )

    /** As the canvas's `map` frame: levels 1-5 and 1-6 passed with 2 stars and 1, 1-7 next. */
    private val canvasProgress = Progress(
        Campaign.levels.take(6).associate { it.code to if (it.number == 6) 1 else if (it.number == 5) 2 else 3 },
    )

    /**
     * The note over the map, the map dimmed behind it, with 24 dp of status bar and 12 of gesture
     * bar; a game against the computer is saved when [saved].
     */
    private fun note(dark: Boolean, saved: Boolean = false) {
        val map = Campaign.map(canvasProgress)
        val actions = MapActions(onLevel = {}, onDaily = {}, onPlay = {}, onRules = {}, onStats = {}, onShop = {}, onSettings = {})
        val games = if (saved) mapOf(GameMode.FREE_PLAY to FreeGame.saved) else emptyMap()
        compose.setContent {
            DotsTheme(dark = dark) {
                Surface {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 12.dp)) {
                        MapScreen(map, actions)
                        PlayAGameNote(saved = games, settings = setups, onSettings = {}, onPlay = { _, _ -> }, onClose = {})
                    }
                }
            }
        }
    }

    private fun tap(text: String) = compose.onNode(hasText(text) or hasContentDescription(text)).performClick()

    private fun capture(name: String, dark: Boolean) =
        compose.onRoot().captureRoboImage("src/test/screenshots/$name${if (dark) "_dark" else ""}.png")

    /** `vs-pick`: who plays, each card with its board and length. */
    private fun pick(name: String, dark: Boolean) {
        note(dark)
        capture(name, dark)
    }

    /** `vs-pick-saved`: who plays, Against the computer's card says "resume your game". */
    private fun pickSaved(name: String, dark: Boolean) {
        note(dark, saved = true)
        capture(name, dark)
    }

    /** `vs-setup-computer` and `vs-setup-two`: the mode's step with its setup and Start. */
    private fun setup(name: String, card: String, dark: Boolean) {
        note(dark)
        tap(card)
        capture(name, dark)
    }

    /** `vs-saved`: Against the computer's step with its saved game, New game and Resume. */
    private fun saved(name: String, dark: Boolean) {
        note(dark, saved = true)
        tap("Against the computer")
        capture(name, dark)
    }

    /** `vs-saved-new`: after New game, the setup, the red line on the saved game, and Start. */
    private fun savedNew(name: String, dark: Boolean) {
        note(dark, saved = true)
        tap("Against the computer")
        tap("New game")
        capture(name, dark)
    }

    @Test fun vsPick() = pick("vs_pick", dark = false)

    @Test fun vsPickDark() = pick("vs_pick", dark = true)

    @Test fun vsPickSaved() = pickSaved("vs_pick_saved", dark = false)

    @Test fun vsPickSavedDark() = pickSaved("vs_pick_saved", dark = true)

    @Test fun vsSetupComputer() = setup("vs_setup_computer", "Against the computer", dark = false)

    @Test fun vsSetupComputerDark() = setup("vs_setup_computer", "Against the computer", dark = true)

    @Test fun vsSetupTwo() = setup("vs_setup_two", "Two players", dark = false)

    @Test fun vsSetupTwoDark() = setup("vs_setup_two", "Two players", dark = true)

    @Test fun vsSaved() = saved("vs_saved", dark = false)

    @Test fun vsSavedDark() = saved("vs_saved", dark = true)

    @Test fun vsSavedNew() = savedNew("vs_saved_new", dark = false)

    @Test fun vsSavedNewDark() = savedNew("vs_saved_new", dark = true)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsPick() = pick("small_vs_pick", dark = false)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsPickDark() = pick("small_vs_pick", dark = true)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsPickSaved() = pickSaved("small_vs_pick_saved", dark = false)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsPickSavedDark() = pickSaved("small_vs_pick_saved", dark = true)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsSetupComputer() = setup("small_vs_setup_computer", "Against the computer", dark = false)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsSetupComputerDark() = setup("small_vs_setup_computer", "Against the computer", dark = true)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsSaved() = saved("small_vs_saved", dark = false)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsSavedDark() = saved("small_vs_saved", dark = true)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsSavedNew() = savedNew("small_vs_saved_new", dark = false)

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallVsSavedNewDark() = savedNew("small_vs_saved_new", dark = true)
}
