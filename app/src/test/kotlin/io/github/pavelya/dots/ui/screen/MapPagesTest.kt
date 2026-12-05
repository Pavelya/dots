package io.github.pavelya.dots.ui.screen

import androidx.compose.ui.unit.dp
import dots.campaign.Campaign
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.motion.DoodleMove
import io.github.pavelya.dots.ui.motion.DoodleMove.BOB
import io.github.pavelya.dots.ui.motion.DoodleMove.DRIFT
import io.github.pavelya.dots.ui.motion.DoodleMove.FLAP
import io.github.pavelya.dots.ui.motion.DoodleMove.GLIDE
import io.github.pavelya.dots.ui.motion.DoodleMove.HOP
import io.github.pavelya.dots.ui.motion.DoodleMove.PRESS
import io.github.pavelya.dots.ui.motion.DoodleMove.SWAY
import io.github.pavelya.dots.ui.motion.DoodleMove.SWAY_FAR
import io.github.pavelya.dots.ui.motion.DoodleMove.TIP
import io.github.pavelya.dots.ui.motion.DoodleMove.TWINKLE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The map pages' doodles stay where MapScreen can draw them whole, and every picture on them names
 * the move docs/design/motion.md gives it ("A map that comes alive", the doodles' table).
 */
class MapPagesTest {
    private val worlds = Campaign.levels.map { it.world }.distinct()

    /** Each picture's file name, from its resource id. */
    private val names: Map<Int, String> = R.drawable::class.java.fields.associate { it.getInt(null) to it.name }

    /**
     * Each map picture, by its file name, with its move and the words the table's "Pictures" column
     * uses for it. A new kind of picture comes here, and into the table, with its move
     * (illustrations.md, "Making the pictures", step 4).
     */
    private val table: Map<String, Pair<DoodleMove, String>> = mapOf(
        "map_world_1_nature_pines" to (SWAY to "pines"),
        "map_world_1_nature_tree" to (SWAY to "round tree"),
        "map_world_1_nature_grass_short" to (SWAY_FAR to "grass tufts"),
        "map_world_1_nature_grass_tall" to (SWAY_FAR to "grass tufts"),
        "map_world_1_nature_grass_small" to (SWAY_FAR to "grass tufts"),
        "map_world_1_nature_pond" to (BOB to "pond"),
        "map_world_1_nature_cloud" to (DRIFT to "cloud"),
        "map_world_1_nature_hill" to (PRESS to "hill"),
        "map_world_1_nature_mountains" to (PRESS to "mountains"),
        "map_world_1_nature_rock" to (PRESS to "rock"),
        "map_world_1_nature_fence" to (PRESS to "fence"),
        "map_world_1_places_cottage" to (PRESS to "cottage"),
        "map_world_1_places_flag" to (PRESS to "each world's start picture"),
        "map_world_2_nature_wheelbarrow" to (TIP to "wheelbarrow"),
        "map_world_2_nature_hedge" to (PRESS to "hedge"),
        "map_world_2_nature_daisies" to (SWAY_FAR to "daisies"),
        "map_world_2_nature_fence" to (PRESS to "picket fence"),
        "map_world_2_nature_seeds" to (SWAY to "seed rows"),
        "map_world_2_nature_watering_can" to (TIP to "watering can"),
        "map_world_2_nature_tulips" to (SWAY to "tulips"),
        "map_world_2_nature_butterfly" to (FLAP to "butterfly"),
        "map_world_2_nature_sunflowers" to (SWAY to "sunflowers"),
        "map_world_2_places_gate" to (PRESS to "each world's start picture"),
        "map_world_3_nature_crater" to (PRESS to "crater"),
        "map_world_3_nature_hills" to (PRESS to "hills"),
        "map_world_3_nature_twinkle" to (TWINKLE to "twinkles"),
        "map_world_3_nature_twinkle_small" to (TWINKLE to "twinkles"),
        "map_world_3_nature_twinkles" to (TWINKLE to "twinkles"),
        "map_world_3_nature_full_moon" to (PRESS to "full moon"),
        "map_world_3_nature_lake" to (BOB to "lake"),
        "map_world_3_nature_planet" to (DRIFT to "planet"),
        "map_world_3_nature_telescope" to (TIP to "telescope"),
        "map_world_3_nature_comet" to (DRIFT to "comet"),
        "map_world_3_nature_stars" to (TWINKLE to "stars"),
        "map_world_3_nature_crescent" to (TWINKLE to "crescent moon"),
        "map_world_3_places_tent" to (PRESS to "each world's start picture"),
        "map_world_4_nature_fish" to (HOP to "fish"),
        "map_world_4_nature_waves" to (BOB to "waves"),
        "map_world_4_nature_wave" to (BOB to "single wave"),
        "map_world_4_nature_wave_row" to (BOB to "row of waves"),
        "map_world_4_nature_shell" to (PRESS to "shell"),
        "map_world_4_nature_pearl" to (TWINKLE to "pearl"),
        "map_world_4_nature_rocks" to (PRESS to "rocks"),
        "map_world_4_nature_boat" to (BOB to "boat"),
        "map_world_4_nature_gull" to (GLIDE to "gull"),
        "map_world_4_nature_island" to (BOB to "island"),
        "map_world_4_places_pier" to (PRESS to "each world's start picture"),
    )

    /** A row of motion.md's doodles table: what the move does, its length, its pivot and its pictures. */
    private class Row(val does: String, val length: Float, val pivot: String, val pictures: List<String>)

    private val rows: Map<String, Row> = run {
        val lines = File("../docs/design/motion.md").readLines()
        val head = lines.indexOfFirst { it.startsWith("| Move | What it does | Length | Pivot |") }
        assertTrue("motion.md has the doodles' move table", head >= 0)
        lines.drop(head + 2).takeWhile { it.startsWith("|") }.associate { line ->
            val cells = line.trim('|').split("|").map { it.trim() }
            val pictures = cells[5].split(", ").map { it.removePrefix("and ").substringBefore(". ").trim() }
            cells[0] to Row(cells[1], cells[2].removeSuffix(" ms").toFloat(), cells[3], pictures)
        }
    }

    /** Every picture on the map that moves: each world's start and doodles. */
    private fun moving(): List<Pair<String, Picture>> = worlds.flatMap { world ->
        val page = MapPages.of(world) ?: return@flatMap emptyList()
        (listOf(page.start) + page.doodles.map { it.picture }).map { "World $world: ${names[it.light]}" to it }
    }

    @Test
    fun `every map picture of every world names its move, so a new world cannot ship still doodles`() {
        val still = moving().filter { (_, picture) -> picture.move == null }.map { it.first }.distinct()
        assertTrue("These map pictures have no move (motion.md, the doodles' table): $still", still.isEmpty())
    }

    @Test
    fun `each map picture has the move motion's table gives it`() {
        for ((where, picture) in moving()) {
            val name = names[picture.light]
            val (move, words) = table[name] ?: error("$where is not in this test's table, nor perhaps in motion.md's")
            assertEquals("$where's move", move, picture.move)
            assertEquals("$where's dark version", "${name}_dark", names[picture.dark])
            val row = rows[move.name.substringBefore('_').lowercase().replaceFirstChar { it.uppercase() }]
            assertNotNull("motion.md has no row for $move", row)
            assertTrue("motion.md's ${move.name} row does not list \"$words\" ($where)", words in row!!.pictures)
            if (move == SWAY_FAR) assertTrue("motion.md's Sway row does not say $words swing further", words in row.does)
        }
    }

    @Test
    fun `each move's length and pivot are motion's table's`() {
        for (move in DoodleMove.entries) {
            val row = rows.getValue(move.name.substringBefore('_').lowercase().replaceFirstChar { it.uppercase() })
            assertEquals("$move's length", row.length, move.length)
            when (row.pivot) {
                "its foot" -> assertTrue("$move turns round its foot", move.foot)
                "its middle" -> assertTrue("$move turns round its middle", !move.foot)
                else -> assertEquals("$move neither turns nor squashes", "–", row.pivot)
            }
        }
        assertEquals("the table has a row for each move", DoodleMove.entries.map { it.name.substringBefore('_') }.toSet().size, rows.size)
    }

    @Test
    fun `the places on the path are stops or buttons, so they have no move of their own`() {
        for (world in worlds) {
            val page = MapPages.of(world) ?: continue
            assertNull(page.boss.move)
            assertNull(page.bossBeaten.move)
        }
        assertNull(MapPages.CHEST.move)
        assertNull(MapPages.CHEST_OPEN.move)
    }

    @Test
    fun `every world has its map page`() {
        for (world in worlds) assertNotNull("World $world has no map page", MapPages.of(world))
    }

    @Test
    fun `every doodle hangs from inside the row of a level of its world, or of its start`() {
        for (world in worlds) {
            val page = MapPages.of(world) ?: continue
            val levels = Campaign.levels.filter { it.world == world }
            for (doodle in page.doodles) {
                val height = when {
                    doodle.level == 0 -> START_HEIGHT
                    else -> {
                        val level = levels.firstOrNull { it.number == doodle.level }
                        assertNotNull("World $world has no level ${doodle.level}", level)
                        if (level!!.rule != null) BOSS_HEIGHT else STOP_HEIGHT
                    }
                }
                assertTrue("$doodle: its top is outside its row", doodle.top >= 0.dp && doodle.top < height)
            }
        }
    }

    @Test
    fun `every doodle stays between the margin and the right edge, from 320 to 412 dp wide`() {
        for (world in worlds) {
            val page = MapPages.of(world) ?: continue
            for (doodle in page.doodles) {
                for (width in listOf(320f, 360f, 412f)) {
                    val left = width * doodle.x - doodle.width.value / 2
                    val right = width * doodle.x + doodle.width.value / 2
                    assertTrue("$doodle at $width dp: crosses the margin", left >= 58f)
                    assertTrue("$doodle at $width dp: off the right edge", right <= width - 4f)
                }
            }
        }
    }
}
