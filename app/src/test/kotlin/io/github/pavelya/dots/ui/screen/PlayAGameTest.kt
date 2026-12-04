package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.BoardSize
import io.github.pavelya.dots.data.FreeSetup
import io.github.pavelya.dots.data.GameLength
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.game.FreeGame
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 1 vs 1 over the map, in its two steps (game-screens.md, "1 vs 1: who plays, then the board"):
 * who plays, then the mode's setup and Start, or its saved game with Resume and New game.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h900dp-xhdpi")
class PlayAGameTest {
    @get:Rule
    val compose = createComposeRule()

    private var latest = AppSettings()
    private val played = mutableListOf<Pair<GameMode, Boolean>>()
    private var closed = 0

    /** The note as the app shows it, with 24 dp of status bar and 12 of gesture bar, and its own settings. */
    private fun show(saved: Set<GameMode> = emptySet(), start: AppSettings = AppSettings(), reduceMotion: Boolean = false) {
        latest = start
        compose.setContent {
            var settings by remember { mutableStateOf(start) }
            CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
                DotsTheme {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 12.dp)) {
                        PlayAGameNote(
                            saved = saved.associateWith { FreeGame.saved },
                            settings = settings,
                            onSettings = { change -> settings = change(settings); latest = settings },
                            onPlay = { mode, replace -> played += mode to replace },
                            onClose = { closed++ },
                        )
                    }
                }
            }
        }
    }

    private fun tap(text: String) = compose.onNode(hasText(text) or hasContentDescription(text)).performClick()

    private fun gone(text: String) = assertTrue("$text is still shown", compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isEmpty())

    @Test
    fun `who plays: two cards that say their board and length, and no link`() {
        show(start = AppSettings(twoPlayerSetup = FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED)))
        compose.onNodeWithText("1 vs 1").assertIsDisplayed()
        compose.onNodeWithText("15 × 15 · Short").assertIsDisplayed()
        compose.onNodeWithText("20 × 20 · Open-ended").assertIsDisplayed()
        // TalkBack reads each card as one sentence with commas.
        compose.onNodeWithContentDescription("Against the computer, 15 × 15, Short").assertIsDisplayed()
        compose.onNodeWithContentDescription("Two players, 20 × 20, Open-ended").assertIsDisplayed()
        assertTrue(compose.onAllNodes(hasText("change", substring = true)).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasContentDescription("Back to who plays")).fetchSemanticsNodes().isEmpty())
        assertEquals("1 vs 1", paneTitle())
        assertTrue(played.isEmpty())
    }

    @Test
    fun `a card opens its step, and Start starts a new game of that mode`() {
        show()
        tap("Against the computer")
        assertEquals("Against the computer", paneTitle())
        compose.onNodeWithText("plays at your campaign strength").assertIsDisplayed()
        compose.onNodeWithText("15 × 15").assertIsSelected()
        compose.onNodeWithText("Short").assertIsSelected()
        compose.onNodeWithText("Each side places 33 dots. More captures wins.").assertIsDisplayed()
        gone("Two players")
        tap("Start")
        assertEquals(listOf(GameMode.FREE_PLAY to true), played)

        tap("Back to who plays")
        assertEquals("1 vs 1", paneTitle())
        tap("Two players")
        assertEquals("Two players", paneTitle())
        compose.onNodeWithText("pass the phone, pure rules").assertIsDisplayed()
        tap("Start")
        assertEquals(GameMode.TWO_PLAYERS to true, played.last())
    }

    @Test
    fun `a choice changes only its own mode's setup, and its card says so`() {
        show()
        tap("Two players")
        tap("20 × 20")
        compose.onNodeWithText("60 dots").assertIsDisplayed()
        compose.onNodeWithText("120 dots").assertIsDisplayed()
        compose.onNodeWithText("Each side places 60 dots. More captures wins.").assertIsDisplayed()
        tap("Open-ended")
        compose.onNodeWithText("Open-ended").assertIsSelected()
        compose.onNodeWithText("As on paper. Tap Stop once your dots are safe.").assertIsDisplayed()
        assertEquals(FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED), latest.twoPlayerSetup)
        assertEquals(FreeSetup(), latest.computerSetup)

        tap("Back to who plays")
        compose.onNodeWithContentDescription("Two players, 20 × 20, Open-ended").assertIsDisplayed()
        compose.onNodeWithContentDescription("Against the computer, 15 × 15, Short").assertIsDisplayed()

        // Against the computer still opens on its own setup.
        tap("Against the computer")
        compose.onNodeWithText("15 × 15").assertIsSelected()
        compose.onNodeWithText("Short").assertIsSelected()
    }

    @Test
    fun `a saved game: Resume resumes it, and New game then Start replaces it`() {
        show(saved = setOf(GameMode.FREE_PLAY))
        compose.onNodeWithContentDescription("Against the computer, resume your game").assertIsDisplayed()
        compose.onNodeWithContentDescription("Two players, 15 × 15, Short").assertIsDisplayed()

        tap("Against the computer")
        compose.onNodeWithText("Your saved game").assertIsDisplayed()
        compose.onNodeWithText("15 × 15 · Short · 9 dots left").assertIsDisplayed()
        compose.onNodeWithText("You 4 · Computer 1").assertIsDisplayed()
        gone("Start")
        tap("Resume")
        assertEquals(listOf(GameMode.FREE_PLAY to false), played)

        tap("New game")
        compose.onNodeWithText("Your saved game ends when this one starts.").assertIsDisplayed()
        compose.onNodeWithText("15 × 15").assertIsSelected()
        gone("Resume")
        tap("Start")
        assertEquals(GameMode.FREE_PLAY to true, played.last())

        // Two players has nothing saved: its step is the setup, with no line about a saved game.
        tap("Back to who plays")
        tap("Two players")
        compose.onNodeWithText("Start").assertIsDisplayed()
        gone("Your saved game ends when this one starts.")
        gone("Your saved game")
    }

    @Test
    fun `Back returns from the setup after New game to the saved game, then to who plays`() {
        show(saved = setOf(GameMode.FREE_PLAY))
        tap("Against the computer")
        tap("New game")
        Espresso.pressBack()
        compose.onNodeWithText("Resume").assertIsDisplayed()
        gone("Your saved game ends when this one starts.")
        Espresso.pressBack()
        assertEquals("1 vs 1", paneTitle())
        compose.onNodeWithText("resume your game").assertIsDisplayed()
        assertEquals(0, closed)

        // A card opens its step afresh, on the saved game; the Back icon also returns to who plays.
        tap("Against the computer")
        tap("New game")
        tap("Back to who plays")
        tap("Against the computer")
        compose.onNodeWithText("Resume").assertIsDisplayed()
        gone("Start")
    }

    @Test
    fun `Close closes the note, from either step`() {
        show()
        tap("Close")
        tap("Two players")
        tap("Close")
        assertEquals(2, closed)
        assertTrue(played.isEmpty())
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun `on a small phone every step fits without scrolling, and every button and choice is at least 48 dp`() {
        show(saved = setOf(GameMode.FREE_PLAY), start = AppSettings(twoPlayerSetup = FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED)))
        checkStep("who plays")
        tap("Against the computer")
        checkStep("the saved game")
        tap("New game")
        checkStep("after New game")
        tap("Back to who plays")
        tap("Two players")
        checkStep("Two players' setup")
    }

    /** The note doesn't scroll, and each thing that can be tapped is at least 48 × 48 dp. */
    private fun checkStep(step: String) {
        val range = compose.onNode(hasScrollAction()).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals("$step scrolls by (px)", 0f, range.maxValue(), 0.5f)
        val density = compose.density.density
        for (node in compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()) {
            val width = node.size.width / density
            val height = node.size.height / density
            assertTrue("$step: ${label(node)} is $width x $height dp", width >= 47.5f && height >= 47.5f)
        }
    }

    private fun label(node: SemanticsNode): String =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
            ?: node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
            ?: "a node"

    /** The pane title TalkBack announces for the step shown. */
    private fun paneTitle(): String =
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)).fetchSemanticsNode().config[SemanticsProperties.PaneTitle]

    /** The note's height in dp, which eases between the steps. */
    private fun noteHeight(): Float =
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)).fetchSemanticsNode().size.height / compose.density.density

    /** Taps [text] with the clock stopped, then lets the tap's change start its motion. */
    private fun tapStill(text: String) {
        tap(text)
        repeat(3) { compose.mainClock.advanceTimeByFrame() }
    }

    @Test
    fun `a card turns the note into its step in 300 ms, Back turns it back in 200 ms, and New game swaps in 300 ms`() {
        compose.mainClock.autoAdvance = false
        show(saved = setOf(GameMode.FREE_PLAY))
        compose.mainClock.advanceTimeBy(1_000)
        val cards = noteHeight()

        tapStill("Against the computer")
        compose.mainClock.advanceTimeBy(150)
        val halfway = noteHeight()
        compose.mainClock.advanceTimeBy(170)
        val step = noteHeight()
        assertTrue("halfway $halfway dp lies between the cards ($cards) and the step ($step)", halfway > minOf(cards, step) && halfway < maxOf(cards, step))
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals("the step's height after 300 ms", noteHeight(), step, 0.5f)

        tapStill("New game")
        compose.mainClock.advanceTimeBy(150)
        val swapping = noteHeight()
        compose.mainClock.advanceTimeBy(170)
        val setup = noteHeight()
        assertTrue("halfway $swapping dp lies between the saved game ($step) and the setup ($setup)", swapping > step && swapping < setup)
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals("the setup's height after 300 ms", noteHeight(), setup, 0.5f)

        tapStill("Back to who plays")
        compose.mainClock.advanceTimeBy(100)
        val back = noteHeight()
        assertTrue("halfway back $back dp lies between the step ($setup) and the cards ($cards)", back > minOf(cards, setup) && back < maxOf(cards, setup))
        compose.mainClock.advanceTimeBy(120)
        assertEquals("the cards' height after 200 ms", cards, noteHeight(), 0.5f)
    }

    @Test
    fun `with animations removed the steps change at once`() {
        compose.mainClock.autoAdvance = false
        show(saved = setOf(GameMode.FREE_PLAY), reduceMotion = true)
        compose.mainClock.advanceTimeBy(100)
        val cards = noteHeight()
        tapStill("Against the computer")
        val step = noteHeight()
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals("the step at once", noteHeight(), step, 0.5f)
        assertTrue(step != cards)

        tapStill("New game")
        val setup = noteHeight()
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals("the setup at once", noteHeight(), setup, 0.5f)
        assertTrue(setup > step)

        tapStill("Back to who plays")
        assertEquals("the cards at once", cards, noteHeight(), 0.5f)
    }
}
