package io.github.pavelya.dots.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.espresso.Espresso
import dots.campaign.Campaign
import dots.campaign.LevelRecord
import dots.campaign.Progress
import dots.daily.DailyClock
import dots.daily.DailyRecord
import dots.daily.Day
import dots.engine.Action
import dots.engine.Booster
import dots.engine.GameRecord
import dots.engine.GameSettings
import dots.engine.Pos
import dots.log.GameLogEntry
import dots.log.Outcome
import io.github.pavelya.dots.BuildConfig
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.age.AgeRule
import io.github.pavelya.dots.ReviewPrompt
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicReference
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.FreeSetup
import io.github.pavelya.dots.data.GameLength
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.data.PuzzleClock
import io.github.pavelya.dots.data.SampleProgress
import io.github.pavelya.dots.game.levelGame
import io.github.pavelya.dots.ui.board.BoardGeometry
import io.github.pavelya.dots.ui.board.LinksShown
import io.github.pavelya.dots.ui.screen.BOARD_TAG
import io.github.pavelya.dots.ui.screen.DEVELOPER_TAPS
import io.github.pavelya.dots.ui.screen.VS_NOTE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.Shadows.shadowOf

/** The routes and Back of docs/design/flows.md, on the whole app. */
@RunWith(RobolectricTestRunner::class)
class NavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication
    private lateinit var nav: NavHostController
    private val visited = mutableSetOf<String>()

    /** Google Play's review prompt does nothing in a test. */
    @Before
    fun `no review prompt`() {
        app.reviews = ReviewPrompt { }
    }

    /** How many times the app has been opened; a new number opens it again, with a new back stack. */
    private var opened by mutableIntStateOf(0)

    /** Saves [progress], opens the app as the player does, and waits for the loading screen to hand over to [route]. */
    private fun launch(progress: Progress = LEVEL_1_PASSED, route: String = Routes.MAP) {
        runBlocking { app.progress.replace(progress) }
        compose.setContent {
            key(opened) {
                val controller = rememberNavController()
                DisposableEffect(controller) {
                    nav = controller
                    val listener = NavController.OnDestinationChangedListener { _, destination, _ -> destination.route?.let { visited += it } }
                    controller.addOnDestinationChangedListener(listener)
                    onDispose { controller.removeOnDestinationChangedListener(listener) }
                }
                DotsApp(controller)
            }
        }
        at(route)
    }

    /** Closes the app and opens it again, from the loading screen; the saved game and progress stay. */
    private fun reopen(route: String) {
        compose.runOnIdle {
            visited.clear()
            opened++
        }
        compose.waitForIdle()
        at(route)
    }

    /** The level code of the saved game, if it is a campaign game. */
    private val savedLevel get() = (app.games.saved(GameMode.CAMPAIGN)?.record as? LevelRecord)?.level?.code

    /**
     * Waits until the screen on top is [route] and drawn: a dialog's window open, a screen's
     * transition over. Only then does Back reach it.
     */
    private fun at(route: String) {
        // Longer than the title page plays, a frame at a time.
        compose.waitUntil(timeoutMillis = 15_000) { nav.currentDestination?.route == route }
        compose.waitForIdle()
    }

    private fun waitFor(text: String, substring: Boolean = false) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty() }

    /** A side's line on the board, or another node TalkBack reads by its description. */
    private fun waitForSide(description: String) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasContentDescription(description)).fetchSemanticsNodes().isNotEmpty() }

    private fun gone(text: String) =
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isEmpty() }

    /** Taps what shows [text], or an icon labelled with it. */
    private fun tap(text: String) = compose.onNode(hasText(text) or hasContentDescription(text)).performClick()

    private fun back() {
        Espresso.pressBack()
        compose.waitForIdle()
    }

    /** Opens [entry] on the current screen, checks it leads to [route], then that Back returns to [returnTo]. */
    private fun visit(entry: String, route: String, returnTo: String = Routes.MAP) {
        tap(entry)
        at(route)
        back()
        at(returnTo)
    }

    private fun openDeveloperMenu() {
        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Version", substring = true)
        compose.onNode(hasText("Version", substring = true)).performScrollTo()
        repeat(DEVELOPER_TAPS) { compose.onNode(hasText("Version", substring = true)).performClick() }
        at(Routes.DEVELOPER)
    }

    @Test
    fun `every route opens, and Back leads back to the map`() {
        launch()

        visit("Today’s puzzle", Routes.DAILY)
        visit(VS_NOTE, Routes.PLAY)
        visit("Rules", Routes.RULES)
        visit("Stats", Routes.STATS)
        visit("Shop", Routes.SHOP)
        visit("Settings", Routes.SETTINGS)

        // Level card, then Boosters over it: Back closes Boosters first.
        compose.onNodeWithContentDescription("Level 1-2, next").performClick()
        at(Routes.LEVEL)
        assertEquals(1, nav.currentBackStackEntry?.arguments?.getInt("world"))
        assertEquals(2, nav.currentBackStackEntry?.arguments?.getInt("number"))
        waitFor("World 1 · Level 2")
        // Boosters opens from a booster chip on the card (a booster on the Level card opens Boosters).
        compose.runOnUiThread { nav.navigate(Routes.boosters(1, 2)) }
        at(Routes.BOOSTERS)
        back()
        at(Routes.LEVEL)
        back()
        at(Routes.MAP)

        // Stats opens no leaderboards or achievements: there is no Google Play Games (decision 0047).
        tap("Stats")
        at(Routes.STATS)
        waitFor("Stars per world")
        compose.onNodeWithText("Leaderboards").assertDoesNotExist()
        compose.onNodeWithText("Achievements").assertDoesNotExist()
        back()
        at(Routes.MAP)

        // The Shop opens on its Themes; an item opens its preview, and Back returns to the Shop.
        tap("Shop")
        at(Routes.SHOP)
        waitFor("Star chart")
        visit("Star chart", Routes.COSMETIC, returnTo = Routes.SHOP)
        back()
        at(Routes.MAP)

        tap("Settings")
        at(Routes.SETTINGS)
        // A debug build, as tests are, offers every theme, piece style and ring effect, so Settings has their rows.
        waitFor("Theme")
        visit("Theme", Routes.THEME, returnTo = Routes.SETTINGS)
        // And the Pieces and Rings rows, each with Standard in use.
        compose.onNode(hasText("Pieces")).performScrollTo()
        visit("Pieces", Routes.PIECES, returnTo = Routes.SETTINGS)
        compose.onNode(hasText("Rings")).performScrollTo()
        visit("Rings", Routes.RINGS, returnTo = Routes.SETTINGS)
        compose.onNodeWithText("Credits and licences").performScrollTo()
        visit("Credits and licences", Routes.SETTINGS_DETAILS, returnTo = Routes.SETTINGS)
        back()
        at(Routes.MAP)

        openDeveloperMenu()
        back()
        at(Routes.SETTINGS)
        back()
        at(Routes.MAP)

        // The chest after level 1-10 opens once that level is passed; Back closes it unopened.
        val tenth = Campaign.level(1, 10)
        val ready = CoroutineScope(Dispatchers.IO).launch { app.progress.replace(Progress(Campaign.levels.take(10).associate { it.code to 1 })) }
        compose.waitUntil(timeoutMillis = 5_000) { ready.isCompleted && app.progress.saved.value?.isReady(Campaign.chests.first()) == true }
        compose.runOnUiThread { nav.navigate(Routes.chest(tenth)) }
        at(Routes.CHEST)
        waitFor("Ten levels done!")
        back()
        at(Routes.MAP)

        tap(VS_NOTE)
        tap("Against the computer")
        startOrResume(GameMode.FREE_PLAY)
        at(Routes.GAME)
        waitForSide("You, score 0, to move")
        compose.onNodeWithContentDescription("Pause").performClick()
        tap("To the map")
        at(Routes.MAP)

        // The developer menu's first start: the loading screen, the title page and a new Level 1.
        openDeveloperMenu()
        compose.onNodeWithText("Show the first start again").performScrollTo().performClick()
        at(Routes.GAME)
        waitFor("Drag to the circled point.")
        assertEquals("1-1", savedLevel)

        // Every route.
        assertEquals(Routes.ALL.toSet(), visited)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `Today's puzzle plays the day's puzzle, with no Restart in Pause, and then offers Resume`() {
        // Noon on Tuesday 5 January 2027, in UTC.
        app.clock = PuzzleClock(millis = { Day(2027, 1, 5).epochDay * DailyClock.DAY_MILLIS + 12 * 3_600_000L }, zone = { TimeZone.getTimeZone("UTC") })
        launch()
        tap("Today’s puzzle")
        at(Routes.DAILY)
        waitFor("No. 5", substring = true)
        tap("Play")
        at(Routes.GAME)
        assertEquals(Day(2027, 1, 5), (app.games.saved(GameMode.DAILY)?.record as? DailyRecord)?.day)
        // The opening goes, and the mission note stays in the corner (TalkBack reads it as one sentence).
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasContentDescription("Mission", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }

        back()
        waitFor("Resume")
        assertTrue(compose.onAllNodes(hasText("Restart")).fetchSemanticsNodes().isEmpty())
        tap("To the map")
        at(Routes.MAP)

        tap("Today’s puzzle")
        at(Routes.DAILY)
        waitFor("Resume")
        tap("Resume")
        at(Routes.GAME)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `before 1 January 2027 Today's puzzle says when the puzzles start`() {
        app.clock = PuzzleClock(millis = { Day(2026, 11, 15).epochDay * DailyClock.DAY_MILLIS }, zone = { TimeZone.getTimeZone("UTC") })
        launch()
        tap("Today’s puzzle")
        at(Routes.DAILY)
        waitFor("The first puzzle comes on", substring = true)
        back()
        at(Routes.MAP)
    }

    @Test
    fun `on the board, Back opens Pause, and How to play returns to Pause`() {
        launch()
        tap(VS_NOTE)
        tap("Two players")
        tap("Start")
        at(Routes.GAME)
        waitForSide("Red, score 0, to move")

        back()
        waitFor("Resume")
        back()
        gone("Resume")
        assertEquals(Routes.GAME, nav.currentDestination?.route)

        compose.onNodeWithContentDescription("Pause").performClick()
        tap("How to play")
        at(Routes.RULES)
        back()
        at(Routes.GAME)
        waitFor("Resume")
        tap("Resume")
        gone("Resume")

        compose.onNode(hasContentDescription("Pause")).performClick()
        tap("To the map")
        at(Routes.MAP)
    }

    @Test
    fun `the chevron on How to play returns to the map, or to Pause`() {
        launch()
        tap("Rules")
        at(Routes.RULES)
        tap("Back")
        at(Routes.MAP)

        tap(VS_NOTE)
        tap("Two players")
        tap("Start")
        at(Routes.GAME)
        waitForSide("Red, score 0, to move")
        compose.onNodeWithContentDescription("Pause").performClick()
        tap("How to play")
        at(Routes.RULES)
        tap("Back")
        at(Routes.GAME)
        waitFor("Resume")
    }

    @Test
    fun `Play the tutorial on How to play starts Level 1 as practice, which changes no progress, and Next plays Level 2`() {
        launch()
        visited.clear()
        tap("Rules")
        at(Routes.RULES)
        tap("Play the tutorial")
        at(Routes.GAME)
        assertEquals("1-1", savedLevel)
        assertTrue(app.games.saved(GameMode.CAMPAIGN)!!.practice)
        waitFor("Drag to the circled point.")

        place(3, 4, size = 7)
        waitFor("You won!")
        tap("Next")
        compose.waitUntil(timeoutMillis = 5_000) { savedLevel == "1-2" }
        assertTrue(app.games.saved(GameMode.CAMPAIGN)!!.practice)
        assertEquals(Routes.GAME, nav.currentDestination?.route)
        assertEquals(LEVEL_1_PASSED, runBlocking { app.progress.progress.first() })

        // The map is under the tutorial: Back opens Pause, once Result has gone.
        gone("You won!")
        back()
        waitFor("To the map")
        tap("To the map")
        at(Routes.MAP)
        assertEquals(setOf(Routes.RULES, Routes.GAME, Routes.MAP), visited)
    }

    @Test
    fun `Replay the tutorial in Settings shows the skipped steps again`() {
        runBlocking { app.settings.update { it.copy(tutorialSkipped = true) } }
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        compose.onNodeWithText("Replay the tutorial").performScrollTo().performClick()
        at(Routes.GAME)
        waitFor("Drag to the circled point.")
        assertEquals("1-1", savedLevel)
        assertTrue(app.games.saved(GameMode.CAMPAIGN)!!.practice)
        assertEquals(false, runBlocking { app.settings.settings.first() }.tutorialSkipped)

        tap("Skip")
        gone("Drag to the circled point.")
        compose.waitUntil(timeoutMillis = 5_000) { runBlocking { app.settings.settings.first() }.tutorialSkipped }
    }

    @Test
    fun `every setting changed in Settings survives a restart`() {
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        waitForSide("Music")
        compose.onNodeWithContentDescription("Music").performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        compose.onNodeWithContentDescription("Sounds").performSemanticsAction(SemanticsActions.SetProgress) { it(45f) }
        for (row in listOf("Vibration", "High-contrast pieces", "Threat highlights", "Links between dots", "Two taps")) {
            compose.onNodeWithText(row).performScrollTo().performClick()
        }
        val changed = AppSettings(musicVolume = 20, effectsVolume = 45, vibration = false, highContrast = true, threatHighlight = true, links = true, placing = PlacingMethod.TWO_TAPS)
        // Watched off the main thread: DataStore runs each save's change on the main thread, so
        // blocking it to read the store while saves are queued would wait forever.
        val stored = AtomicReference<AppSettings>()
        val watching = CoroutineScope(Dispatchers.IO).launch { app.settings.settings.collect { stored.set(it) } }
        compose.waitUntil(timeoutMillis = 5_000) { stored.get() == changed }
        watching.cancel()

        reopen(Routes.MAP)
        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Vibration")
        compose.onNodeWithContentDescription("Music").assert(SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo(20f, 0f..100f)))
        compose.onNodeWithContentDescription("Sounds").assert(SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo(45f, 0f..100f)))
        compose.onNodeWithText("Vibration").assertIsOff()
        compose.onNodeWithText("High-contrast pieces").performScrollTo().assertIsOn()
        compose.onNodeWithText("Threat highlights").performScrollTo().assertIsOn()
        compose.onNodeWithText("Links between dots").performScrollTo().assertIsOn()
        compose.onNodeWithText("Two taps").performScrollTo().assertIsSelected()
        assertEquals(changed, runBlocking { app.settings.settings.first() })
    }

    /** Whether the game board on screen draws the links between touching dots of one side. */
    private fun linksShown() = compose.onNodeWithTag(BOARD_TAG).fetchSemanticsNode().config[LinksShown]

    /** On a mode's step of 1 vs 1: Resume opens its saved game, or Start a new one. */
    private fun startOrResume(mode: GameMode) = tap(if (app.games.saved(mode) != null) "Resume" else "Start")

    /** Opens the saved free game, or a new one, from the map. */
    private fun freePlay() {
        tap(VS_NOTE)
        tap("Against the computer")
        startOrResume(GameMode.FREE_PLAY)
        at(Routes.GAME)
        waitForSide("You, score 0, to move")
    }

    @Test
    fun `links on the board start off, the switch in Settings shows them at once, and they stay on after a restart`() {
        launch()
        freePlay()
        assertEquals(false, linksShown())
        toMap()

        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Links between dots")
        compose.onNodeWithText("Links between dots").performScrollTo().assertIsOff().performClick()
        // Watched off the main thread, as in the test above.
        val stored = AtomicReference<AppSettings>()
        val watching = CoroutineScope(Dispatchers.IO).launch { app.settings.settings.collect { stored.set(it) } }
        compose.waitUntil(timeoutMillis = 5_000) { stored.get()?.links == true }
        watching.cancel()
        back()
        at(Routes.MAP)

        freePlay()
        assertEquals(true, linksShown())

        reopen(Routes.MAP)
        freePlay()
        assertEquals(true, linksShown())
    }

    @Test
    fun `Settings opens each of its pages, and Back returns to Settings`() {
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Send feedback")
        // No Play Games backup row: there is no Google Play Games (decision 0047).
        compose.onNodeWithText("Play Games backup").assertDoesNotExist()
        for ((row, page) in listOf("Privacy" to "privacy", "Credits and licences" to "credits")) {
            compose.onNodeWithText(row).performScrollTo().performClick()
            at(Routes.SETTINGS_DETAILS)
            assertEquals(page, nav.currentBackStackEntry?.arguments?.getString("page"))
            back()
            at(Routes.SETTINGS)
        }
        compose.onNodeWithText("Credits and licences").performScrollTo().performClick()
        at(Routes.SETTINGS_DETAILS)
        compose.onNodeWithText("Open-source licences").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 5_000) { nav.currentBackStackEntry?.arguments?.getString("page") == "licences" }
        compose.waitForIdle()
        back()
        compose.waitUntil(timeoutMillis = 5_000) { nav.currentBackStackEntry?.arguments?.getString("page") == "credits" }
        compose.waitForIdle()
        tap("Back to settings")
        at(Routes.SETTINGS)
    }

    @Test
    fun `Back on the map leaves the app`() {
        launch()

        Espresso.pressBackUnconditionally()

        assertTrue(compose.activity.isFinishing)
    }

    /** Leaves the board for the map through Pause. */
    private fun toMap() {
        compose.onNodeWithContentDescription("Pause").performClick()
        tap("To the map")
        at(Routes.MAP)
    }

    @Test
    fun `free play and two players each keep their own saved game, and Resume on their step resumes them`() {
        launch()
        tap(VS_NOTE)
        tap("Against the computer")
        tap("Start")
        at(Routes.GAME)
        waitForSide("You, score 0, to move")
        val free = app.games.saved(GameMode.FREE_PLAY)
        toMap()

        tap(VS_NOTE)
        tap("Two players")
        tap("Start")
        at(Routes.GAME)
        waitForSide("Red, score 0, to move")
        val two = app.games.saved(GameMode.TWO_PLAYERS)
        toMap()
        // Starting two players kept the free game.
        assertSame(free, app.games.saved(GameMode.FREE_PLAY))

        tap(VS_NOTE)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText("resume your game")).fetchSemanticsNodes().size == 2 }
        tap("Against the computer")
        tap("Resume")
        at(Routes.GAME)
        waitForSide("You, score 0, to move")
        assertSame(free, app.games.saved(GameMode.FREE_PLAY))
        toMap()

        tap(VS_NOTE)
        tap("Two players")
        tap("Resume")
        waitForSide("Red, score 0, to move")
        assertSame(two, app.games.saved(GameMode.TWO_PLAYERS))
        toMap()

        // New game, then Start, replaces the saved game with a new one.
        tap(VS_NOTE)
        tap("Two players")
        tap("New game")
        waitFor("Your saved game ends when this one starts.")
        tap("Start")
        at(Routes.GAME)
        waitForSide("Red, score 0, to move")
        compose.waitUntil(timeoutMillis = 5_000) { app.games.saved(GameMode.TWO_PLAYERS).let { it != null && it !== two } }
        assertSame(free, app.games.saved(GameMode.FREE_PLAY))
    }

    @Test
    fun `1 vs 1 closed on a mode's step opens on who plays the next time`() {
        launch()
        tap(VS_NOTE)
        tap("Two players")
        waitFor("pass the phone, pure rules")
        tap("Close")
        at(Routes.MAP)
        gone("pass the phone, pure rules")

        tap(VS_NOTE)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasContentDescription("Two players, 15 × 15, Short")).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(compose.onAllNodes(hasText("pass the phone, pure rules")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `free play uses the strength reached in the campaign and the board size and length chosen on its step`() {
        launch(SampleProgress.midWorld)
        tap(VS_NOTE)
        tap("Against the computer")
        tap("12 × 12")
        tap("Open-ended")
        compose.waitUntil(timeoutMillis = 5_000) { runBlocking { app.settings.settings.first() }.computerSetup.length == GameLength.OPEN_ENDED }
        tap("Start")
        at(Routes.GAME)
        waitForSide("You, score 0, to move")

        val game = app.games.saved(GameMode.FREE_PLAY)!!
        assertEquals(Campaign.strengthReached(SampleProgress.midWorld).text, game.opponent)
        val settings = (game.record as GameRecord).settings
        assertEquals(12, settings.width)
        assertEquals(null, settings.dotsPerPlayer)
        compose.onNodeWithText("Stop").assertExists()
        // Two players kept its own board and length.
        assertEquals(FreeSetup(), runBlocking { app.settings.settings.first() }.twoPlayerSetup)
    }

    @Test
    fun `the map opens the card of the level tapped, at the player's progress`() {
        launch()
        openDeveloperMenu()
        compose.onNodeWithText("Halfway through World 2").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 5_000) { runBlocking { app.progress.progress.first() } == SampleProgress.midWorld }
        back()
        back()
        at(Routes.MAP)

        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasContentDescription("Level 2-10, next")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Level 2-10, next").performClick()
        at(Routes.LEVEL)
        waitFor("World 2 · Level 10")
        back()
        at(Routes.MAP)

        compose.onNodeWithContentDescription("Level 2-9", substring = true).performClick()
        at(Routes.LEVEL)
        waitFor("World 2 · Level 9")
        back()
        at(Routes.MAP)

        // A locked level says what opens it, over the map; a tap around the note closes it.
        val note = "World 2, level 11, locked. Pass level 2-10 to open it."
        compose.onNodeWithContentDescription("Level 2-11, locked").performClick()
        waitForSide(note)
        // The dimmed map around the note, as TalkBack's Close (a click at its centre would land on the note).
        compose.onNodeWithContentDescription("Close").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasContentDescription(note)).fetchSemanticsNodes().isEmpty() }
        assertEquals(Routes.MAP, nav.currentDestination?.route)

        // Its button opens the level that leads there.
        compose.onNodeWithContentDescription("Level 2-11, locked").performClick()
        waitForSide(note)
        tap("Go to level 2-10")
        at(Routes.LEVEL)
        waitFor("World 2 · Level 10")
        back()
        at(Routes.MAP)
    }

    /**
     * Places a dot on board point ([x], [y]) of a board [size] points across by drag, the default:
     * press the corner point, slide to the point and lift.
     */
    private fun place(x: Int, y: Int, size: Int) {
        compose.onNodeWithTag(BOARD_TAG).performTouchInput {
            val board = BoardGeometry(size, size, width.toFloat(), height.toFloat())
            down(board.center(0, 0))
            moveTo(board.center(x, y))
            up()
        }
    }

    @Test
    fun `a new player's first start opens Level 1, the first tap is a move, and Next shows the map for the first time`() {
        launch(Progress.NONE, route = Routes.GAME)
        assertEquals("1-1", savedLevel)
        waitForSide("You, score 0, to move")
        waitFor("Drag to the circled point.")

        // Level 1-1: the ring around the computer's dot needs one more dot, below it. One press,
        // slide and lift places it: drag is the default.
        place(3, 4, size = 7)
        waitFor("You won!")
        compose.waitUntil(timeoutMillis = 5_000) { runBlocking { app.progress.progress.first() }.stars["1-1"] == 3 }
        waitFor("Level 1-2 is open")
        compose.onNodeWithContentDescription("3 of 3 stars").assertExists()
        // The title page, but no map and no Level card on the way.
        assertEquals(setOf(Routes.LOADING, Routes.TITLE, Routes.GAME), visited)

        tap("Next")
        at(Routes.LEVEL)
        assertEquals(2, nav.currentBackStackEntry?.arguments?.getInt("number"))
        waitFor("World 1 · Level 2")
        back()
        at(Routes.MAP)
        Espresso.pressBackUnconditionally()
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun `a fresh install shows drag chosen in Settings`() {
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        compose.onNodeWithText("Drag").performScrollTo().assertIsSelected()
        compose.onNodeWithText("Two taps").assertIsNotSelected()
    }

    @Test
    fun `a return before Level 1 is passed opens it where the player left off`() {
        // Level 1 left after a dot away from the ring and the computer's reply.
        val first = Campaign.levels.first()
        val start = levelGame(first, threatHighlight = false, now = 0)
        val saved = start.copy(record = start.record.withActions(listOf(Action.Place(Pos(0, 0)), Action.Place(Pos(6, 6)))))
        app.games.start(saved)

        launch(Progress.NONE, route = Routes.GAME)

        assertEquals(setOf(Routes.LOADING, Routes.GAME), visited)
        val resumed = app.games.saved(GameMode.CAMPAIGN)!!
        assertEquals(saved.startedAt, resumed.startedAt)
        assertEquals(saved.record.actions, resumed.record.actions)
        waitForSide("You, score 0, to move")

        // To the map shows the map early; the next start still opens Level 1.
        compose.onNodeWithContentDescription("Pause").performClick()
        tap("To the map")
        at(Routes.MAP)
        compose.onNodeWithContentDescription("Level 1-1, next").assertExists()
        reopen(Routes.GAME)
        assertEquals(saved.startedAt, app.games.saved(GameMode.CAMPAIGN)?.startedAt)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp") // the whole Level card, Start included, fits on the screen
    fun `a return after Level 1 is passed opens the map`() {
        launch(LEVEL_1_PASSED, route = Routes.MAP)
        assertEquals(setOf(Routes.LOADING, Routes.MAP), visited)
        compose.onNodeWithContentDescription("Level 1-2, next").assertExists()

        // A level game left for the map stays saved, and the app still opens on the map.
        compose.onNodeWithContentDescription("Level 1-2, next").performClick()
        at(Routes.LEVEL)
        tap("Start")
        at(Routes.GAME)
        compose.onNodeWithContentDescription("Pause").performClick()
        tap("To the map")
        at(Routes.MAP)
        reopen(Routes.MAP)
        assertEquals(setOf(Routes.LOADING, Routes.MAP), visited)
        assertEquals("1-2", savedLevel)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp") // the whole Level card, Start included, fits on the screen
    fun `a booster on the Level card opens Boosters with the level's counts, and Close returns to the card`() {
        launch()
        compose.onNodeWithContentDescription("Level 1-2, next").performClick()
        at(Routes.LEVEL)
        waitFor("World 1 · Level 2")
        compose.onNodeWithContentDescription("Undo, 1. What it does").performClick()
        at(Routes.BOOSTERS)
        compose.onNode(hasContentDescription("Undo, you have 1. Take back your last dot and the computer’s answer.")).assertExists()
        compose.onNode(hasContentDescription("Bomb, you have 0.", substring = true)).assertExists()
        val inBoosters = hasAnyAncestor(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Boosters"))
        compose.onNode(hasContentDescription("Close") and inBoosters).performClick()
        at(Routes.LEVEL)
        waitFor("World 1 · Level 2")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp") // the whole Level card, Start included, fits on the screen
    fun `a level left for the map is resumed from its card`() {
        launch()
        compose.onNode(hasContentDescription("Level 1-1,", substring = true)).performClick()
        at(Routes.LEVEL)
        tap("Start")
        at(Routes.GAME)
        waitForSide("You, score 0, to move")
        val saved = app.games.saved(GameMode.CAMPAIGN)
        compose.onNodeWithContentDescription("Pause").performClick()
        tap("To the map")
        at(Routes.MAP)

        compose.onNode(hasContentDescription("Level 1-1,", substring = true)).performClick()
        at(Routes.LEVEL)
        waitFor("Resume")
        tap("Resume")
        at(Routes.GAME)
        assertSame(saved, app.games.saved(GameMode.CAMPAIGN))
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp") // the whole Level card, Start included, fits on the screen
    fun `a ready chest on the map opens the Chest, and Keep it keeps its one reward and opens the next level's card`() {
        launch(Progress(Campaign.levels.take(10).associate { it.code to 1 }))
        compose.onNodeWithContentDescription("Chest after level 1-10, ready to open").performClick()
        at(Routes.CHEST)
        waitFor("Ten levels done!")

        // The chest after 1-10 holds one reward, two walls, and no pick (decision 0038).
        tap("Keep it")
        at(Routes.LEVEL)
        waitFor("World 1 · Level 11")
        compose.waitUntil(timeoutMillis = 5_000) { app.progress.saved.value?.boosters == mapOf(Booster.WALL to 2) }
        assertTrue("1-10" in app.progress.saved.value!!.chests)

        // 1-11 allows no walls, but Boosters still shows the two kept, and where they can be used.
        compose.onNodeWithContentDescription("Undo, 1. What it does").performClick()
        at(Routes.BOOSTERS)
        compose.onNode(hasContentDescription("Wall, you have 2. Levels allow it from 2-1.", substring = true)).assertExists()
        back()
        at(Routes.LEVEL)

        back()
        at(Routes.MAP)
        compose.onNodeWithContentDescription("Chest after level 1-10, opened").assertExists()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp") // the whole Level card, Start included, fits on the screen
    fun `Start on another level's card asks before the saved campaign game ends`() {
        val first = Campaign.level(1, 1)
        val move = first.newGame().legalMoves().first()
        app.games.start(levelGame(first, threatHighlight = false, now = 1).copy(record = LevelRecord(first, listOf(Action.Place(move)))))
        launch(Progress(mapOf("1-1" to 2, "1-2" to 2)))

        compose.onNodeWithContentDescription("Level 1-3, next").performClick()
        at(Routes.LEVEL)
        // The card is turned a little and scrolls: its buttons are pressed through their click
        // actions, without scrolling it.
        compose.onNodeWithText("Start").performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Replace your saved game?")
        waitFor("Your unfinished game of level 1-1 ends, and this level takes its place.")
        compose.onNodeWithText("Keep it").performSemanticsAction(SemanticsActions.OnClick)
        gone("Replace your saved game?")
        assertEquals("1-1", savedLevel)

        compose.onNodeWithText("Start").performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Replace your saved game?")
        compose.onNodeWithText("Start").performSemanticsAction(SemanticsActions.OnClick)
        at(Routes.GAME)
        assertEquals("1-3", savedLevel)
    }

    /**
     * Off the main thread, while the main thread keeps running: a save a screen started may still
     * be queued, and DataStore runs each save's change on the thread that asked for it, here the
     * main thread. Blocking it until the reset is done would wait forever.
     */
    @After
    fun `forget the progress and the settings`() {
        val reset = CoroutineScope(Dispatchers.IO).launch {
            app.progress.replace(Progress.NONE)
            app.daily.clear()
            app.settings.update { AppSettings() }
        }
        compose.waitUntil(timeoutMillis = 10_000) { reset.isCompleted }
        app.clock = PuzzleClock()
    }

    private companion object {
        /** Level 1 passed with one star: the app opens on the map, and a replay can earn more. */
        val LEVEL_1_PASSED = Progress(mapOf("1-1" to 1))
    }

    @Test
    fun `Send feedback opens an email to the game's support address, and Settings stays`() {
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Send feedback")
        compose.onNodeWithText("Send feedback").performScrollTo().performClick()

        compose.waitUntil(timeoutMillis = 5_000) { shadowOf(app).peekNextStartedActivity() != null }
        val email = shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_SENDTO, email.action)
        assertEquals("mailto:", email.data.toString())
        assertEquals(listOf("pinfoldsupport@gmail.com"), email.getStringArrayExtra(Intent.EXTRA_EMAIL)?.toList())
        assertEquals("Pinfold feedback", email.getStringExtra(Intent.EXTRA_SUBJECT))
        assertTrue(email.getStringExtra(Intent.EXTRA_TEXT)!!.contains("Pinfold ${BuildConfig.VERSION_NAME}, Android "))
        at(Routes.SETTINGS)
    }

    @Test
    fun `Privacy policy opens the policy's page in the browser, and Privacy stays`() {
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Send feedback")
        compose.onNodeWithText("Privacy").performScrollTo().performClick()
        at(Routes.SETTINGS_DETAILS)
        compose.onNodeWithText("Privacy policy").performClick()

        compose.waitUntil(timeoutMillis = 5_000) { shadowOf(app).peekNextStartedActivity() != null }
        val page = shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, page.action)
        assertEquals("https://pavelya.github.io/dots/privacy/", page.data.toString())
        assertTrue(page.hasCategory(Intent.CATEGORY_BROWSABLE))
        at(Routes.SETTINGS_DETAILS)
    }

    @Test
    fun `a store build has no developer menu, and its route goes back to Settings`() {
        app.debugBuild = false
        launch()
        tap("Settings")
        at(Routes.SETTINGS)
        waitFor("Version", substring = true)
        val version = compose.onNode(hasText("Version", substring = true)).performScrollTo()
        version.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick))
        repeat(DEVELOPER_TAPS) { version.performClick() }
        compose.waitForIdle()
        assertEquals(Routes.SETTINGS, nav.currentDestination?.route)
        assertTrue(Routes.DEVELOPER !in visited)

        // Reached anyway, the route goes back at once, before the menu is drawn.
        compose.runOnUiThread { nav.navigate(Routes.DEVELOPER) }
        at(Routes.SETTINGS)
        assertTrue(Routes.DEVELOPER in visited)
        compose.onNodeWithText("Developer menu").assertDoesNotExist()
    }

    @Test
    fun `a debug build opens the developer menu from seven taps on the version line`() {
        app.debugBuild = true
        launch()
        openDeveloperMenu()
        waitFor("Developer menu")
    }

    @Test
    fun `the developer menu's made-up ages from Google Play apply at once`() {
        app.debugBuild = true
        launch()
        openDeveloperMenu()
        for ((choice, rule, now) in listOf(
            Triple("In such a state, 0–12", AgeRule.CHILD, "Now: no ad offers, Analytics off"),
            Triple("In such a state, 13–15", AgeRule.TEEN, "Now: non-personalised ads only"),
            Triple("In such a state, 18 or over", AgeRule.NO_LIMIT, "Now: ads and Analytics as usual"),
        )) {
            compose.onNodeWithText(choice).performScrollTo().performClick()
            waitForAge(choice, rule)
            compose.onNodeWithText(choice).assertIsSelected()
            compose.onNodeWithText(now).performScrollTo()
        }
        // Back to Google Play's own answer: the tests' phone has no Google Play, so no age range.
        compose.onNodeWithText("In such a state, 0–12").performScrollTo().performClick()
        waitForAge("0–12 again", AgeRule.CHILD)
        compose.onNodeWithText("Google Play’s own answer").performScrollTo().performClick()
        waitForAge("Google Play’s own answer", AgeRule.NO_LIMIT)
        assertEquals(null, app.fakeAge)
    }

    /**
     * Waits for Google Play's made-up answer to [choice]. Its tasks answer through the main
     * thread's queue, which waitForIdle runs; waitUntil alone did not.
     */
    private fun waitForAge(choice: String, rule: AgeRule) {
        repeat(50) {
            if (app.age.value != rule) {
                Thread.sleep(100)
                compose.waitForIdle()
            }
        }
        assertEquals(choice, rule, app.age.value)
    }

    @Test
    fun `the developer menu holds the test settings and shares the game log`() {
        val finished = GameLogEntry.start(GameSettings.POC, "easy", threatHighlight = false, now = 0).copy(outcome = Outcome.FINISHED)
        app.games.finish(finished)
        launch()
        openDeveloperMenu()
        waitFor("1 game in the log, kept on this phone until you share it. It holds your moves and results, nothing else.")

        compose.onNodeWithText("Share the game log").performScrollTo().assertIsEnabled().performClick()

        compose.waitUntil(timeoutMillis = 5_000) { shadowOf(app).peekNextStartedActivity() != null }
        val chooser = shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        val send = chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals(Intent.ACTION_SEND, send.action)
        val uri = send.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)!!
        assertEquals("content://io.github.pavelya.pinfold.logs/games/game-log.txt", uri.toString())
        assertTrue(send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
    }
}
