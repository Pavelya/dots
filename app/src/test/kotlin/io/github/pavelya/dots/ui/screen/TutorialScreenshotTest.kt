package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.ai.Ai
import dots.campaign.Campaign
import dots.engine.Action
import dots.engine.GameState
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.ThemeCase
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The tutorial's levels with their step note and hand (the wireframes' "Tutorial level") and How to
 * play (the wireframes' "Rules"), shown next to their frames
 * in the PR. Reference images in app/src/test/screenshots; they are recorded in CI (CLAUDE.md,
 * "Recording screenshots"). The tutorial's levels are the game screen, so they run in each theme
 * ([ThemeCase]); How to play is a menu screen and stays Notebook's (decision 0028).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class TutorialScreenshotTest(private val case: ThemeCase) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes(): List<Array<Any>> = ThemeCase.parameters()
    }

    @get:Rule
    val compose = createComposeRule()

    /** Draws [content] as the phone would: 24 dp of status bar at the top, 12 dp of gesture bar at the bottom. */
    private fun show(dark: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            DotsTheme(case.theme, dark = dark) {
                Surface { Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 12.dp)) { content() } }
            }
        }
    }

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/${case.name(name)}.png")

    private fun waitFor(text: String) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    /** The computer places on the first free point, the top row, far from the rings. */
    private val firstFreePoint = object : Ai {
        override fun choose(state: GameState): Action = Action.Place(state.legalMoves().first())
    }

    private fun tutorialLevel(number: Int) = Campaign.level(1, number).let { level ->
        GameViewModel(
            start = levelGame(level, threatHighlight = false, now = 0),
            nextGame = { levelGame(level, threatHighlight = false, now = 0) },
            computerFor = { firstFreePoint },
            computerDispatcher = Dispatchers.Unconfined,
            replyDelayMillis = 0,
        )
    }

    /** Places a dot where the hand points, and waits for the computer's reply. */
    private fun followTheHand(vm: GameViewModel) {
        val point = vm.ui.value.guide!!.point!!
        compose.runOnUiThread { repeat(2) { vm.onTap(point) } }
        compose.waitUntil(timeoutMillis = 5_000) { !vm.ui.value.thinking }
    }

    /** Level 1 as a new player sees it: placing by drag, the default, and where to choose two taps. */
    @Test
    fun tutorialPlacing() {
        show { GameScreen(tutorialLevel(1), onToMap = {}, onRules = {}, placing = AppSettings().placing) }
        waitFor("Drag to the circled point.")
        capture("tutorial_placing")
    }

    @Test
    fun tutorialPlacingByTwoTaps() {
        show { GameScreen(tutorialLevel(1), onToMap = {}, onRules = {}, placing = PlacingMethod.TWO_TAPS) }
        waitFor("Tap the circled point.")
        capture("tutorial_placing_two_taps")
    }

    @Test
    fun tutorialLinking() {
        show { GameScreen(tutorialLevel(2), onToMap = {}, onRules = {}) }
        waitFor("One dot can join two rings: tap the circled point.")
        capture("tutorial_linking")
    }

    /** Level 3 one dot from the first ring: the wireframe's step 3 of 3. */
    private fun capturing() {
        val vm = tutorialLevel(3)
        show { GameScreen(vm, onToMap = {}, onRules = {}) }
        waitFor("Start a ring around a blue dot: tap the circled point.")
        followTheHand(vm)
        waitFor("Close the ring: tap the circled point.")
    }

    @Test
    fun tutorialCapturing() {
        capturing()
        capture("tutorial_capturing")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun tutorialCapturingOnASmallPhone() {
        capturing()
        capture("tutorial_capturing_small_phone")
    }

    @Test
    fun rules() {
        assumeTrue("How to play is not the game screen", case.isNotebook)
        show { RulesScreen(onBack = {}, onPlayTutorial = {}) }
        capture("rules_screen")
    }

    /** How to play scrolled to its end, rocks and pearls last, as the frames `pearls-rules-*` show it (D-37). */
    @Test
    fun rulesEnd() = rulesEnd("rules_screen_end", dark = false)

    @Test
    fun rulesEndDark() = rulesEnd("rules_screen_end_dark", dark = true)

    private fun rulesEnd(name: String, dark: Boolean) {
        assumeTrue("How to play is not the game screen", case.isNotebook)
        show(dark) { RulesScreen(onBack = {}, onPlayTutorial = {}) }
        compose.onNodeWithText("whoever captures it.", substring = true).performScrollTo()
        capture(name)
    }
}
