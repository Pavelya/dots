package io.github.pavelya.dots.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dots.engine.Opening
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** Opens the settings file as the app would after a start; close() is what a restart does. */
    private class Session(file: java.io.File) {
        private val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        val repository = SettingsRepository(store)

        /**
         * Waits until the store has let go of the file. Cancelling without waiting lets the next
         * session open the file while this one still holds it, which DataStore refuses.
         */
        suspend fun close() = job.cancelAndJoin()
    }

    private fun file() = folder.root.resolve("settings.preferences_pb")

    @Test
    fun `a fresh install uses the POC format`() = runBlocking {
        val session = Session(file())
        assertEquals(AppSettings(), session.repository.settings.first())
        session.close()
    }

    @Test
    fun `settings survive a restart`() = runBlocking {
        // Every setting away from its default, so a value that is not saved shows up.
        val chosen = AppSettings(
            computerSetup = FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED),
            twoPlayerSetup = FreeSetup(BoardSize.SMALL, GameLength.LONG),
            threatHighlight = true,
            sound = false,
            musicVolume = 0,
            effectsVolume = 35,
            vibration = false,
            highContrast = true,
            links = true,
            placing = PlacingMethod.TWO_TAPS,
            tutorialSkipped = true,
            titleShown = true,
            levelNoteOpened = true,
            meetingsSkipped = setOf(FirstMeeting.ROCKS, FirstMeeting.PEARLS),
            dailyAhead = true,
            showAdOffers = false,
            adsInEu = true,
        )
        for (property in AppSettings::class.java.declaredFields.filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }) {
            property.isAccessible = true
            assertNotEquals("${property.name} is at its default", property.get(AppSettings()), property.get(chosen))
        }
        val first = Session(file())
        first.repository.update { chosen }
        first.close()

        val second = Session(file())
        assertEquals(chosen, second.repository.settings.first())
        second.close()
    }

    @Test
    fun `a fresh install places dots by drag`() = runBlocking {
        val session = Session(file())
        assertEquals(PlacingMethod.DRAG, session.repository.settings.first().placing)
        session.close()
    }

    @Test
    fun `a player who had the app switches to drag once, then keeps what they choose`() = runBlocking {
        // What the app saved before drag became the default (decision 0026): every setting at each
        // change, two taps included, here after the player turned vibration off.
        val first = Session(file())
        first.store.edit {
            it[stringPreferencesKey("placing")] = "TWO_TAPS"
            it[booleanPreferencesKey("vibration")] = false
        }
        val updated = first.repository.settings.first()
        assertEquals(PlacingMethod.DRAG, updated.placing)
        assertEquals(false, updated.vibration)

        // The next save drops the old value, and two taps chosen now stays after a restart.
        first.repository.update { it.copy(placing = PlacingMethod.TWO_TAPS) }
        assertEquals(null, first.store.data.first()[stringPreferencesKey("placing")])
        first.close()

        val second = Session(file())
        assertEquals(PlacingMethod.TWO_TAPS, second.repository.settings.first().placing)
        assertEquals(false, second.repository.settings.first().vibration)
        second.close()
    }

    @Test
    fun `each mode keeps its own board and length, also after a restart`() = runBlocking {
        val first = Session(file())
        first.repository.update { it.withSetup(GameMode.TWO_PLAYERS, FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED)) }
        assertEquals(FreeSetup(), first.repository.settings.first().setup(GameMode.FREE_PLAY))
        first.repository.update { it.withSetup(GameMode.FREE_PLAY, FreeSetup(BoardSize.SMALL, GameLength.SHORT)) }
        first.close()

        val second = Session(file())
        val settings = second.repository.settings.first()
        assertEquals(FreeSetup(BoardSize.SMALL, GameLength.SHORT), settings.setup(GameMode.FREE_PLAY))
        assertEquals(FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED), settings.setup(GameMode.TWO_PLAYERS))
        second.close()
    }

    @Test
    fun `a player who chose a board and length before each mode had its own gets them in both modes`() = runBlocking {
        // What the app saved before (A-45): one board size and game length for both modes, written
        // at every save, here with the player's 20 x 20 and Open-ended.
        val first = Session(file())
        first.store.edit {
            it[stringPreferencesKey("board_size")] = "LARGE"
            it[stringPreferencesKey("game_length")] = "OPEN_ENDED"
            it[booleanPreferencesKey("vibration")] = false
        }
        val upgraded = first.repository.settings.first()
        val chosen = FreeSetup(BoardSize.LARGE, GameLength.OPEN_ENDED)
        assertEquals(chosen, upgraded.computerSetup)
        assertEquals(chosen, upgraded.twoPlayerSetup)
        assertEquals(false, upgraded.vibration)

        // The next save keeps them in each mode's own place and drops the old values; a change to
        // one mode then leaves the other as it was, after a restart too.
        first.repository.update { it.withSetup(GameMode.FREE_PLAY, FreeSetup(BoardSize.SMALL, GameLength.SHORT)) }
        val stored = first.store.data.first()
        assertEquals(null, stored[stringPreferencesKey("board_size")])
        assertEquals(null, stored[stringPreferencesKey("game_length")])
        first.close()

        val second = Session(file())
        val settings = second.repository.settings.first()
        assertEquals(FreeSetup(BoardSize.SMALL, GameLength.SHORT), settings.computerSetup)
        assertEquals(chosen, settings.twoPlayerSetup)
        second.close()
    }

    @Test
    fun `a stored value the app no longer knows falls back to its default`() = runBlocking {
        val session = Session(file())
        session.store.edit { it[stringPreferencesKey("computer_board_size")] = "GIGANTIC" }
        assertEquals(BoardSize.STANDARD, session.repository.settings.first().computerSetup.boardSize)
        session.store.edit { it[intPreferencesKey("music_volume")] = 250 }
        assertEquals(AppSettings.DEFAULT_VOLUME, session.repository.settings.first().musicVolume)
        session.close()
    }

    @Test
    fun `the review prompt is asked at most once a month, also across restarts`() = runBlocking {
        val day = 24L * 60 * 60 * 1000
        val asked = 1_800_000_000_000L
        val first = Session(file())
        assertEquals(true, first.repository.askReview(asked))
        assertEquals(false, first.repository.askReview(asked))
        assertEquals(false, first.repository.askReview(asked + 29 * day))
        first.close()

        val second = Session(file())
        assertEquals(false, second.repository.askReview(asked + 29 * day))
        assertEquals(true, second.repository.askReview(asked + 30 * day))
        assertEquals(false, second.repository.askReview(asked + 31 * day))
        // Asking changes no setting.
        assertEquals(AppSettings(), second.repository.settings.first())
        second.close()
    }

    @Test
    fun `dots scale with the board, and games start from four crosses`() {
        val expected = mapOf(
            (BoardSize.SMALL to GameLength.SHORT) to 21, (BoardSize.SMALL to GameLength.LONG) to 43,
            (BoardSize.STANDARD to GameLength.SHORT) to 33, (BoardSize.STANDARD to GameLength.LONG) to 67,
            (BoardSize.LARGE to GameLength.SHORT) to 60, (BoardSize.LARGE to GameLength.LONG) to 120,
        )
        for ((key, dots) in expected) assertEquals("$key", dots, AppSettings.dotsFor(key.first, key.second))
        for (size in BoardSize.entries) assertEquals(null, AppSettings.dotsFor(size, GameLength.OPEN_ENDED))

        val game = FreeSetup(boardSize = BoardSize.SMALL).gameSettings(seed = 9)
        assertEquals(12, game.width)
        assertEquals(21, game.dotsPerPlayer)
        assertEquals(Opening.CROSSES, game.opening)
    }
}
