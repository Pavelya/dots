package io.github.pavelya.dots.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import dots.campaign.Cosmetic
import io.github.pavelya.dots.ads.AdRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.random.Random

/**
 * A damaged file in the settings, purchases or ad log store is read as an empty store, and the
 * next write works, so the game still starts. What each loses is safe to lose: the settings go back
 * to their defaults, Google Play brings the purchases back, and the ad limits start a new day.
 */
class DamagedStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** Opens the store in [file] as the app does; close() is what a restart does. */
    private class Session(file: File) {
        private val job = SupervisorJob()
        val scope = CoroutineScope(Dispatchers.IO + job)
        val store = preferencesStore(scope) { file }

        suspend fun close() = job.cancelAndJoin()
    }

    /**
     * A store file of random bytes, and proof that it is damaged: a store opened without the app's
     * care for damage cannot read a copy of it.
     */
    private fun damaged(name: String): File {
        val bytes = Random(name.hashCode()).nextBytes(256)
        val copy = folder.root.resolve("copy-$name.preferences_pb").apply { writeBytes(bytes) }
        val job = SupervisorJob()
        val plain = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { copy }
        assertThrows(CorruptionException::class.java) { runBlocking { plain.data.first() } }
        runBlocking { job.cancelAndJoin() }
        return folder.root.resolve("$name.preferences_pb").apply { writeBytes(bytes) }
    }

    @Test
    fun `a damaged settings file is read as the defaults, and the next change is saved`() = runBlocking {
        val file = damaged("settings")

        val first = Session(file)
        assertEquals(emptyPreferences(), first.store.data.first())
        val settings = SettingsRepository(first.store)
        assertEquals(AppSettings(), settings.settings.first())
        settings.update { it.copy(sound = false) }
        first.close()

        val second = Session(file)
        assertEquals(AppSettings(sound = false), SettingsRepository(second.store).settings.first())
        second.close()
    }

    @Test
    fun `a damaged purchases file is read as nothing bought, and the next save is kept`() = runBlocking {
        val file = damaged(StoredPurchases.NAME)

        val first = Session(file)
        assertEquals(emptyPreferences(), first.store.data.first())
        val bought = StoredPurchases(first.store)
        assertEquals(emptySet<Cosmetic>(), bought.read())
        bought.save(setOf(Cosmetic.STAR_CHART))
        first.close()

        val second = Session(file)
        assertEquals(setOf(Cosmetic.STAR_CHART), StoredPurchases(second.store).read())
        second.close()
    }

    @Test
    fun `a damaged ad log is read as no ads watched, and the next ad is counted`() = runBlocking {
        val file = damaged(StoredAdLog.NAME)

        val first = Session(file)
        assertEquals(emptyPreferences(), first.store.data.first())
        val log = StoredAdLog(first.store, first.scope)
        assertEquals(AdRecord(), log.record.filterNotNull().first())
        log.watched(today = 100)
        assertEquals(AdRecord(day = 100, watched = 1), log.record.filterNotNull().first { it.watched == 1 })
        first.close()

        val second = Session(file)
        assertEquals(AdRecord(day = 100, watched = 1), StoredAdLog(second.store, second.scope).record.filterNotNull().first())
        second.close()
    }
}
