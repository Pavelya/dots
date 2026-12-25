package io.github.pavelya.dots.data

import dots.ai.Ai
import dots.campaign.Campaign
import dots.engine.Action
import dots.engine.GameSettings
import dots.engine.GameState
import dots.engine.Opening
import dots.engine.Player
import dots.engine.Pos
import dots.log.GameLogEntry
import dots.log.Outcome
import io.github.pavelya.dots.game.GameViewModel
import io.github.pavelya.dots.game.gameViewModel
import io.github.pavelya.dots.game.levelGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.concurrent.Executor

/** Plays the first free point; predictable, so tests can follow the game. */
private class FirstFreePoint : Ai {
    override fun choose(state: GameState): Action = Action.Place(state.legalMoves().first())
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private val sameThread = Executor { it.run() }
    private val settings = GameSettings(width = 7, height = 7, dotsPerPlayer = 4, opening = Opening.CROSS)

    init {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** A store on [dir], as the app opens it after a (re)start. */
    private fun openStore(dir: File = folder.root, logLimit: Int = GameStore.LOG_LIMIT) = GameStore({ dir }, "test-1", sameThread, logLimit)

    private fun newGame() = GameLogEntry.start(settings, "test", threatHighlight = false, now = 0)

    private fun play(store: GameStore, start: GameLogEntry) =
        GameViewModel(start, ::newGame, computerFor = { FirstFreePoint() }, journal = store, computerDispatcher = dispatcher)

    /** A new game against the computer, started the way the home screen starts one. */
    private fun vsComputer(store: GameStore) = newGame().let { store.start(it); play(store, it) }

    /** Opens the saved game the way the app's game screen does. */
    private fun resume(store: GameStore) = play(store, checkNotNull(store.saved(GameMode.FREE_PLAY)) { "no saved game" })

    private fun GameViewModel.place(pos: Pos) {
        onTap(pos)
        onTap(pos)
    }

    @Test
    fun `a game closed mid-way comes back in the same position`() = runTest(dispatcher) {
        val store = openStore()
        val before = vsComputer(store)
        before.place(Pos(0, 6))
        advanceUntilIdle()
        before.place(Pos(6, 6))
        advanceUntilIdle()
        before.place(Pos(6, 0))
        advanceUntilIdle()
        before.undo()

        // Android kills the app: everything in memory is gone, only the files are left.
        val after = resume(openStore())
        advanceUntilIdle()

        val was = before.ui.value
        val now = after.ui.value
        assertEquals(was.state.toAscii(), now.state.toAscii())
        assertEquals(was.state.toMove, now.state.toMove)
        assertEquals(was.state.dotsLeft(Player.RED), now.state.dotsLeft(Player.RED))
        assertEquals(was.lastMove, now.lastMove)
        assertEquals(was.canUndo, now.canUndo)
        assertEquals(1, after.undoCount)
        assertTrue(now.vsComputer)
    }

    @Test
    fun `a game closed while the computer was to move gets its reply after resuming`() = runTest(dispatcher) {
        val store = openStore()
        val before = vsComputer(store)
        before.place(Pos(0, 6))
        assertTrue(before.ui.value.thinking) // closed before the computer answered

        val after = resume(openStore())
        advanceUntilIdle()

        assertEquals(2, after.ui.value.state.moveCount)
        assertEquals(Player.RED, after.ui.value.state.toMove)
    }

    @Test
    fun `a finished game goes to the log, consistent with its record, and is no longer resumable`() = runTest(dispatcher) {
        val store = openStore()
        val vm = vsComputer(store)
        while (!vm.ui.value.state.isOver) {
            vm.place(vm.ui.value.state.legalMoves().last())
            advanceUntilIdle()
        }

        assertNull(store.saved(GameMode.FREE_PLAY))
        assertEquals(1, store.loggedGames.value)
        val reopened = openStore()
        assertTrue(reopened.saved.value.isEmpty())
        assertEquals(1, reopened.loggedGames.value)

        val logged = GameLogEntry.parseLog(reopened.logFile.readText()).single()
        assertEquals(Outcome.FINISHED, logged.outcome)
        assertEquals("test-1", logged.appVersion)
        assertEquals(8, logged.record.actions.size)
        assertNull(logged.check())
    }

    @Test
    fun `starting another game logs the unfinished one as abandoned, unless it had no moves`() = runTest(dispatcher) {
        val store = openStore()
        val vm = vsComputer(store)
        vm.playAgain() // no moves yet: nothing to log
        assertEquals(0, store.loggedGames.value)

        vm.place(Pos(0, 6))
        advanceUntilIdle()
        vm.playAgain()

        val logged = GameLogEntry.parseLog(store.logFile.readText()).single()
        assertEquals(Outcome.ABANDONED, logged.outcome)
        assertEquals(2, logged.record.actions.size)
        assertNull(logged.check())
        assertEquals(0, checkNotNull(store.saved(GameMode.FREE_PLAY)).record.actions.size)
    }

    @Test
    fun `time away from the game is not counted as playing time`() {
        var now = 1_000_000L
        val store = openStore()
        val vm = gameViewModel(newSettings = { settings }, journal = store, clock = { now })
        now += 10_000
        vm.place(Pos(0, 6))
        now += 3_600_000 // an hour away
        vm.place(Pos(6, 6))

        val saved = checkNotNull(store.saved(GameMode.TWO_PLAYERS))
        assertEquals(10_000 + GameLogEntry.IDLE_CAP_MILLIS, saved.playMillis)
        assertEquals(now, saved.updatedAt)
    }

    @Test
    fun `a damaged saved game is ignored instead of crashing the app`() {
        File(folder.root, "saved-free-play.json").writeText("{\"app\":\"x\", broken")
        val store = openStore()
        assertTrue(store.saved.value.isEmpty())
        assertTrue(store.loaded.value)
        assertFalse(File(folder.root, "game-log.txt").exists())
    }

    @Test
    fun `each mode keeps its own saved game, and a new game replaces only its own mode's`() {
        val store = openStore()
        val free = newGame().copy(startedAt = 1)
        val two = GameLogEntry.start(settings, GameLogEntry.HUMAN, threatHighlight = false, now = 2)
        val level = levelGame(Campaign.levels.first(), threatHighlight = false, now = 3)
        store.start(free)
        store.start(two)
        store.start(level)

        val reopened = openStore()
        assertEquals(setOf(GameMode.CAMPAIGN, GameMode.FREE_PLAY, GameMode.TWO_PLAYERS), reopened.saved.value.keys)
        assertEquals(1L, reopened.saved(GameMode.FREE_PLAY)?.startedAt)
        assertEquals(2L, reopened.saved(GameMode.TWO_PLAYERS)?.startedAt)
        assertEquals(3L, reopened.saved(GameMode.CAMPAIGN)?.startedAt)

        reopened.start(newGame().copy(startedAt = 4))
        assertEquals(4L, reopened.saved(GameMode.FREE_PLAY)?.startedAt)
        assertEquals(2L, reopened.saved(GameMode.TWO_PLAYERS)?.startedAt)
        assertEquals(3L, reopened.saved(GameMode.CAMPAIGN)?.startedAt)
    }

    @Test
    fun `the one saved game of older versions becomes the saved game of its mode`() {
        val old = GameLogEntry.start(settings, GameLogEntry.HUMAN, threatHighlight = false, now = 7)
        File(folder.root, "current-game.json").writeText(old.toJson() + "\n")

        val store = openStore()

        assertEquals(7L, store.saved(GameMode.TWO_PLAYERS)?.startedAt)
        assertEquals(setOf(GameMode.TWO_PLAYERS), store.saved.value.keys)
        assertFalse(File(folder.root, "current-game.json").exists())
        assertEquals(7L, openStore().saved(GameMode.TWO_PLAYERS)?.startedAt)
    }

    /** A finished game, told apart from the others by when it started. */
    @Test
    fun `a forgotten game is gone for good and not logged`() {
        val store = openStore()
        store.start(newGame())
        store.forget(GameMode.FREE_PLAY)
        assertNull(store.saved(GameMode.FREE_PLAY))
        assertNull(openStore().saved(GameMode.FREE_PLAY))
        assertEquals(0, store.loggedGames.value)
    }

    private fun finished(startedAt: Long) = newGame().copy(startedAt = startedAt, outcome = Outcome.FINISHED)

    /** When each game in the log started, oldest first; every line must read as a whole game. */
    private fun logStarts(): List<Long> {
        val text = File(folder.root, "game-log.txt").readText()
        val lines = text.lines().filter { it.isNotBlank() }
        val games = GameLogEntry.parseLog(text) { line, problem -> throw AssertionError("line $line is broken: $problem") }
        assertEquals("every line is a game", lines.size, games.size)
        return games.map { it.startedAt }
    }

    @Test
    fun `past the limit the log keeps only the newest games, and the count matches the file`() {
        val store = openStore(logLimit = 5)
        for (game in 0L until 12L) store.finish(finished(game))

        assertEquals(listOf(7L, 8L, 9L, 10L, 11L), logStarts())
        assertEquals(5, store.loggedGames.value)
        assertEquals(5, openStore(logLimit = 5).loggedGames.value)
    }

    @Test
    fun `the default limit keeps the newest 500 games`() {
        val store = openStore()
        for (game in 0L until 503L) store.finish(finished(game))

        assertEquals((3L until 503L).toList(), logStarts())
        assertEquals(500, store.loggedGames.value)
    }

    @Test
    fun `a log longer than the limit, from an older version, is cut to the newest games when the store opens`() {
        File(folder.root, "game-log.txt").writeText((0L until 8L).joinToString("") { finished(it).toJson() + "\n" })

        val store = openStore(logLimit = 3)

        assertEquals(listOf(5L, 6L, 7L), logStarts())
        assertEquals(3, store.loggedGames.value)
    }

    @Test
    fun `a kill during the trim leaves the old log or the new one whole, never a broken line`() {
        val store = openStore(logLimit = 3)
        for (game in 0L until 3L) store.finish(finished(game))

        // The new log cannot be written, as when Android kills the app before the rename.
        val temporary = File(folder.root, "game-log.txt.tmp")
        assertTrue(temporary.mkdir())
        assertTrue(runCatching { store.finish(finished(3)) }.isFailure)
        assertEquals("the old log, whole", listOf(0L, 1L, 2L), logStarts())
        assertEquals(3, openStore(logLimit = 3).loggedGames.value)

        // The kill left half a new log behind; the next trim replaces it, and the log is the new one, whole.
        temporary.delete()
        temporary.writeText(finished(1).toJson() + "\n" + finished(2).toJson().take(40))
        val reopened = openStore(logLimit = 3)
        assertEquals(listOf(0L, 1L, 2L), logStarts())
        reopened.finish(finished(4))
        assertEquals("the new log, whole", listOf(1L, 2L, 4L), logStarts())
        assertEquals(3, reopened.loggedGames.value)
        assertFalse(temporary.exists())
    }
}
