package io.github.pavelya.dots.ui.screen

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.CampaignMap
import dots.campaign.Level
import dots.campaign.Progress
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.GameTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The lock notes on the map (game-screens.md, "Lock notes"; canvas frames `lock-*`): a locked
 * level, a chest still ahead, a locked world, and a locked world an update added. Reference images
 * in app/src/test/screenshots; they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class LockNoteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val opened = mutableListOf<Level>()
    private var chests = 0

    private fun show(map: CampaignMap, dark: Boolean = false, newWorlds: Set<Int> = emptySet()) {
        val actions = MapActions(
            onLevel = { opened += it },
            onDaily = {}, onPlay = {}, onRules = {}, onStats = {}, onShop = {}, onSettings = {},
            onChest = { chests++ },
        )
        compose.setContent {
            DotsTheme(GameTheme.NOTEBOOK, dark) {
                Surface { MapScreen(map, actions, streak = 6, newWorlds = newWorlds) }
            }
        }
    }

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")

    /** As the canvas's map frame, and the lock-level and lock-chest frames: 1-1 to 1-6 passed, 1-7 next. */
    private val worldOne = Progress(
        Campaign.levels.take(6).associate { it.code to if (it.number == 6) 1 else if (it.number == 5) 2 else 3 },
    )

    /**
     * As the lock-world frames: Worlds 1 and 2 passed with 45 stars, 1-1 to 1-3 with all three, and
     * World 3 up to [last], [twos] of its levels with two stars.
     */
    private fun worldThree(last: Int, twos: Int) = Progress(
        Campaign.levels.filter { it.world < 3 || it.world == 3 && it.number <= last }.associate { level ->
            level.code to when {
                level.world == 1 && level.number <= 3 -> 3
                level.world == 1 && level.number <= 7 -> 2
                level.world == 3 && level.number <= twos -> 2
                else -> 1
            }
        },
    )

    /** World 3's boss next: World 4 waits for it and for stars. World 3 has 24 stars, the player 69. */
    private val bossNext = worldThree(last = 19, twos = 5)

    /** World 3's boss passed: World 4 waits only for stars, 68 of 75. */
    private val starsOnly = worldThree(last = 20, twos = 3)

    private fun levelNote(dark: Boolean = false) {
        show(Campaign.map(worldOne), dark)
        compose.onNodeWithContentDescription("Level 1-12, locked").performClick()
    }

    private fun chestNote(dark: Boolean = false) {
        show(Campaign.map(worldOne), dark)
        compose.onNodeWithContentDescription("Chest after level 1-10, locked").performClick()
    }

    /** At World 4's banner, with World 3's boss at the foot of the list, as the frame lays it out. */
    private fun worldNote(dark: Boolean = false) {
        show(Campaign.map(bossNext), dark)
        compose.onNodeWithTag(MAP_PATH_TAG).performScrollToKey("3-20")
        compose.onNodeWithText("Sea").performClick()
    }

    private fun newWorldNote(dark: Boolean = false) {
        show(Campaign.map(starsOnly), dark, newWorlds = setOf(4))
        compose.onNodeWithText("Sea").performClick()
    }

    private val levelSaid = "World 1, level 12, locked. Pass levels 1-7 to 1-11 to open it."
    private val chestSaid = "World 1, chest, locked. Pass levels 1-7 to 1-10 to open it."
    private val worldSaid = "World 4, Sea, locked. Opens when you pass level 3-20, Comet. Stars needed: 75. You have 69."
    private val newWorldSaid = "World 4, Sea, new, locked. Stars needed: 75. You have 68. Level 1-4 has stars left to win."

    @Test
    fun `a locked level's note, as the lock-level frame`() {
        levelNote()
        compose.onNodeWithContentDescription(levelSaid).assertIsDisplayed()
        capture("lock_level")
    }

    @Test
    fun `a locked level's note, dark`() {
        levelNote(dark = true)
        capture("lock_level_dark")
    }

    @Test
    fun `a chest still ahead, as the lock-chest frame`() {
        chestNote()
        compose.onNodeWithContentDescription(chestSaid).assertIsDisplayed()
        capture("lock_chest")
        assertEquals(0, chests)
    }

    @Test
    fun `a chest still ahead, dark`() {
        chestNote(dark = true)
        capture("lock_chest_dark")
    }

    @Test
    fun `a locked world, as the lock-world frame`() {
        worldNote()
        compose.onNodeWithContentDescription(worldSaid).assertIsDisplayed()
        capture("lock_world")
    }

    @Test
    fun `a locked world, dark`() {
        worldNote(dark = true)
        capture("lock_world_dark")
    }

    @Test
    fun `a locked world an update added, as the lock-world-new frame`() {
        newWorldNote()
        compose.onNodeWithContentDescription(newWorldSaid).assertIsDisplayed()
        capture("lock_world_new")
    }

    @Test
    fun `a locked world an update added, dark`() {
        newWorldNote(dark = true)
        capture("lock_world_new_dark")
    }

    @Test
    fun `TalkBack reads the note's words as one item, then the button, then the dimmed map as Close, and nothing under it`() {
        levelNote()
        compose.onNodeWithContentDescription(levelSaid).assertIsDisplayed()
        compose.onNodeWithText("Go to level 1-7").assertIsDisplayed()
        val close = compose.onNodeWithContentDescription("Close").fetchSemanticsNode()
        assertEquals(1f, close.config[SemanticsProperties.TraversalIndex])
        // The words are not read one by one, and the map under the note is not read at all.
        assertTrue(compose.onAllNodes(hasContentDescription("Level 1-7, next")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasContentDescription("Settings")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasText("Level 12")).fetchSemanticsNodes().isEmpty())
    }

    /** Taps Go to level [code]: the level's card opens, the note goes, and the map shows the level high on the screen. */
    private fun goTo(code: String, stop: String) {
        compose.onNodeWithText("Go to level $code").performClick()
        compose.waitForIdle()
        assertEquals(listOf(code), opened.map { it.code })
        assertTrue(compose.onAllNodes(hasContentDescription("Close")).fetchSemanticsNodes().isEmpty())
        val bounds = compose.onNodeWithContentDescription(stop).assertIsDisplayed().getBoundsInRoot()
        assertTrue("$code at $bounds: high on the screen, above the card", bounds.top.value in 150f..300f)
    }

    @Test
    fun `Go to level opens the card of the next level for a locked level`() {
        levelNote()
        goTo("1-7", "Level 1-7, next")
    }

    @Test
    fun `Go to level opens the card of the next level for a chest`() {
        chestNote()
        goTo("1-7", "Level 1-7, next")
        assertEquals(0, chests)
    }

    @Test
    fun `Go to level opens the card of the boss for a world that waits for it`() {
        worldNote()
        goTo("3-20", "Level 3-20, Comet, next")
    }

    @Test
    fun `Go to level opens the card of the first level with stars left for a world that waits for stars`() {
        newWorldNote()
        goTo("1-4", "Level 1-4, 2 stars")
    }

    @Test
    fun `a locked level in a locked world gets the world's note`() {
        show(Campaign.map(bossNext))
        compose.onNodeWithTag(MAP_PATH_TAG).performScrollToKey("4-2")
        compose.onNodeWithContentDescription("Level 4-2, locked").performClick()
        compose.onNodeWithContentDescription(worldSaid).assertIsDisplayed()
    }

    @Test
    fun `a tap on the map around the note closes it and opens nothing under it`() {
        show(Campaign.map(worldOne))
        // Level 1-13 sits above the note: the tap lands on its stop, under the dimmed map.
        val under = compose.onNodeWithContentDescription("Level 1-13, locked").getBoundsInRoot()
        compose.onNodeWithContentDescription("Level 1-12, locked").performClick()
        compose.onNodeWithContentDescription("Close").assertExists()
        val note = compose.onNodeWithContentDescription(levelSaid).getBoundsInRoot()
        assertTrue("1-13 ($under) above the note ($note)", under.bottom < note.top)
        compose.onRoot().performTouchInput { click(Offset(((under.left + under.right) / 2).toPx(), ((under.top + under.bottom) / 2).toPx())) }
        compose.waitForIdle()
        assertTrue(compose.onAllNodes(hasContentDescription("Close")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasContentDescription(levelSaid)).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasContentDescription("level 13", substring = true)).fetchSemanticsNodes().isEmpty())
        assertTrue(opened.isEmpty())
        // The map takes taps again.
        compose.onNodeWithContentDescription("Level 1-7, next").performClick()
        assertEquals(listOf("1-7"), opened.map { it.code })
    }

    @Test
    fun `Back closes the note and opens nothing`() {
        chestNote()
        compose.onNodeWithContentDescription(chestSaid).assertIsDisplayed()
        Espresso.pressBack()
        compose.waitUntil(timeoutMillis = 3_000) { compose.onAllNodes(hasContentDescription(chestSaid)).fetchSemanticsNodes().isEmpty() }
        assertTrue(compose.onAllNodes(hasContentDescription("Close")).fetchSemanticsNodes().isEmpty())
        assertTrue(opened.isEmpty())
        assertEquals(0, chests)
    }

    @Test
    fun `with no level that leads to a world, the button says OK and closes the note`() {
        val first = Campaign.worlds[0]
        // A world that needs more stars than the levels before it give, and all of them won.
        val far = Campaign.worlds[1].copy(starsToOpen = first.maxStars + 1)
        show(CampaignMap.of(listOf(first, far), Progress(first.levels.associate { it.code to 3 })))
        compose.onNodeWithText("Garden").performClick()
        compose.onNodeWithContentDescription("World 2, Garden, locked. Stars needed: 46. You have 45.").assertIsDisplayed()
        compose.onNodeWithText("OK").performClick()
        compose.waitForIdle()
        assertTrue(compose.onAllNodes(hasContentDescription("Close")).fetchSemanticsNodes().isEmpty())
        assertTrue(opened.isEmpty())
    }
}
