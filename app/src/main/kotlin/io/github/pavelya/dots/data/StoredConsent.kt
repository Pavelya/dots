package io.github.pavelya.dots.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Whether Google's consent form is settled for this player: answered, or not needed where they are.
 * The loading screen then doesn't wait for Google ([io.github.pavelya.dots.ads.ConsentWait]).
 * Google's library can't say so itself until it is asked, and that waits for Google Play's age
 * answer. Only this yes or no is kept, never the answer. In the ad limits' store ([StoredAdLog]),
 * so it is not backed up: a new phone waits for Google once.
 */
class StoredConsent(private val store: DataStore<Preferences>) {
    /** Read off the main thread: DataStore opens a file on its caller's thread, and the ad limits' first read waits for that. */
    suspend fun stands(): Boolean = withContext(Dispatchers.IO) { store.data.first()[STANDS] ?: false }

    suspend fun keep(stands: Boolean) {
        store.edit { it[STANDS] = stands }
    }

    private companion object {
        val STANDS = booleanPreferencesKey("consent_stands")
    }
}
