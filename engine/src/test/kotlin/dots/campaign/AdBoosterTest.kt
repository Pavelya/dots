package dots.campaign

import dots.ai.SearchAi
import dots.engine.Action
import dots.engine.Booster
import dots.engine.Game
import dots.engine.GameState
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The booster a rewarded ad gives for one retry of a level (decision 0030). */
class AdBoosterTest {

    private fun actions(text: String) = text.split(' ').map(Action::parse)

    @Test
    fun `the offer goes through the kinds a level allows in its file's order, never undo`() {
        val level = Campaign.level(4, 6) // wall 1, hint 1, bomb 1, double-dot 1, undo 1
        assertEquals(listOf(Booster.WALL, Booster.HINT, Booster.BOMB, Booster.DOUBLE_DOT), level.adBoosters)
        assertEquals(
            listOf(Booster.WALL, Booster.HINT, Booster.BOMB, Booster.DOUBLE_DOT, Booster.WALL, Booster.HINT),
            (1..6).map(level::adBooster),
        )
        val bombFirst = level.copy(boosters = linkedMapOf(Booster.UNDO to 1, Booster.BOMB to 1, Booster.WALL to 1))
        assertEquals(listOf(Booster.WALL, Booster.BOMB, Booster.WALL), (1..3).map(bombFirst::adBooster), "a level file's order, as LevelFormat writes it")
        assertEquals(bombFirst.adBoosters, LevelFormat.parse(LevelFormat.write(bombFirst)).adBoosters)
        assertEquals(listOf(Booster.HINT, Booster.DOUBLE_DOT, Booster.HINT), (1..3).map(Campaign.level(4, 8)::adBooster), "hint 1, double-dot 1, undo 1")
    }

    @Test
    fun `a level that allows two kinds or more offers a different kind on the next failure`() {
        val levels = Campaign.levels.filter { it.adBoosters.size >= 2 }
        assertTrue(levels.size >= 20, "only ${levels.size} levels allow two kinds or more")
        for (level in levels) {
            for (failed in 1..12) {
                val offered = level.adBooster(failed)
                val next = level.adBooster(failed + 1)
                assertTrue(offered != null && next != null && offered != next, "${level.code} offers ${offered?.text} then ${next?.text}")
            }
            assertEquals(level.adBoosters.toSet(), (1..level.adBoosters.size).map(level::adBooster).toSet(), "${level.code} offers every kind in turn")
        }
    }

    @Test
    fun `every offered kind is one the level allows`() {
        for (level in Campaign.levels) {
            for (failed in 1..12) {
                val offered = level.adBooster(failed) ?: continue
                assertTrue(offered != Booster.UNDO && offered in level.boosters, "${level.code} offers ${offered.text}")
                LevelRecord(level, emptyList(), ad = offered) // a record accepts it
            }
        }
    }

    @Test
    fun `a level that allows only wall offers wall every time`() {
        val wallOnly = Campaign.levels.filter { it.boosters.keys == setOf(Booster.WALL, Booster.UNDO) }
        assertEquals(Campaign.levels.filter { it.world == 2 }, wallOnly.filter { it.world == 2 }, "all of World 2 allows only wall")
        for (level in wallOnly) {
            for (failed in 1..12) assertEquals(Booster.WALL, level.adBooster(failed), "${level.code}, failure $failed")
        }
    }

    @Test
    fun `an undo-only level, and World 1, offer none`() {
        val undoOnly = Campaign.levels.filter { it.boosters.keys == setOf(Booster.UNDO) }
        assertTrue(Campaign.levels.filter { it.world == 1 }.all { it in undoOnly }, "World 1 allows only undo")
        for (level in undoOnly + Campaign.level(1, 1).copy(boosters = emptyMap())) {
            assertEquals(emptyList(), level.adBoosters, level.code)
            for (failed in 1..12) assertNull(level.adBooster(failed), "${level.code}, failure $failed")
        }
    }

    @Test
    fun `the ad's booster is one more of its kind, for this game only`() {
        val level = Campaign.level(2, 1)
        val record = LevelRecord(level, emptyList(), ad = Booster.WALL)
        val start = record.start()

        assertEquals(3, start.boostersLeft(level.human, Booster.WALL))
        assertEquals(1, start.boostersLeft(level.human, Booster.UNDO))
        assertEquals(2, level.newGame().boostersLeft(level.human, Booster.WALL), "the next game has the level's own")
        assertFailsWith<IllegalArgumentException>("never undo") { LevelRecord(level, emptyList(), ad = Booster.UNDO) }
        assertFailsWith<IllegalArgumentException>("a kind the level allows") { LevelRecord(level, emptyList(), ad = Booster.BOMB) }
    }

    @Test
    fun `the ad's booster does not join the player's own`() {
        val level = Campaign.level(2, 1)
        val adOnly = LevelRecord(level, actions("wall:d5 d6 a7 wall:g1 a1"), ad = Booster.WALL)
        assertEquals(emptyMap(), adOnly.ownedUsed(adOnly.replay()), "nothing to take from the player's own")

        // The player's own are used first, then the ad's and the level's: two walls use one of theirs.
        val both = LevelRecord(level, actions("wall:d5 d6 a7 wall:g1 a1"), owned = mapOf(Booster.WALL to 1), ad = Booster.WALL)
        assertEquals(4, both.start().boostersLeft(level.human, Booster.WALL))
        assertEquals(mapOf(Booster.WALL to 1), both.ownedUsed(both.replay()))
    }

    @Test
    fun `a survive level played with the ad's booster earns no more stars than with a level booster used`() {
        val level = Campaign.level(2, 1) // survive 2 moves; wall 2, undo 1; stars for 2 and 3 boosters unused
        assertTrue(level.mission is Mission.Survive && level.stars?.measure == StarMeasure.BOOSTERS)
        val plays = mapOf(
            // Fills the gap below d4 with a dot: no booster used.
            "no wall" to "d5 a7 a1 g7",
            // Walls the gap: one wall used.
            "one wall" to "wall:d5 d6 a7 a1 g7",
            // Walls the gap, then walls another point: two walls used, with an ad as many as the level has.
            "two walls" to "wall:d5 d6 a7 wall:g1 a1 g7",
        )
        val expected = mapOf("no wall" to 3, "one wall" to 2, "two walls" to 1)
        for ((name, play) in plays) {
            val without = LevelRecord(level, actions(play))
            val with = LevelRecord(level, actions(play), ad = Booster.WALL)
            val end = without.replay()
            assertEquals(end.toAscii(), with.replay().toAscii(), name)
            assertTrue(level.isOver(end) && level.isPassed(end), "$name passes:\n${end.toAscii()}")

            assertEquals(expected.getValue(name), without.result(end).stars, name)
            assertEquals(without.result(end), with.result(with.replay()), "$name: the ad adds no star")
        }
        // Counted as a gift, the ad's wall would have left one of the level's walls, for 2 stars.
        val twoWalls = LevelRecord(level, actions(plays.getValue("two walls")), ad = Booster.WALL)
        assertEquals(2, level.result(twoWalls.replay()).stars)
    }

    @Test
    fun `using the ad's booster beyond the level's own costs a booster of another kind`() {
        val level = Campaign.level(2, 4).copy(stars = Stars(StarMeasure.BOOSTERS, two = 1, three = 2)) // wall 1, undo 1
        val record = LevelRecord(level, emptyList(), ad = Booster.WALL)
        var state = record.start()
        assertEquals(2, level.starScore(state, Booster.WALL), "the ad's wall unused earns nothing")
        assertEquals(2, level.starScore(level.newGame()))
        state = state.apply(Action.Wall(state.legalMoves().first())).state
        assertEquals(1, level.starScore(state, Booster.WALL))
        state = state.apply(Action.Place(state.legalMoves().first())).state
        state = state.apply(Action.Place(state.legalMoves().first())).state
        state = state.apply(Action.Wall(state.legalMoves().first())).state
        assertEquals(0, state.boostersLeft(level.human, Booster.WALL))
        assertEquals(0, level.starScore(state, Booster.WALL), "two walls cost both of the level's boosters")
    }

    @Test
    fun `games without the ad's booster earn the same stars with it`() {
        val random = Random(28)
        val levels = Campaign.levels.filter { it.adBoosters.isNotEmpty() }
        for (measure in StarMeasure.entries - StarMeasure.SAVED) {
            assertTrue(levels.count { it.stars?.measure == measure } >= 5, "only a few ${measure.text} levels")
        }
        var boosted = 0
        for (level in levels) {
            repeat(3) { i ->
                val without = LevelRecord(level, play(level, SearchAi(level.ai, Random(i)), random))
                val with = LevelRecord(level, without.actions, ad = level.adBooster(i + 1))
                assertEquals(without.result(without.replay()), with.result(with.replay()), "${level.code}: ${without.toText()}")
                if (without.actions.any { it is Action.UseBooster && it !is Action.Undo }) boosted++
            }
        }
        assertTrue(boosted >= 10, "only $boosted games used a booster")
    }

    @Test
    fun `a record with the ad's booster round-trips and replays`() {
        val level = Campaign.level(2, 1)
        val record = LevelRecord(level, actions("wall:d5 d6 a7 wall:g1 a1 g7"), gift = mapOf(Booster.HINT to 1), owned = mapOf(Booster.WALL to 1), ad = Booster.WALL)
        val text = record.toText()

        assertEquals("level/2 2-1 +hint *wall !wall | wall:d5 d6 a7 wall:g1 a1 g7", text)
        val read = LevelRecord.parse(text)
        assertEquals(record, read)
        assertEquals(Booster.WALL, read.ad)
        assertEquals(record.replay().toAscii(), read.replay().toAscii())
        assertEquals(record.replay().toAscii(), Game.from(read).state.toAscii())
        assertEquals(record, Game.from(read).record)
        assertNull(LevelRecord.parse("level/2 2-1 *wall | d5").ad, "a record without the word has no ad")
        assertFailsWith<IllegalArgumentException>("one ad, one booster") { LevelRecord.parse("level/2 2-1 !wall !wall |") }
        assertFailsWith<IllegalArgumentException> { LevelRecord.parse("level/2 2-1 !undo |") }
        assertFailsWith<IllegalArgumentException> { LevelRecord.parse("level/2 2-1 !bomb |") }
        assertFailsWith<IllegalArgumentException> { LevelRecord.parse("level/2 2-1 !boom |") }
    }

    @Test
    fun `a record with each offered kind round-trips and replays`() {
        val level = Campaign.level(4, 6) // every kind
        val random = Random(45)
        for (failed in 1..level.adBoosters.size) {
            val ad = level.adBooster(failed)!!
            val record = LevelRecord(level, play(level, SearchAi(level.ai, Random(failed)), random, ad), ad = ad)
            val end = record.replay()
            assertEquals(0, end.boostersLeft(level.human, ad), "${ad.text}: the level's own and the ad's used")
            val read = LevelRecord.parse(record.toText())
            assertEquals(record, read, record.toText())
            assertEquals(ad, read.ad)
            assertEquals(end.toAscii(), read.replay().toAscii(), ad.text)
            assertEquals(record.result(end), read.result(read.replay()), ad.text)
        }
    }

    /** Red's d3 encloses both blue dots, c3 and e3, at once. Six red dots, none in danger. */
    private val twoAtOnce = LevelMap(
        listOf(
            ".......",
            "..R.R..",
            ".RB.BR.",
            "..R.R..",
            ".......",
        ),
    )

    /** A test level on [twoAtOnce] allowing one wall and one undo, so the ad offers a wall. */
    private fun level(mission: Mission, dots: Int, stars: Stars) =
        Level(1, 1, "Test", Strength.EASY, dots, twoAtOnce, mission, mapOf(Booster.WALL to 1, Booster.UNDO to 1), stars = stars)

    @Test
    fun `a game that used the ad's booster earns 1 star on margin, moves and saved levels`() {
        // Each game walls a corner on two turns, so the second wall is the ad's, then captures both blue dots with d3.
        val cases = listOf(
            // Win with 2 dots each: 2-0, a margin of 2.
            Triple(level(Mission.Win, dots = 2, Stars(StarMeasure.MARGIN, two = 2, three = 3)), "wall:g1 b1 a1 wall:a5 d3 g5", 2),
            // Capture 2 in 4 moves with 2 dots placed: 2 moves to spare.
            Triple(level(Mission.Capture(dots = 2, moves = 4), dots = 4, Stars(StarMeasure.MOVES, two = 2, three = 3)), "wall:g1 b1 a1 wall:a5 d3", 2),
            // Capture 2 in 4 moves with none of red's 6 dots lost.
            Triple(level(Mission.Capture(dots = 2, moves = 4), dots = 4, Stars(StarMeasure.SAVED, two = 5, three = 6)), "wall:g1 b1 a1 wall:a5 d3", 3),
        )
        for ((level, play, usual) in cases) {
            val name = level.stars!!.measure.text
            assertEquals(Booster.WALL, level.adBooster(1), name)
            val record = LevelRecord(level, actions(play), ad = Booster.WALL)
            val end = record.replay()
            assertTrue(level.isOver(end) && level.isPassed(end), "$name passes:\n${end.toAscii()}")
            assertTrue(level.adBoosterUsed(end, record.ad), name)
            assertFailsWith<IllegalArgumentException>("$name: the second wall needs the ad's") { LevelRecord(level, record.actions).replay() }

            assertEquals(usual, level.result(end).stars, "$name: the same count without the ad")
            val result = record.result(end)
            assertTrue(result.isPassed, name)
            assertEquals(level.result(end).starScore, result.starScore, "$name: the count is the same")
            assertEquals(1, result.stars, "$name: the ad's booster earns a pass, no more")
        }
    }

    @Test
    fun `a game with the ad's booster unused, or used and undone, earns the usual stars`() {
        val level = level(Mission.Capture(dots = 2, moves = 4), dots = 4, Stars(StarMeasure.MOVES, two = 2, three = 3))
        val plays = mapOf(
            // Never uses a wall: 3 moves to spare.
            "no wall" to ("d3" to 3),
            // Uses the level's wall only: 2 moves to spare.
            "the level's wall" to ("wall:g1 b1 a1 d3" to 2),
            // Uses both walls, takes the second turn back and captures instead: the ad's wall is back.
            "undone" to ("wall:g1 b1 a1 wall:a5 f1 g5 undo d3" to 2),
        )
        for ((name, pair) in plays) {
            val (play, usual) = pair
            val record = LevelRecord(level, actions(play), ad = Booster.WALL)
            val end = record.replay()
            assertTrue(level.isOver(end) && level.isPassed(end), "$name passes:\n${end.toAscii()}")
            assertTrue(end.boostersLeft(level.human, Booster.WALL) >= 1, "$name: a wall left")
            assertFalse(level.adBoosterUsed(end, record.ad), name)
            assertEquals(usual, record.result(end).stars, name)
            assertEquals(level.result(end), record.result(end), "$name: the same as without the ad")
        }
    }

    @Test
    fun `a boosters level keeps counting the ad's booster as one of its own`() {
        val level = Level(
            1, 1, "Test", Strength.EASY, 2, twoAtOnce, Mission.Win,
            mapOf(Booster.WALL to 1, Booster.HINT to 1, Booster.UNDO to 1), stars = Stars(StarMeasure.BOOSTERS, two = 1, three = 2),
        )
        val record = LevelRecord(level, actions("wall:g1 b1 a1 wall:a5 d3 g5"), ad = Booster.WALL)
        val end = record.replay()
        assertTrue(level.isPassed(end) && level.adBoosterUsed(end, record.ad))

        // The two walls cost the level's wall and one more: the hint and the undo left, less one.
        val result = record.result(end)
        assertEquals(1, result.starScore)
        assertEquals(2, result.stars, "G-28's count earns 2 stars, not the 1 of the other measures")
    }

    /**
     * The human plays at random and uses a booster now and then; the computer answers with [ai].
     * With [ad], the game has the ad's booster of that kind and uses that kind whenever it can.
     */
    private fun play(level: Level, ai: SearchAi, random: Random, ad: Booster? = null): List<Action> {
        val actions = ArrayList<Action>()
        var state = if (ad == null) level.newGame() else LevelRecord(level, emptyList(), ad = ad).start()
        while (!level.isOver(state)) {
            val action = if (state.toMove == level.human) {
                val booster = (if (ad != null) adKind(state, ad, random) else null)
                    ?: if (random.nextInt(3) == 0) randomBooster(state, random) else null
                val moves = state.legalMoves()
                booster ?: if (moves.isEmpty()) Action.Pass else Action.Place(moves.random(random))
            } else {
                ai.choose(state)
            }
            actions += action
            state = state.apply(action).state
        }
        return actions
    }

    private fun randomBooster(state: GameState, random: Random): Action.UseBooster? =
        boosterActions(state).filter { state.isLegal(it) }.randomOrNull(random)

    private fun adKind(state: GameState, ad: Booster, random: Random): Action.UseBooster? =
        boosterActions(state).filter { it.booster == ad && state.isLegal(it) }.randomOrNull(random)

    private fun boosterActions(state: GameState): List<Action.UseBooster> {
        val points = state.legalMoves()
        return buildList {
            addAll(points.map(Action::Wall))
            addAll(points.map(Action::Hint))
            addAll(points.map(Action::Bomb))
            add(Action.DoubleDot)
            add(Action.Undo)
        }
    }
}
