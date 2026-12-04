package dots.cli

import dots.campaign.Campaign
import dots.campaign.LevelRecord
import dots.engine.Action
import dots.engine.Booster
import dots.engine.Game
import dots.engine.GameSettings
import dots.engine.Player
import dots.log.GameLogEntry
import dots.log.Outcome
import java.io.File
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LogCheckTest {
    private fun logged(seed: Long): GameLogEntry {
        val random = Random(seed)
        val game = Game(GameSettings.POC.copy(seed = seed))
        while (!game.state.isOver) {
            val moves = game.state.legalMoves()
            game.apply(Action.Place(moves[random.nextInt(moves.size)]))
        }
        return GameLogEntry.start(game.record, "easy", threatHighlight = false, now = 0)
            .copy(outcome = Outcome.FINISHED, red = game.state.score(Player.RED), blue = game.state.score(Player.BLUE), record = game.record)
    }

    private fun logFile(vararg lines: String) =
        File.createTempFile("dots-log", ".txt").apply { deleteOnExit(); writeText(lines.joinToString("\n")) }

    @Test
    fun `a consistent log replays without problems`() {
        val file = logFile(*Array(5) { logged(it.toLong()).toJson() })
        assertEquals(0, LogCheck.run(listOf(file.path)))
    }

    @Test
    fun `a game whose logged result the replay does not give, and an unreadable line, are both counted`() {
        val wrong = logged(7).let { it.copy(red = it.red + 1) }
        val file = logFile(logged(1).toJson(), wrong.toJson(), "garbage")
        assertEquals(2, LogCheck.run(listOf(file.path)))
    }

    @Test
    fun `a level game that used all five boosters replays, Undo included`() {
        val level = Campaign.level(4, 6)
        assertEquals(Booster.entries.toSet(), level.boosters.keys)
        val game = Game(LevelRecord(level, emptyList()))
        fun first(points: (dots.engine.Pos) -> Action) =
            (0 until game.state.height).flatMap { y -> (0 until game.state.width).map { x -> points(dots.engine.Pos(x, y)) } }
                .first { game.state.isLegal(it) }
        fun place() = game.apply(Action.Place(game.state.legalMoves().first()))
        fun reply() = place().also { assertEquals(Player.RED, game.state.toMove) }

        place(); reply()
        game.apply(Action.Undo)
        game.apply(first { Action.Wall(it) }); place(); reply()
        game.apply(first { Action.Hint(it) }); place(); reply()
        game.apply(first { Action.Bomb(it) }); place(); reply()
        game.apply(Action.DoubleDot); place(); place(); reply()

        for (booster in Booster.entries) assertEquals(0, game.state.boostersLeft(Player.RED, booster))
        val entry = GameLogEntry.start(game.record, level.strength.text, threatHighlight = false, now = 0)
            .copy(red = game.state.score(Player.RED), blue = game.state.score(Player.BLUE), record = game.record)
        assertEquals(0, LogCheck.run(listOf(logFile(entry.toJson()).path)))
    }

    @Test
    fun `a boss game from before decision 0039 replays under the old rule, and is marked`() {
        // 1-15 played to its end under the old rule: the boss runs out after 15 turns, and the
        // player places their last 3 dots with no reply. Nothing is captured.
        val level = Campaign.level(1, 15)
        val game = Game(LevelRecord(level, emptyList(), extraSecondDot = false))
        while (!game.isOver) {
            val moves = game.state.legalMoves().filter { game.state.play(it).captures.isEmpty() }
            game.apply(Action.Place(if (game.state.toMove == level.human) moves.last() else moves.first()))
        }
        assertEquals(18, game.state.dotsPlaced(level.computer))
        val entry = GameLogEntry.start(game.record, level.strength.text, threatHighlight = false, now = 0)
            .copy(outcome = Outcome.FINISHED, red = game.state.score(Player.RED), blue = game.state.score(Player.BLUE), record = game.record)
        val text = entry.toJson()
        assertTrue(text.contains("\"record\":\"level/1 1-15 |"), text)

        val printed = java.io.ByteArrayOutputStream()
        val out = System.out
        System.setOut(java.io.PrintStream(printed))
        val problems = try {
            LogCheck.run(listOf(logFile(text).path))
        } finally {
            System.setOut(out)
        }
        assertEquals(0, problems, printed.toString())
        assertTrue(printed.toString().contains("level 1-15 (old rule for two-dot turns)"), printed.toString())
        // Read under the new rule, the same moves do not give the logged game.
        assertEquals(1, LogCheck.run(listOf(logFile(text.replace("level/1 1-15", "level/2 1-15")).path)))
    }

    @Test
    fun `a level game that used the booster from an ad replays, and only with it`() {
        val level = Campaign.level(2, 4) // wall 1, undo 1
        val game = Game(LevelRecord(level, emptyList(), ad = level.adBooster(1)))
        fun wall() = game.apply(Action.Wall(game.state.legalMoves().first()))
        fun place() = game.apply(Action.Place(game.state.legalMoves().first()))

        wall(); place(); place()
        wall(); place()
        assertEquals(0, game.state.boostersLeft(Player.RED, Booster.WALL), "the level's wall and the ad's")
        val entry = GameLogEntry.start(game.record, level.strength.text, threatHighlight = false, now = 0)
            .copy(red = game.state.score(Player.RED), blue = game.state.score(Player.BLUE), record = game.record)
        assertTrue(" !wall |" in entry.toJson(), entry.toJson())
        assertEquals(0, LogCheck.run(listOf(logFile(entry.toJson()).path)))

        val withoutAd = entry.copy(record = LevelRecord(level, game.record.actions))
        assertEquals(1, LogCheck.run(listOf(logFile(withoutAd.toJson()).path)), "a second wall needs the ad's")
    }

    @Test
    fun `a missing file is a problem, not a crash`() {
        assertTrue(LogCheck.run(listOf("/no/such/log.txt")) > 0)
    }
}
