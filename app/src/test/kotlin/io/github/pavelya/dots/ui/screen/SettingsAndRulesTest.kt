package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.Credits
import io.github.pavelya.dots.data.Notices
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.ui.board.LinksShown
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h900dp-xhdpi")
class SettingsAndRulesTest {
    @get:Rule
    val compose = createComposeRule()

    /** The settings the screen last saved. */
    private var latest = AppSettings()
    private val pages = mutableListOf<SettingsPage>()
    private var developerMenus = 0
    private var replays = 0
    private var feedbacks = 0

    /** Settings over [start], saving each change as the app does: applied to the latest settings. */
    private fun settings(start: AppSettings = AppSettings()) {
        latest = start
        compose.setContent {
            var settings by remember { mutableStateOf(start) }
            SettingsScreen(
                settings,
                onChange = { change -> settings = change(settings); latest = settings },
                version = "1.0",
                onPage = { pages += it },
                onDeveloperMenu = { developerMenus++ },
                onReplayTutorial = { replays++ },
                onFeedback = { feedbacks++ },
                onBack = {},
            )
        }
    }

    @Test
    fun `the volumes change music and sounds, each on its own`() {
        settings()
        compose.onNodeWithContentDescription("Music").performSemanticsAction(SemanticsActions.SetProgress) { it(30f) }
        compose.waitForIdle()
        assertEquals(30, latest.musicVolume)
        assertEquals(AppSettings.DEFAULT_VOLUME, latest.effectsVolume)

        compose.onNodeWithContentDescription("Sounds").performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        compose.waitForIdle()
        assertEquals(0, latest.effectsVolume)
        assertEquals(30, latest.musicVolume)
    }

    @Test
    fun `each switch turns its setting on and off`() {
        settings()
        val switches = listOf<Pair<String, (AppSettings) -> Boolean>>(
            "Vibration" to { s: AppSettings -> s.vibration },
            "High-contrast pieces" to { s: AppSettings -> s.highContrast },
            "Threat highlights" to { s: AppSettings -> s.threatHighlight },
            "Links between dots" to { s: AppSettings -> s.links },
        )
        for ((label, value) in switches) {
            val before = value(latest)
            val row = compose.onNodeWithText(label).performScrollTo()
            if (before) row.assertIsOn() else row.assertIsOff()

            row.performClick()
            assertEquals(label, !before, value(latest))
            if (before) row.assertIsOff() else row.assertIsOn()

            row.performClick()
            assertEquals(label, before, value(latest))
        }
        assertEquals(AppSettings(), latest)
    }

    @Test
    fun `vibration starts on, and high contrast, threats and links start off`() {
        settings()
        compose.onNodeWithText("Vibration").assertIsOn()
        compose.onNodeWithText("High-contrast pieces").assertIsOff()
        compose.onNodeWithText("Threat highlights").assertIsOff()
        compose.onNodeWithText("Links between dots").performScrollTo().assertIsOff()
    }

    @Test
    fun `placing a dot starts as drag, listed first as the default, and two taps can be chosen and changed back`() {
        settings()
        compose.onNodeWithText("Drag").performScrollTo().assertIsSelected()
        compose.onNodeWithText("Two taps").assertIsNotSelected()
        compose.onNode(hasText("Drag") and hasText("default")).assertIsDisplayed()
        compose.onNode(hasText("Two taps") and hasText("default")).assertDoesNotExist()
        val drag = compose.onNodeWithText("Drag").fetchSemanticsNode().boundsInRoot
        val twoTaps = compose.onNodeWithText("Two taps").fetchSemanticsNode().boundsInRoot
        assertTrue("drag is listed above two taps", drag.bottom <= twoTaps.top)

        compose.onNodeWithText("Two taps").performClick()
        assertEquals(PlacingMethod.TWO_TAPS, latest.placing)
        compose.onNodeWithText("Two taps").assertIsSelected()
        compose.onNodeWithText("Drag").assertIsNotSelected()

        compose.onNodeWithText("Drag").performClick()
        assertEquals(PlacingMethod.DRAG, latest.placing)
        compose.onNodeWithText("Drag").assertIsSelected()
    }

    @Test
    fun `the screen shows the saved settings`() {
        settings(AppSettings(vibration = false, highContrast = true, threatHighlight = true, links = true, placing = PlacingMethod.TWO_TAPS, musicVolume = 10, effectsVolume = 90))
        compose.onNodeWithText("Vibration").assertIsOff()
        compose.onNodeWithText("High-contrast pieces").assertIsOn()
        compose.onNodeWithText("Threat highlights").assertIsOn()
        compose.onNodeWithText("Links between dots").performScrollTo().assertIsOn()
        compose.onNodeWithText("Two taps").performScrollTo().assertIsSelected()
        compose.onNodeWithContentDescription("Music").assert(SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo(10f, 0f..100f)))
        compose.onNodeWithContentDescription("Sounds").assert(SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo(90f, 0f..100f)))
    }

    @Test
    fun `seven taps on the version open the developer menu, fewer do not`() {
        settings()
        val version = compose.onNodeWithText("Version 1.0").performScrollTo()
        repeat(DEVELOPER_TAPS - 1) { version.performClick() }
        assertEquals(0, developerMenus)

        version.performClick()
        assertEquals(1, developerMenus)
    }

    @Test
    fun `Help replays the tutorial, sends feedback and opens each of its pages`() {
        settings()
        compose.onNodeWithText("Help").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Replay the tutorial").performScrollTo().performClick()
        assertEquals(1, replays)

        compose.onNodeWithText("Send feedback").performScrollTo().performClick()
        assertEquals(1, feedbacks)

        for (row in listOf("Privacy", "Credits and licences")) {
            compose.onNodeWithText(row).performScrollTo().performClick()
        }
        assertEquals(listOf(SettingsPage.PRIVACY, SettingsPage.CREDITS), pages)
        assertEquals(1, feedbacks)
        // The game is in English only (decision 0036): no Language row.
        compose.onNodeWithText("Language").assertDoesNotExist()
        // No Google Play Games, so no Play Games backup (decision 0047).
        compose.onNodeWithText("Play Games backup").assertDoesNotExist()
    }

    @Test
    fun `Credits names the maker and opens the open-source licences`() {
        compose.setContent { SettingsDetailsScreen(SettingsPage.CREDITS, onPage = { pages += it }, onBack = {}) }
        compose.onNodeWithText("Made by").assertIsDisplayed()
        compose.onNodeWithText("School 25").assertIsDisplayed()

        compose.onNodeWithText("Open-source licences").performScrollTo().performClick()
        assertEquals(listOf(SettingsPage.LICENCES), pages)
    }

    @Test
    fun `the licences page lists every library and prints each licence in full`() {
        compose.setContent { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}) }
        for (library in Credits.libraries) compose.onNodeWithText(library.name).performScrollTo().assertIsDisplayed()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasText("TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(hasText("END OF TERMS AND CONDITIONS", substring = true)).assertExists()
    }

    @Test
    fun `the licences page reads the notices the build wrote, and a row opens its text`() {
        // A debug build's list from the oss-licenses plugin is its one placeholder (A-61).
        compose.setContent { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}) }
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText(Notices.DEBUG_ENTRY)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Notices from the libraries").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(Notices.DEBUG_ENTRY).performScrollTo().performClick()
        compose.onNodeWithText("Licenses are only provided in build variants", substring = true).assertExists()
        compose.onNodeWithText(Notices.DEBUG_ENTRY).performClick()
        compose.onNodeWithText("Licenses are only provided in build variants", substring = true).assertDoesNotExist()
    }

    @Test
    fun `How to play has the header of every page`() {
        var backs = 0
        compose.setContent { DotsTheme { RulesScreen(onBack = { backs++ }, onPlayTutorial = {}) } }
        header("How to play")
        assertEquals(1, backs)
    }

    @Test
    fun `the developer menu has the header of every page`() {
        var backs = 0
        compose.setContent { DotsTheme { DeveloperScreen(onProgress = {}, loggedGames = 0, onShareLog = {}, onBack = { backs++ }) } }
        header("Developer menu")
        assertEquals(1, backs)
    }

    /** TalkBack reads the chevron as the button "Back", no text says it, and [title] is a heading. Taps Back once. */
    private fun header(title: String) {
        compose.onNodeWithText(title).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        compose.onNodeWithText("Back").assertDoesNotExist()
        compose.onNodeWithContentDescription("Back")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .performClick()
    }

    @Test
    fun `How to play shows the seven rules with their pictures, and Play the tutorial`() {
        // The pictures teach the rules, so they show links whatever the player chose (A-20).
        var played = 0
        compose.setContent { DotsTheme { RulesScreen(onBack = {}, onPlayTutorial = { played++ }) } }

        for (title in listOf("Placing", "Capturing", "Empty rings", "The border", "How a game ends", "Rocks and pearls", "Holes")) {
            compose.onNodeWithText(title).assertExists()
        }
        // How a game ends covers both endings: the dot budget and an open-ended game (A-19).
        compose.onNodeWithText("the game ends when all are placed", substring = true).assertExists()
        compose.onNodeWithText("In an open-ended game", substring = true).assertExists()
        compose.onNodeWithText("taps Done", substring = true).assertExists()
        compose.onNodeWithContentDescription("A red ring of four dots has captured a blue dot.").assertExists()
        compose.onNodeWithContentDescription("A red ring of four dots around an empty point.").assertExists()
        compose.onNodeWithContentDescription("A blue dot on the edge, with red dots around it, is safe.").assertExists()
        // Rocks and pearls uses the words of the Level card and the level note (D-37).
        compose.onNodeWithText("No dot can go on a rock, but a ring can pass over one.", substring = true).assertExists()
        compose.onNodeWithText("A dot captured on a pearl counts as 2 dots, whoever captures it.", substring = true).assertExists()
        compose.onNodeWithContentDescription(
            "A red ring of six dots passes over a rock and captures a blue dot on a pearl, which counts as 2 dots.",
        ).assertExists()
        // Holes keep the Level card's two holes lines, safe and open (A-42).
        compose.onNodeWithText("holes are safe: a dot next to a hole can never be captured.", substring = true).assertExists()
        compose.onNodeWithText(
            "holes are open: a ring can go round a hole, so a dot next to one can be captured.",
            substring = true,
        ).assertExists()
        compose.onNodeWithContentDescription(
            "A blue dot next to a hole, with red dots on its other sides. Where holes are safe, it cannot be captured.",
        ).assertExists()
        val pictures = compose.onAllNodes(SemanticsMatcher.keyIsDefined(LinksShown)).fetchSemanticsNodes()
        assertEquals(7, pictures.size)
        assertTrue(pictures.all { it.config[LinksShown] })

        compose.onNodeWithText("Play the tutorial").assertIsDisplayed().performClick()
        assertEquals(1, played)
    }

    @Test
    fun `the rocks and pearls picture captures one dot on a pearl, worth 2`() {
        val picture = RulePictures.rocksAndPearls
        assertEquals("the ring's dot on a pearl counts as 2 dots", 2, picture.score(Player.RED))
        assertEquals(0, picture.score(Player.BLUE))
    }

    @Test
    fun `the holes picture's blue dot is safe next to a safe hole, and taken next to an open one`() {
        val picture = RulePictures.holes
        assertTrue("the picture has a hole in the middle", picture.isHole(2, 2))
        assertEquals(0, picture.score(Player.RED))
        // Red's ring round the hole and the blue dot: it captures only where holes are open.
        fun ringRound(holesAreBorder: Boolean) = GameState.fromAscii(
            """
            ..R..
            .RBR.
            .R-R.
            .....
            .....
            """,
            holesAreBorder = holesAreBorder,
        ).play(Pos(2, 3)).state.score(Player.RED)
        assertEquals("safe holes shelter the blue dot", 0, ringRound(holesAreBorder = true))
        assertEquals("open holes do not", 1, ringRound(holesAreBorder = false))
    }
}
