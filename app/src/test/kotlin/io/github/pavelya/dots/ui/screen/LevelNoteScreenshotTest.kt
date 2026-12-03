package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import dots.ai.Ai
import dots.campaign.Campaign
import dots.campaign.CampaignMap
import dots.campaign.Level
import dots.campaign.LevelResult
import dots.engine.Action
import dots.engine.GameState
import dots.engine.Notation
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.data.CampaignJournal
import io.github.pavelya.dots.data.LevelEnd
import io.github.pavelya.dots.game.CountGames
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The level note (A-36), as D-38's canvas frames `level-note-*` show it: a tap on the mission note
 * opens the level's rules over the board on 2-5, Reef (4-18) and boss 2-20, the Mole; the (i) on the
 * mission note before the tap; and 2-5's opening with its line on the note. Like the frames, each
 * screen is the app's height between the system bars, 360 x 720 dp, and 320 x 532 dp for a 320 x 568
 * phone. The games are the frames' own: 2-5 after b3 (`stars-2-05-play`), Reef mid-game and the
 * Mole mid-game ([CountGames]). Notebook, light and dark, and 2-5's note in Star chart. Also the step
 * that teaches the tap (A-38), as D-45's frames `level-note-step*` show it: 1-4 on its first turn,
 * and the level note the tap opens. Reference images in app/src/test/screenshots; they are recorded
 * in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class LevelNoteScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** The computer's dots, in order. */
    private class Script(moves: List<Pos>) : Ai {
        private val left = ArrayDeque(moves)

        override fun choose(state: GameState): Action = Action.Place(left.removeFirst())
    }

    private fun game(level: Level, replies: List<Pos>): GameViewModel {
        val script = Script(replies)
        return GameViewModel(
            start = levelGame(level, threatHighlight = false, now = 0),
            nextGame = { levelGame(level, threatHighlight = false, now = 0) },
            computerFor = { script },
            campaign = CampaignJournal { _: Level, result: LevelResult -> LevelEnd(result, CampaignMap.Opened.NOTHING, 0, null) },
            computerDispatcher = Dispatchers.Unconfined,
            replyDelayMillis = 0,
        )
    }

    /** The game screen, for a player who has [opened] the level note before or [skipped] the guided steps. */
    private fun show(vm: GameViewModel, dark: Boolean, theme: GameTheme = GameTheme.NOTEBOOK, opened: Boolean = true, skipped: Boolean = false) {
        compose.setContent {
            DotsTheme(theme, dark) { Surface { GameScreen(vm, onToMap = {}, onRules = {}, guidesSkipped = skipped, levelNoteOpened = opened) } }
        }
    }

    private fun capture(name: String, dark: Boolean) =
        compose.onRoot().captureRoboImage("src/test/screenshots/$name${if (dark) "_dark" else ""}.png")

    /** Plays [point] (choose, then place), and waits for the computer's reply. */
    private fun play(vm: GameViewModel, point: Pos) {
        compose.runOnUiThread { repeat(2) { vm.onTap(point) } }
        compose.waitUntil(timeoutMillis = 5_000) { !vm.ui.value.thinking }
    }

    /** The mission note, a button once the mission shows in the corner. */
    private val missionNote = hasContentDescription("Mission. ", substring = true) and hasClickAction()

    private fun waitForNote() = compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(missionNote).fetchSemanticsNodes().isNotEmpty() }

    /** A tap on the mission note; the level note grows out of it. */
    private fun openNote() {
        waitForNote()
        compose.onNode(missionNote).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Resume").assertExists()
    }

    /** 2-5 in play after b3, the computer having blocked at a3: the frames' `stars-2-05-play` position. */
    private fun playFenceLine(dark: Boolean, theme: GameTheme = GameTheme.NOTEBOOK): GameViewModel {
        val vm = game(Campaign.level(2, 5), listOf(Notation.parse("a3")!!))
        show(vm, dark, theme)
        play(vm, Notation.parse("b3")!!)
        return vm
    }

    /** Plays [played]'s game to its end: the player's dots here, the computer's by script. */
    private fun replay(played: CountGames.Played, dark: Boolean): GameViewModel {
        val vm = game(played.level, played.of(Player.BLUE))
        show(vm, dark)
        for (dot in played.of(Player.RED)) play(vm, dot)
        assertEquals("the frame's position", played.state.score(Player.RED), vm.ui.value.state.score(Player.RED))
        return vm
    }

    // 2-5: the level, the mission and how a rescue is won, the three star targets, Resume.

    private fun fence(dark: Boolean, name: String) {
        playFenceLine(dark)
        openNote()
        compose.onNodeWithText("Fence Line").assertExists()
        compose.onNodeWithText("A line of your dots, going up, down, left or right. A diagonal link doesn’t count.").assertExists()
        compose.onNode(hasContentDescription("1 of 3 stars: Join the circled dot to the edge")).assertExists()
        compose.onNode(hasContentDescription("3 of 3 stars: Using 3 dots or fewer")).assertExists()
        capture(name, dark)
    }

    @Test
    fun fenceLine() = fence(dark = false, "level_note_2_05")

    @Test
    fun fenceLineDark() = fence(dark = true, "level_note_2_05")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun fenceLineSmall() = fence(dark = false, "level_note_2_05_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun fenceLineSmallDark() = fence(dark = true, "level_note_2_05_320x532")

    /** In a board theme the note follows the theme by role (theme-star-chart.md, "What follows the theme on the game screen"). */
    @Test
    fun fenceLineStarChart() {
        playFenceLine(dark = false, GameTheme.STAR_CHART)
        openNote()
        capture("level_note_2_05_star_chart", dark = false)
    }

    // Reef: a line for holes, rocks and pearls, after each one's mark. The tallest note.

    private fun reef(dark: Boolean, name: String) {
        replay(CountGames.reefMid, dark)
        openNote()
        compose.onNodeWithText("Holes are open:", substring = true).assertExists()
        compose.onNodeWithText("Rocks:", substring = true).assertExists()
        compose.onNodeWithText("Pearls:", substring = true).assertExists()
        capture(name, dark)
    }

    @Test
    fun reef() = reef(dark = false, "level_note_4_18")

    @Test
    fun reefDark() = reef(dark = true, "level_note_4_18")

    /** At 320 x 532 Reef's note, about 470 dp, fits without scrolling (game-screens.md, "The level note", Room). */
    private fun reefSmall(dark: Boolean) {
        reef(dark, "level_note_4_18_320x532")
        val range = compose.onNode(hasScrollAction() and hasAnyDescendant(hasText("Resume")))
            .fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals("Reef's note scrolls by (px)", 0f, range.maxValue(), 0.5f)
    }

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun reefSmall() = reefSmall(dark = false)

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun reefSmallDark() = reefSmall(dark = true)

    // Boss 2-20, the Mole: its name in red, its rule in the Level card's red frame.

    private fun mole(dark: Boolean, name: String) {
        replay(CountGames.moleMid, dark)
        openNote()
        compose.onNodeWithText("BOSS LEVEL").assertExists()
        compose.onNodeWithText("Every 5 turns it places two dots", substring = true).assertExists()
        capture(name, dark)
    }

    @Test
    fun mole() = mole(dark = false, "level_note_2_20")

    @Test
    fun moleDark() = mole(dark = true, "level_note_2_20")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun moleSmall() = mole(dark = false, "level_note_2_20_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun moleSmallDark() = mole(dark = true, "level_note_2_20_320x532")

    // Before the tap: the (i) in the mission note's first row, in the corner and in the top row's narrowed note.

    private fun tap(dark: Boolean, name: String) {
        playFenceLine(dark)
        waitForNote()
        capture(name, dark)
    }

    @Test
    fun beforeTheTap() = tap(dark = false, "level_note_tap")

    @Test
    fun beforeTheTapDark() = tap(dark = true, "level_note_tap")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun beforeTheTapSmall() = tap(dark = false, "level_note_tap_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun beforeTheTapSmallDark() = tap(dark = true, "level_note_tap_320x532")

    // The opening's line, for a player who skipped the guided steps, until the level note is first opened.

    private fun opening(dark: Boolean) {
        val vm = game(Campaign.level(2, 5), emptyList())
        compose.mainClock.autoAdvance = false
        show(vm, dark, opened = false, skipped = true)
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithText("Tap the mission note to see this again.").assertExists()
        capture("level_note_opening", dark)
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun opening() = opening(dark = false)

    @Test
    fun openingDark() = opening(dark = true)

    // The step that teaches the tap: 1-4 Door on the player's first turn, the step note over the player's line and the
    // tool bar, the hand on the mission note, no speech bubble. Then the tap: the level note, the tool bar back.

    private val step = hasText("Tap the mission note to see the rules again.")

    /** 1-4 on its first turn, once the opening has gone and the step note has come up. */
    private fun showDoorStep(dark: Boolean) {
        show(game(Campaign.level(1, 4), emptyList()), dark, opened = false)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(step).fetchSemanticsNodes().isNotEmpty() }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        compose.onNode(hasText("ONE MORE STEP · THE RULES")).assertExists()
        compose.onNode(hasContentDescription("Undo, ", substring = true)).assertDoesNotExist() // the tool bar has slid away
    }

    private fun doorStep(dark: Boolean, name: String) {
        showDoorStep(dark)
        capture(name, dark)
    }

    private fun doorStepOpen(dark: Boolean, name: String) {
        showDoorStep(dark)
        openNote()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        compose.onNodeWithText("Door").assertExists()
        compose.onNode(hasContentDescription("3 of 3 stars: In 2 moves or fewer")).assertExists()
        capture(name, dark)
    }

    @Test
    fun doorStep() = doorStep(dark = false, "level_note_step")

    @Test
    fun doorStepDark() = doorStep(dark = true, "level_note_step")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun doorStepSmall() = doorStep(dark = false, "level_note_step_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun doorStepSmallDark() = doorStep(dark = true, "level_note_step_320x532")

    @Test
    fun doorStepOpen() = doorStepOpen(dark = false, "level_note_step_open")

    @Test
    fun doorStepOpenDark() = doorStepOpen(dark = true, "level_note_step_open")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun doorStepOpenSmall() = doorStepOpen(dark = false, "level_note_step_open_320x532")

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun doorStepOpenSmallDark() = doorStepOpen(dark = true, "level_note_step_open_320x532")
}
