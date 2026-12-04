package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.ai.Hints
import dots.campaign.Level
import dots.engine.Booster
import dots.engine.GameState
import dots.engine.MoveResult
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.R
import io.github.pavelya.dots.game.CountGames
import io.github.pavelya.dots.game.GameUiState
import io.github.pavelya.dots.game.LastCapture
import io.github.pavelya.dots.game.OpponentLook
import io.github.pavelya.dots.ui.board.BoardInput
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
 * The computer's dots left (A-33; game-screens.md, "The computer's dots left"), as D-35's canvas
 * frames `count-*` show it: 2-18 as it opens, mid-game with both counts, and out of dots; 4-18 out
 * of dots; boss 2-20 with its counter and its count; 1-11 with equal dots. Like the frames, each
 * screen is the app's height between the system bars, 360 x 720 dp, and the positions are the
 * frames' own games ([CountGames]). One more, 2-18 on a 320 x 532 dp phone, shows the line in the
 * top row. In Notebook, light and dark. Reference images in app/src/test/screenshots; they are
 * recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class ComputerCountScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val human = Player.RED

    private fun ui(level: Level, move: MoveResult, moves: List<Pos>, outOfDots: Int? = null): GameUiState = CountUi.of(level, move, moves, human, outOfDots)

    private fun ui(played: CountGames.Played, outOfDots: Int? = null): GameUiState = CountUi.of(played, human, outOfDots)

    /** The game screen as GameScreen lays it, with the mission in the corner unless the level opening shows it. */
    @Composable
    private fun Screen(ui: GameUiState, opening: Boolean = false) {
        val level = ui.level!!
        GameBoard(
            ui = ui,
            human = human,
            campaign = CampaignParts(
                title = stringResource(R.string.level_number, level.number),
                mission = if (opening) null else missionNote(level, ui.mission!!, starCounter(level, ui, ui.mission!!)),
                boosters = BoosterParts(boosterTools(ui, human)) {},
                world = level.world,
            ),
            input = BoardInput.NONE,
            onUndo = {},
            onPause = {},
        )
    }

    private fun show(dark: Boolean, content: @Composable () -> Unit) {
        compose.setContent { DotsTheme(GameTheme.NOTEBOOK, dark) { Surface { content() } } }
    }

    private fun capture(name: String, dark: Boolean) =
        compose.onRoot().captureRoboImage("src/test/screenshots/$name${if (dark) "_dark" else ""}.png")

    /** TalkBack reads the computer's count with its line. */
    private fun line(description: String) = compose.onNode(hasContentDescription(description)).assertExists()

    private fun opening(dark: Boolean) {
        val level = CountGames.fewSeedsMid.level
        val state = level.newGame()
        val ui = ui(level, MoveResult(state, emptyList()), emptyList())
        assertEquals("The computer has 20 dots", 20, state.dotsLeft(Player.BLUE))
        show(dark) {
            BoxWithConstraints {
                Screen(ui, opening = true)
                LevelOpening(level, Modifier.align(Alignment.TopCenter).padding(top = maxHeight * 0.26f, start = 36.dp, end = 36.dp))
            }
        }
        compose.waitForIdle()
        compose.onNode(hasContentDescription("Computer, score 0, 20 dots left")).assertExists()
        compose.onNodeWithText("The computer has 20 dots and starts level with you.").assertExists()
        capture("game_count_2_18_opening", dark)
    }

    @Test
    fun fewSeedsOpens() = opening(dark = false)

    @Test
    fun fewSeedsOpensDark() = opening(dark = true)

    private fun mid(dark: Boolean) {
        val ui = ui(CountGames.fewSeedsMid)
        assertEquals(listOf(4, 6), listOf(ui.state.dotsLeft(Player.RED), ui.state.dotsLeft(Player.BLUE)))
        show(dark) { Screen(ui) }
        line("Computer, score 1, 6 dots left")
        capture("game_count_2_18", dark)
    }

    @Test
    fun fewSeedsMidGame() = mid(dark = false)

    @Test
    fun fewSeedsMidGameDark() = mid(dark = true)

    private fun out(played: CountGames.Played, places: Int, name: String, dark: Boolean) {
        val ui = ui(played, outOfDots = places)
        assertEquals(0, ui.state.dotsLeft(Player.RED))
        assertEquals(places, ui.state.dotsToPlace(Player.BLUE))
        show(dark) { Screen(ui) }
        compose.onNode(hasContentDescription("Out of dots! The computer places its last $places dots.")).assertExists()
        line("Computer, score 1, to move, $places dots left")
        capture(name, dark)
    }

    @Test
    fun fewSeedsOutOfDots() = out(CountGames.fewSeedsLast, 3, "game_count_2_18_out", dark = false)

    @Test
    fun fewSeedsOutOfDotsDark() = out(CountGames.fewSeedsLast, 3, "game_count_2_18_out", dark = true)

    @Test
    fun reefOutOfDots() = out(CountGames.reefLast, 10, "game_count_4_18_out", dark = false)

    @Test
    fun reefOutOfDotsDark() = out(CountGames.reefLast, 10, "game_count_4_18_out", dark = true)

    private fun boss(dark: Boolean) {
        val ui = ui(CountGames.moleMid)
        assertEquals("the boss's turns left", 5, ui.state.dotsLeft(Player.BLUE))
        show(dark) { Screen(ui) }
        line("Computer, score 1, 5 dots left")
        capture("game_count_2_20", dark)
    }

    @Test
    fun moleMidGame() = boss(dark = false)

    @Test
    fun moleMidGameDark() = boss(dark = true)

    private fun equal(dark: Boolean) {
        val ui = ui(CountGames.firstGameMid)
        show(dark) { Screen(ui) }
        line("Computer, score 0, 3 dots left")
        capture("game_count_1_11", dark)
    }

    @Test
    fun equalDots() = equal(dark = false)

    @Test
    fun equalDotsDark() = equal(dark = true)

    /** On a small phone the line moves into the top row: "6 left", and the name gives way to the mission note. */
    private fun topRow(dark: Boolean) {
        show(dark) { Screen(ui(CountGames.fewSeedsMid)) }
        line("Computer, score 1, 6 dots left")
        capture("game_count_2_18_320x532", dark)
    }

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun fewSeedsInTheTopRow() = topRow(dark = false)

    @Test
    @Config(qualifiers = "w320dp-h532dp-xhdpi")
    fun fewSeedsInTheTopRowDark() = topRow(dark = true)
}

/** The games of [CountGames] as the screen shows them, for the tests of the computer's count and of a screen held sideways. */
internal object CountUi {
    /**
     * What the screen shows after [move] in [level], as the view model makes it, with the threat
     * highlight off (the setting's default): the computer's face, the boss's numbered dots, the
     * boosters the player may use, and when the player is out of dots, the computer's [outOfDots].
     */
    fun of(level: Level, move: MoveResult, moves: List<Pos>, human: Player, outOfDots: Int? = null): GameUiState {
        val state = move.state
        val capture = move.captures.takeIf { it.isNotEmpty() }?.let { LastCapture(it.first().by, it.sumOf { c -> c.points }) }
        fun inDanger(player: Player) = Hints.dangers(state, player, maxDots = 1).isNotEmpty()
        val humanTurn = state.toMove == human
        return GameUiState(
            state = state,
            lastMove = moves.lastOrNull(),
            thinking = !humanTurn,
            vsComputer = true,
            opponent = OpponentLook.of(state, human, capture, inDanger(human), ending = null, computerInDanger = inDanger(human.opponent)),
            strength = level.strength,
            level = level,
            mission = level.status(state),
            usable = if (humanTurn) Booster.entries.filter { state.canUse(it) }.toSet() else emptySet(),
            bossDots = bossDots(level, moves, human),
            outOfDots = outOfDots,
        )
    }

    fun of(played: CountGames.Played, human: Player, outOfDots: Int? = null): GameUiState = of(played.level, played.last, played.moves, human, outOfDots)

    /** The boss's dots of its last turn of two, numbered until the player's next dot, as the view model keeps them. */
    private fun bossDots(level: Level, moves: List<Pos>, human: Player): List<Pos> {
        var state: GameState = level.newGame()
        var numbered = emptyList<Pos>()
        for (dot in moves) {
            val mover = state.toMove
            numbered = when {
                mover == human || !OpponentLook.bossTurn(state, mover) -> emptyList()
                state.dotsThisTurn == 2 -> listOf(dot)
                else -> numbered + dot
            }
            state = state.play(dot).state
        }
        return numbered
    }
}
