package io.github.pavelya.dots.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Settings kept on the phone. A stored value that is no longer valid falls back to its default. */
class SettingsRepository(private val store: DataStore<Preferences>) {

    val settings: Flow<AppSettings> = store.data.map(::read)

    suspend fun update(change: (AppSettings) -> AppSettings) {
        store.edit { prefs ->
            val next = change(read(prefs))
            prefs[COMPUTER_BOARD] = next.computerSetup.boardSize.name
            prefs[COMPUTER_LENGTH] = next.computerSetup.length.name
            prefs[TWO_BOARD] = next.twoPlayerSetup.boardSize.name
            prefs[TWO_LENGTH] = next.twoPlayerSetup.length.name
            prefs.remove(OLD_BOARD)
            prefs.remove(OLD_LENGTH)
            prefs[THREATS] = next.threatHighlight
            prefs[SOUND] = next.sound
            prefs[MUSIC_VOLUME] = next.musicVolume
            prefs[EFFECTS_VOLUME] = next.effectsVolume
            prefs[VIBRATION] = next.vibration
            prefs[HIGH_CONTRAST] = next.highContrast
            prefs[LINKS] = next.links
            prefs[PLACING] = next.placing.name
            prefs.remove(OLD_PLACING)
            prefs[TUTORIAL_SKIPPED] = next.tutorialSkipped
            prefs[TITLE_SHOWN] = next.titleShown
            prefs[LEVEL_NOTE_OPENED] = next.levelNoteOpened
            prefs[MEETINGS_SKIPPED] = next.meetingsSkipped.map { it.name }.toSet()
            prefs[DAILY_AHEAD] = next.dailyAhead
            prefs[SHOW_AD_OFFERS] = next.showAdOffers
            prefs[ADS_IN_EU] = next.adsInEu
        }
    }

    /**
     * Marks Google Play's review prompt as asked at [now] and returns true, if [ReviewRule.isDue];
     * otherwise changes nothing and returns false. Checked and marked in one save, so one ask
     * never turns into two. Not a setting: the player never sees it.
     */
    suspend fun askReview(now: Long): Boolean {
        var asked = false
        store.edit { prefs ->
            asked = ReviewRule.isDue(prefs[REVIEW_ASKED], now)
            if (asked) prefs[REVIEW_ASKED] = now
        }
        return asked
    }

    private fun read(prefs: Preferences): AppSettings {
        val defaults = AppSettings()
        // The one setup saved before each mode had its own (A-45) becomes both modes' setup.
        val board = enumOrNull<BoardSize>(prefs[OLD_BOARD])
        val length = enumOrNull<GameLength>(prefs[OLD_LENGTH])
        fun setup(boardKey: Preferences.Key<String>, lengthKey: Preferences.Key<String>, default: FreeSetup) = FreeSetup(
            boardSize = enumOrNull<BoardSize>(prefs[boardKey]) ?: board ?: default.boardSize,
            length = enumOrNull<GameLength>(prefs[lengthKey]) ?: length ?: default.length,
        )
        return AppSettings(
            computerSetup = setup(COMPUTER_BOARD, COMPUTER_LENGTH, defaults.computerSetup),
            twoPlayerSetup = setup(TWO_BOARD, TWO_LENGTH, defaults.twoPlayerSetup),
            threatHighlight = prefs[THREATS] ?: defaults.threatHighlight,
            sound = prefs[SOUND] ?: defaults.sound,
            musicVolume = volumeOrNull(prefs[MUSIC_VOLUME]) ?: defaults.musicVolume,
            effectsVolume = volumeOrNull(prefs[EFFECTS_VOLUME]) ?: defaults.effectsVolume,
            vibration = prefs[VIBRATION] ?: defaults.vibration,
            highContrast = prefs[HIGH_CONTRAST] ?: defaults.highContrast,
            links = prefs[LINKS] ?: defaults.links,
            placing = enumOrNull<PlacingMethod>(prefs[PLACING]) ?: defaults.placing,
            tutorialSkipped = prefs[TUTORIAL_SKIPPED] ?: defaults.tutorialSkipped,
            titleShown = prefs[TITLE_SHOWN] ?: defaults.titleShown,
            levelNoteOpened = prefs[LEVEL_NOTE_OPENED] ?: defaults.levelNoteOpened,
            meetingsSkipped = prefs[MEETINGS_SKIPPED]?.mapNotNull { enumOrNull<FirstMeeting>(it) }?.toSet() ?: defaults.meetingsSkipped,
            dailyAhead = prefs[DAILY_AHEAD] ?: defaults.dailyAhead,
            showAdOffers = prefs[SHOW_AD_OFFERS] ?: defaults.showAdOffers,
            adsInEu = prefs[ADS_IN_EU] ?: defaults.adsInEu,
        )
    }

    private fun volumeOrNull(stored: Int?): Int? = stored?.takeIf { it in 0..AppSettings.MAX_VOLUME }

    private inline fun <reified E : Enum<E>> enumOrNull(name: String?): E? =
        enumValues<E>().firstOrNull { it.name == name }

    private companion object {
        val COMPUTER_BOARD = stringPreferencesKey("computer_board_size")
        val COMPUTER_LENGTH = stringPreferencesKey("computer_game_length")
        val TWO_BOARD = stringPreferencesKey("two_players_board_size")
        val TWO_LENGTH = stringPreferencesKey("two_players_game_length")

        /**
         * The one board size and game length both modes shared before each kept its own. Every
         * save wrote them, chosen or not, so a player who had the app gets them in both modes;
         * the next save removes them.
         */
        val OLD_BOARD = stringPreferencesKey("board_size")
        val OLD_LENGTH = stringPreferencesKey("game_length")
        val THREATS = booleanPreferencesKey("threat_highlight")
        val SOUND = booleanPreferencesKey("sound")
        val MUSIC_VOLUME = intPreferencesKey("music_volume")
        val EFFECTS_VOLUME = intPreferencesKey("effects_volume")
        val VIBRATION = booleanPreferencesKey("vibration")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LINKS = booleanPreferencesKey("links")
        /**
         * The placing method. Its name changed when drag became the default (decision 0026): every
         * save wrote the method, chosen or not, so the value under [OLD_PLACING] is ignored, and
         * every player who had the app starts on drag once. The next save removes it.
         */
        val PLACING = stringPreferencesKey("placing_method")
        val OLD_PLACING = stringPreferencesKey("placing")
        val TUTORIAL_SKIPPED = booleanPreferencesKey("tutorial_skipped")
        val TITLE_SHOWN = booleanPreferencesKey("title_shown")
        val LEVEL_NOTE_OPENED = booleanPreferencesKey("level_note_opened")
        val MEETINGS_SKIPPED = stringSetPreferencesKey("meetings_skipped")
        val DAILY_AHEAD = booleanPreferencesKey("developer_daily_ahead")
        val SHOW_AD_OFFERS = booleanPreferencesKey("show_ad_offers")
        val ADS_IN_EU = booleanPreferencesKey("developer_ads_in_eu")

        /** When the review prompt was last asked for, in milliseconds since 1970 ([askReview]). */
        val REVIEW_ASKED = longPreferencesKey("review_asked_at")
    }
}
