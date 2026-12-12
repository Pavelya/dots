package io.github.pavelya.dots.ui.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.Chest
import dots.campaign.Level
import dots.campaign.Progress
import io.github.pavelya.dots.data.SampleProgress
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

/** What TalkBack reads on the map's 1 vs 1 note (game-screens.md, "1 vs 1", The words). */
internal const val VS_NOTE = "1 vs 1: the computer or a friend. No levels, any board."

/**
 * The world map at different points of the campaign. Reference images in
 * app/src/test/screenshots; they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class MapScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<Level>()
    private val chests = mutableListOf<Chest>()
    private var played = 0

    private fun show(progress: Progress, theme: GameTheme = GameTheme.NOTEBOOK, dark: Boolean = false) {
        val map = Campaign.map(progress)
        val actions = MapActions(
            onLevel = { opened += it },
            onDaily = {}, onPlay = { played++ }, onRules = {}, onStats = {}, onShop = {}, onSettings = {},
            onChest = { chests += it },
        )
        compose.setContent {
            DotsTheme(theme, dark) {
                Surface { MapScreen(map, actions) }
            }
        }
    }

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")

    @Test
    fun `a new player sees level 1-1 as next, near the thumb`() {
        show(Progress.NONE)

        compose.onNodeWithContentDescription("Level 1-1, next").assertIsDisplayed()
        compose.onNodeWithContentDescription("World 1, Countryside, Novice, 0 of 45 stars").assertIsDisplayed()
        capture("map_new_player")
    }

    /** As the canvas's `map` frame: levels 1-5 and 1-6 passed with 2 stars and 1, 1-7 next. */
    private val canvasProgress = Progress(
        Campaign.levels.take(6).associate { it.code to if (it.number == 6) 1 else if (it.number == 5) 2 else 3 },
    )

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 1's map page has its doodles beside the path, as the canvas map frame`() {
        show(canvasProgress)

        compose.onNodeWithContentDescription("Level 1-7, next").assertIsDisplayed()
        capture("map_world_1_page")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 1's map page, dark`() {
        show(canvasProgress, dark = true)
        capture("map_world_1_page_dark")
    }

    /**
     * Every world before [world] passed with 3 stars, then its levels up to [next] - 1; as the
     * canvas's `map-world-2` to `-4` frames when [next] is 12 (10 with 2 stars, 11 with 1).
     */
    private fun upTo(world: Int, next: Int) = Progress(
        Campaign.levels.filter { it.world < world || it.world == world && it.number < next }.associate {
            it.code to if (it.world == world && it.number == next - 1) 1 else if (it.world == world && it.number == next - 2) 2 else 3
        },
    )

    private fun page(world: Int, next: Int, name: String, dark: Boolean = false) {
        show(upTo(world, next), dark = dark)
        compose.onNodeWithContentDescription("Level $world-$next, next", substring = true).assertIsDisplayed()
        capture(name)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 2's map page, as the canvas map-world-2 frame`() = page(2, 12, "map_world_2_page")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 2's map page, dark`() = page(2, 12, "map_world_2_page_dark", dark = true)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 2's boss stop, the shed`() = page(2, 19, "map_world_2_boss")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 3's map page, as the canvas map-world-3 frame`() = page(3, 12, "map_world_3_page")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 3's map page, dark`() = page(3, 12, "map_world_3_page_dark", dark = true)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 3's boss stop, the observatory`() = page(3, 19, "map_world_3_boss")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 4's map page, as the canvas map-world-4 frame`() = page(4, 12, "map_world_4_page")

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 4's map page, dark`() = page(4, 12, "map_world_4_page_dark", dark = true)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `world 4's boss stop, the tower`() = page(4, 19, "map_world_4_boss")

    @Test
    fun `mid-world, the map opens at the next level with the stars earned below it`() {
        show(SampleProgress.midWorld)

        compose.onNodeWithContentDescription("Level 2-10, next").assertIsDisplayed()
        compose.onNodeWithContentDescription("Level 2-9, 1 star").assertIsDisplayed()
        compose.onNodeWithContentDescription("World 2, Garden", substring = true).assertIsDisplayed()
        capture("map_mid_world")
    }

    @Test
    fun `mid-world, dark`() {
        show(SampleProgress.midWorld, dark = true)
        capture("map_mid_world_dark")
    }

    @Test
    fun `a completed world opens the next one`() {
        show(SampleProgress.worldComplete)

        compose.onNodeWithContentDescription("Level 2-1, next").assertIsDisplayed()
        compose.onNodeWithText("Garden").assertIsDisplayed()
        compose.onNodeWithContentDescription("World 2, Garden, Apprentice, 0 of 60 stars").assertIsDisplayed()
        compose.onNodeWithContentDescription("Level 1-15, Ink Bottle, 3 stars").assertIsDisplayed()
        capture("map_world_complete")
    }

    @Test
    fun `a locked world says the stars it needs`() {
        show(SampleProgress.worldNeedsStars)

        compose.onNodeWithText("Stars needed: 20. You have 15.").assertIsDisplayed()
        compose.onNodeWithContentDescription("World 1, Countryside, Apprentice, 15 of 45 stars").assertIsDisplayed()
        capture("map_world_needs_stars")

        // Its lock note says the same, and leads to the first level with stars left to win.
        compose.onNodeWithText("Garden").performClick()
        compose.onNodeWithContentDescription("World 2, Garden, locked. Stars needed: 20. You have 15. Level 1-1 has stars left to win.").assertIsDisplayed()
        compose.onNodeWithText("Go to level 1-1").assertIsDisplayed()
        assertTrue(opened.isEmpty())
    }

    @Test
    fun `the title shows beside the stars, and the chest after level 10 is ready once it is passed`() {
        show(Progress(Campaign.levels.take(10).associate { it.code to 2 }))

        compose.onNodeWithContentDescription("World 1, Countryside, Apprentice, 20 of 45 stars").assertIsDisplayed()
        compose.onNodeWithContentDescription("Chest after level 1-10, ready to open").assertIsDisplayed()
        capture("map_chest_ready")

        compose.onNodeWithContentDescription("Chest after level 1-10, ready to open").performClick()
        assertEquals(listOf(Campaign.chests.first()), chests)
    }

    @Test
    fun `a chest still ahead says which levels open it`() {
        show(Progress.NONE)
        compose.onNodeWithTag(MAP_PATH_TAG).performScrollToNode(hasContentDescription("Chest after level 1-10", substring = true))
        compose.onNodeWithContentDescription("Chest after level 1-10, locked").performClick()
        compose.onNodeWithContentDescription("World 1, chest, locked. Pass levels 1-1 to 1-10 to open it.").assertIsDisplayed()
        assertTrue(chests.isEmpty())
    }

    @Test
    fun `an opened chest is open and empty on the path, and does nothing`() {
        val chest = Campaign.chests.first()
        // Level 1-10 passed and its chest opened: 1-11 is next, with the chest right below it.
        show(Progress(Campaign.levels.take(10).associate { it.code to 3 }).open(chest, chest.choices.first()))

        compose.onNodeWithContentDescription("Chest after level 1-10, opened").assertIsDisplayed()
        capture("map_chest_opened")
        compose.onNodeWithContentDescription("Chest after level 1-10, opened").performClick()
        assertTrue(chests.isEmpty())
    }

    @Test
    fun `the entries over the map lead where the flows say`() {
        val tapped = mutableListOf<String>()
        val actions = MapActions(
            onLevel = {},
            onDaily = { tapped += "daily" }, onPlay = { tapped += "play" }, onRules = { tapped += "rules" },
            onStats = { tapped += "stats" }, onShop = { tapped += "shop" }, onSettings = { tapped += "settings" },
        )
        val map = Campaign.map(Progress.NONE)
        compose.setContent { MaterialTheme(colorScheme = lightColorScheme()) { Surface { MapScreen(map, actions) } } }

        compose.onNodeWithText("Today’s puzzle").performClick()
        compose.onNodeWithContentDescription(VS_NOTE).performClick()
        compose.onNodeWithText("Rules").performClick()
        compose.onNodeWithText("Stats").performClick()
        compose.onNodeWithText("Shop").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()

        assertEquals(listOf("daily", "play", "rules", "stats", "shop", "settings"), tapped)
    }

    @Test
    fun `1 vs 1 is one button, read as one sentence, and there is no Play a game button`() {
        show(canvasProgress)

        compose.onNodeWithContentDescription(VS_NOTE).assertIsDisplayed().performClick()
        assertEquals(1, played)
        // The title and the two lines are read once, as one sentence, not one by one.
        assertTrue(compose.onAllNodes(hasText("1 vs 1")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasText("the computer or a friend")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasText("Play a game")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `1 vs 1 sits in the bottom right corner, and the next level opens above it`() = vsNoteClear(SampleProgress.midWorld, top = 697f)

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun `on a small phone 1 vs 1 keeps its size and corner, and the next level opens above it`() {
        vsNoteClear(canvasProgress, top = 465f)
        capture("map_small_vs_note")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun `on a small phone a new player's first level opens above 1 vs 1`() = vsNoteClear(Progress.NONE, top = 465f)

    /**
     * The note is about 160 x 80 dp, 12 dp from the right edge and 24 dp from the bottom, turned -2°
     * (its corner rises about 3 dp), with its top near [top]; the next level, its rings included
     * (about 34 dp round its middle), opens above it.
     */
    private fun vsNoteClear(progress: Progress, top: Float) {
        show(progress)
        val screen = compose.onRoot().getBoundsInRoot()
        val note = compose.onNodeWithContentDescription(VS_NOTE).assertIsDisplayed().getBoundsInRoot()
        assertEquals("the note's top: $note", top, note.top.value, 4f)
        assertEquals("12 dp from the right edge: $note", (screen.right - 12.dp).value, note.right.value, 4f)
        assertEquals("24 dp from the bottom: $note", (screen.bottom - 24.dp).value, note.bottom.value, 4f)
        assertEquals("about 160 dp wide: $note", 160f, (note.right - note.left).value, 16f)
        val next = compose.onNode(hasContentDescription(", next", substring = true)).assertIsDisplayed().getBoundsInRoot()
        val rings = (next.top + next.bottom) / 2 + 34.dp
        assertTrue("the next level ($next, rings to $rings) above the note ($note)", rings < note.top)
    }

    @Test
    fun `an open or passed level opens its card, a locked one does not`() {
        show(SampleProgress.midWorld)

        compose.onNodeWithContentDescription("Level 2-10, next").performClick()
        compose.onNodeWithContentDescription("Level 2-9", substring = true).performClick()
        compose.onNodeWithContentDescription("Level 2-11, locked").performClick()

        assertEquals(listOf("2-10", "2-9"), opened.map { it.code })
        compose.onNodeWithContentDescription("World 2, level 11, locked. Pass level 2-10 to open it.").assertIsDisplayed()
    }

    @Test
    fun `all 75 levels are on one path that scrolls, and only the visible ones are drawn`() {
        show(SampleProgress.everything)
        assertEquals(75, Campaign.levels.size)

        // With nothing left to play, the map opens at the end of the path, above the last boss.
        compose.onNodeWithText("More worlds are coming.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Level 4-20, Kraken, 3 stars").assertIsDisplayed()
        val drawn = compose.onAllNodes(hasContentDescription("Level ", substring = true)).fetchSemanticsNodes().size
        assertTrue("$drawn levels drawn at once", drawn in 1..12)

        for (code in listOf("1-1", "3-1", "4-19")) {
            compose.onNodeWithTag(MAP_PATH_TAG).performScrollToNode(hasContentDescription("Level $code,", substring = true))
            compose.onNodeWithContentDescription("Level $code,", substring = true).assertIsDisplayed()
        }
    }
}
