package dots.campaign

import dots.engine.Booster
import dots.engine.Notation
import dots.engine.Player
import dots.engine.Pos
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LevelFormatTest {

    private val sample = """
        world: 2
        level: 7
        name: Long Night
        computer: normal
        dots: 12
        mission: win
        solutions: few
        boosters: none
        rule: none
        stars: none
        holes: none
        note: none
        map:
        .....
        .R...
        ..RB.
        ..B..
        .....
    """.trimIndent() + "\n"

    @Test
    fun `every level file is written back exactly as it is`() {
        val files = File("src/main/resources/${Campaign.FOLDER}").listFiles()!!.sorted()

        assertTrue(files.isNotEmpty())
        for (file in files) {
            val text = file.readText()
            assertEquals(text, LevelFormat.write(LevelFormat.parse(text, file.name)), file.name)
        }
    }

    @Test
    fun `every field is read back as it was written`() {
        val level = Level(
            world = 3,
            number = 12,
            name = "The Fortress: part 2",
            strength = Strength.EXPERT,
            dotsPerPlayer = 30,
            map = LevelMap(listOf("-.....-", ".R.#...", "..RB+..", "...B...", "-.....-")),
            mission = Mission.Capture(dots = 5, moves = 8),
            boosters = mapOf(Booster.WALL to 2, Booster.HINT to 1, Booster.BOMB to 3, Booster.DOUBLE_DOT to 1),
            rule = SpecialRule.DoubleMove(every = 5),
            stars = Stars(StarMeasure.MOVES, two = 3, three = 6),
            solutions = Solutions.OPEN,
            holes = Holes.OPEN,
            note = "A fortress in the fog: the player must find the gap.",
        )
        val text = LevelFormat.write(level)

        assertEquals(level, LevelFormat.parse(text))
        assertTrue("boosters: wall 2, hint 1, bomb 3, double-dot 1\n" in text, text)
        assertTrue("holes: open\nnote: A fortress in the fog: the player must find the gap.\nmap:\n-.....-\n.R.#...\n" in text, text)
    }

    @Test
    fun `every mission is read back as it was written`() {
        val base = LevelFormat.parse(sample)
        val missions = listOf(
            Mission.Win,
            Mission.WinBy(3),
            Mission.WinWithFewerDots(1),
            Mission.WinWithFewerDots(8),
            Mission.Capture(dots = 1, moves = 1),
            Mission.Capture(dots = 4, moves = 9),
            Mission.Survive(1),
            Mission.Survive(6),
            Mission.Rescue(Pos(2, 2)),
            Mission.Target(Pos(3, 2)),
        )
        for (mission in missions) {
            val level = base.copy(mission = mission)
            val text = LevelFormat.write(level)
            assertEquals(level, LevelFormat.parse(text), mission.text)
            assertEquals(text, LevelFormat.write(LevelFormat.parse(text)), mission.text)
        }
        assertEquals("rescue c3", Mission.Rescue(Pos(2, 2)).text)
        assertEquals("capture 1 in 1 move", Mission.Capture(1, 1).text)
        assertEquals("win with 1 dot", Mission.WinWithFewerDots(1).text)
    }

    @Test
    fun `blank lines, extra spaces and Windows line ends are accepted`() {
        val loose = "\r\n" + sample.replace("\n", "\r\n").replace("dots: 12", "dots:    12  ").replace("map:", "\r\nmap:") + "\r\n\r\n"

        assertEquals(LevelFormat.parse(sample), LevelFormat.parse(loose))
    }

    @Test
    fun `fields can come in any order before the map`() {
        val lines = sample.lines()
        val shuffled = (lines.take(12).reversed() + lines.drop(12)).joinToString("\n")

        assertEquals(LevelFormat.parse(sample), LevelFormat.parse(shuffled))
    }

    @Test
    fun `a bad file names the line and the problem`() {
        val cases = listOf(
            Triple("computer: normal", "computer: medium", "line 4: unknown computer strength 'medium' (beginner, easy, steady, normal, hard, expert)"),
            Triple("dots: 12", "dots: twelve", "line 5: 'twelve' is not a whole number"),
            Triple("dots: 12", "dots: 0", "line 5: 0 is not between 1 and 9999"),
            Triple("level: 7", "level: 100", "line 2: 100 is not between 1 and 99"),
            Triple("name: Long Night", "name:", "line 3: the name is empty"),
            Triple("mission: win", "mission: win big", "line 6: unknown mission 'win big'"),
            Triple("mission: win", "mission: rescue d3", "line 6: d3 must hold a human dot ('R' or 'P' on the map)"),
            Triple("mission: win", "mission: target z9", "line 6: z9 must hold a computer dot ('B' or 'Q' on the map)"),
            Triple("mission: win", "mission: target 9", "line 6: '9' is not a point like e5"),
            Triple("mission: win", "mission: win with fewer dots", "line 6: 'fewer' is not a whole number"),
            Triple(
                "mission: win", "mission: win with 12 dots",
                "line 6: the mission 'win with 12 dots' must give the player fewer dots than the computer's 12",
            ),
            Triple(
                "mission: win", "mission: capture 1 in 13 moves",
                "line 6: the mission 'capture 1 in 13 moves' has more moves than the 12 dots the player may place",
            ),
            Triple(
                "mission: win", "mission: survive 13 moves",
                "line 6: the mission 'survive 13 moves' has more moves than the 12 dots the computer may place",
            ),
            Triple(
                "mission: win", "mission: capture 15 in 12 moves",
                "line 6: the mission 'capture 15 in 12 moves' is already decided before the first move",
            ),
            Triple("solutions: few", "solutions: many", "line 7: unknown solutions 'many' (few, open)"),
            Triple("boosters: none", "boosters: wall 2, shield 1", "line 8: unknown booster 'shield' (wall, hint, bomb, double-dot, undo)"),
            Triple("boosters: none", "boosters: wall", "line 8: write each booster as a name and a count, like 'wall 2', not 'wall'"),
            Triple("boosters: none", "boosters: hint 1, hint 2", "line 8: 'hint' appears twice"),
            Triple("rule: none", "rule: double move every 1 turns", "line 9: 1 is not between 2 and 999"),
            Triple("rule: none", "rule: fog", "line 9: unknown special rule 'fog'"),
            Triple("stars: none", "stars: margin 6 3", "line 10: the three-star score (3) must be higher than the two-star score (6)"),
            Triple("stars: none", "stars: 3 6", "line 10: stars are 'none', or what they count and the scores for two and for three stars"),
            Triple("stars: none", "stars: luck 3 6", "line 10: unknown star count 'luck' (margin, moves, saved, boosters)"),
            Triple("stars: none", "stars: margin 0 3", "line 10: 0 is not between 1 and 9999"),
            Triple("stars: none", "stars: margin 1 3", "line 10: every pass of 'win' already has a margin of 1"),
            Triple("stars: none", "stars: moves 2 4", "line 10: stars for 'moves' fit only capture, rescue and target"),
            Triple("stars: none", "stars: saved 1 3", "line 10: the map has 2 of the player's dots, fewer than the 3"),
            Triple("note: none", "note:", "line 12: the note is empty; write 'none' for a level without one"),
            Triple("rule: none", "rules: none", "line 9: unknown field 'rules'"),
            Triple("rule: none", "rule none", "line 9: expected 'field: value' or 'map:', found 'rule none'"),
            Triple("stars: none", "stars: none\ndots: 3", "line 11: 'dots' appears twice (first on line 5)"),
            Triple("holes: none", "holes: some", "line 11: unknown holes 'some' (none, border, open)"),
            Triple("holes: none", "holes: border", "line 11: the map has no holes, so 'holes' must be 'none'"),
            Triple(".....\n.R...", "-....\n.R...", "line 11: the map has holes: say whether their edge counts as border ('holes: border') or not ('holes: open')"),
            Triple(".R...\n", ".R..\n", "line 15: this row has 4 points, the first row has 5"),
            Triple("..B..\n", "..B.X\n", "line 17: unknown map symbol 'X' in column 5"),
            Triple("..B..\n.....\n", "..B..\n.....\nstars: margin 3 6\n", "line 19: fields must come before 'map:'"),
            Triple("map:\n", "map: .....\n", "line 13: the map's rows start on the line after 'map:'"),
            Triple("..RB.\n..B..\n.....\n", "", "line 13: the board is 5x2; boards are 3 to 99 points in each direction"),
            Triple("..RB.\n..B..\n.....\n", "..RB.\n.RBR.\n..R..\n", "line 13: The starting position already encloses an enemy dot"),
            Triple("dots: 12\n", "", "level: missing 'dots:'"),
        )
        for ((find, replace, expected) in cases) {
            val text = sample.replaceFirst(find, replace)
            assertTrue(text != sample, "test case does not change the sample: $find")
            val error = assertFailsWith<LevelFormatException>(expected) { LevelFormat.parse(text, "bad.level") }
            val message = error.message!!
            assertTrue(message.startsWith("bad.level") && expected.removePrefix("level") in message, "expected '$expected', got '$message'")
        }
    }

    @Test
    fun `a file without a map says so`() {
        val error = assertFailsWith<LevelFormatException> { LevelFormat.parse(sample.substringBefore("map:"), "1-01.level") }

        assertEquals("1-01.level: missing 'map:' and the board's rows", error.message)
        assertNull(error.line)
    }

    @Test
    fun `a level's holes, blocked and bonus points are on the board of its game`() {
        val text = sample.replace(".....\n.R...\n..RB.", "-...#\n.R...\n..RB+").replace("holes: none", "holes: open")
        val level = LevelFormat.parse(text)
        val game = level.newGame()

        assertEquals(Holes.OPEN, level.holes)
        assertTrue(game.isHole(0, 0) && game.isDead(0, 0) && !game.holesAreBorder)
        assertTrue(game.isBlocked(4, 0) && game.isDead(4, 0))
        assertTrue(game.isBonus(4, 2) && !game.isDead(4, 2) && game.isLegal(4, 2))
        assertEquals("-...#\n.R...\n..RB+\n..B..\n.....", game.toAscii())
        assertTrue(LevelFormat.parse(text.replace("holes: open", "holes: border")).newGame().holesAreBorder)
    }

    @Test
    fun `a map can start a dot of either side on a bonus point`() {
        val text = sample.replace(".....\n.R...\n..RB.", "..+..\n.P...\n..RQ.")
        val level = LevelFormat.parse(text)
        val game = level.newGame()

        assertEquals(Player.RED, game.ownerAt(Pos(1, 1)))
        assertEquals(Player.BLUE, game.ownerAt(Pos(3, 2)))
        assertTrue(listOf(Pos(2, 0), Pos(1, 1), Pos(3, 2)).all { game.isBonus(it) })
        assertEquals(listOf(Pos(2, 0), Pos(1, 1), Pos(3, 2)), level.map.bonusPoints())
        assertEquals(listOf(Pos(1, 1), Pos(2, 2)), level.map.dots(Player.RED))
        assertEquals(listOf(Pos(3, 2), Pos(2, 3)), level.map.dots(Player.BLUE))
        assertEquals(0, level.headStart)
        assertEquals("..+..\n.P...\n..RQ.\n..B..\n.....", game.toAscii())
        assertEquals(text, LevelFormat.write(level))
        assertEquals(Notation.parse("b2"), LevelFormat.parse(text.replace("mission: win", "mission: rescue b2")).mission.let { (it as Mission.Rescue).dot })
        assertEquals(Notation.parse("d3"), LevelFormat.parse(text.replace("mission: win", "mission: target d3")).mission.let { (it as Mission.Target).dot })
    }

    @Test
    fun `the head start counts the computer's extra dots on the map`() {
        assertEquals(0, LevelFormat.parse(sample).headStart)
        assertEquals(2, LevelFormat.parse(sample.replace(".....\n.R...", "B....\n.R..B")).headStart)
    }
}
