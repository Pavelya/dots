package io.github.pavelya.dots.ads

import android.app.Activity
import dots.campaign.Campaign
import dots.campaign.Chest
import dots.campaign.Reward
import dots.engine.Booster
import io.github.pavelya.dots.age.AgeRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * The rewarded ads' rules (docs/design/money.md, "Rewarded ads"): the two places, at most 3 ads a
 * day, none in World 1, none for 24 hours after a purchase, none with Show ad offers off or with no
 * ad ready, and the reward given once, only after the ad has been watched.
 */
@RunWith(RobolectricTestRunner::class)
class AdOffersTest {
    /** Google's ads as the test sets them: the test plays each ad's events itself. */
    private class FakeAds : Ads {
        val shown = MutableStateFlow(AdsState(allowed = true, ready = true))
        override val state: StateFlow<AdsState> = shown.asStateFlow()
        var loads = 0
        var shows = 0
        private var events: Triple<() -> Unit, () -> Unit, () -> Unit>? = null

        override fun start(activity: Activity, wait: ConsentWait, answered: () -> Unit) = Unit

        override fun load() {
            loads++
        }

        override fun show(activity: Activity, shown: () -> Unit, earned: () -> Unit, closed: () -> Unit) {
            shows++
            events = Triple(shown, earned, closed)
        }

        override fun choices(activity: Activity) = Unit

        override fun forgetConsent() = Unit

        fun onScreen() = events!!.first()

        fun rewarded() = events!!.second()

        fun gone() = events!!.third()
    }

    /** The record kept in memory. */
    private class Memory : AdLog {
        private val kept = MutableStateFlow<AdRecord?>(AdRecord())
        override val record: StateFlow<AdRecord?> = kept.asStateFlow()

        override suspend fun watched(today: Long) {
            val before = kept.value ?: AdRecord()
            kept.value = before.copy(day = today, watched = before.watchedOn(today) + 1)
        }

        override suspend fun paid(at: Long) {
            kept.value = (kept.value ?: AdRecord()).copy(paidAt = at)
        }
    }

    private val ads = FakeAds()
    private val log = Memory()
    private val on = MutableStateFlow<Boolean?>(true)
    private val age = MutableStateFlow(AgeRule.NO_LIMIT)
    private var now = 1_800_000_000_000L
    private var today = 20_000L
    private val offers = AdOffers({ ads }, log, ads.state, on, age, { now }, { today }, CoroutineScope(Dispatchers.Unconfined))
    private val activity: Activity get() = Robolectric.buildActivity(Activity::class.java).get()

    /** Watches one ad to its end: on the screen, the reward, closed. Returns the rewards given. */
    private fun watchOne(): Int {
        var rewards = 0
        offers.watch(activity, reward = { rewards++ })
        ads.onScreen()
        ads.rewarded()
        ads.gone()
        return rewards
    }

    @Test
    fun `at most 3 ads a day across both places, then none until the next day`() {
        repeat(AdRules.PER_DAY) {
            assertTrue("ad ${it + 1} of the day", offers.canOffer())
            assertEquals(1, watchOne())
        }
        assertFalse("the fourth ad of the day", offers.canOffer())
        val shows = ads.shows
        offers.watch(activity, reward = { error("no reward past the limit") })
        assertEquals("not even shown", shows, ads.shows)

        today += 1
        assertTrue("a new day from local midnight", offers.canOffer())
    }

    @Test
    fun `no offers in World 1, in practice, or on a level with no booster but Undo`() {
        val world1 = Campaign.levels.filter { it.world == 1 }
        assertTrue(world1.isNotEmpty())
        for (level in world1) {
            assertFalse(level.code, AdPlaces.offersRetry(level, practice = false))
            for (failed in 1..4) assertNull(level.code, AdPlaces.retry(level, practice = false, failed = failed))
        }

        val level21 = Campaign.level(2, 1)
        assertTrue(AdPlaces.offersRetry(level21, practice = false))
        for (failed in 1..4) assertEquals("World 2 allows only Wall", Booster.WALL, AdPlaces.retry(level21, practice = false, failed = failed))
        assertFalse("a practice game", AdPlaces.offersRetry(level21, practice = true))
        assertNull("a practice game", AdPlaces.retry(level21, practice = true, failed = 1))
        for (level in Campaign.levels.filter { it.boosters.keys.all { kind -> kind == Booster.UNDO } }) {
            assertFalse(level.code, AdPlaces.offersRetry(level, practice = false))
            assertNull(level.code, AdPlaces.retry(level, practice = false, failed = 1))
        }
    }

    @Test
    fun `the next failure offers another kind the level allows`() {
        val level48 = Campaign.level(4, 8) // hint 1, double-dot 1, undo 1
        assertEquals(
            listOf(Booster.HINT, Booster.DOUBLE_DOT, Booster.HINT),
            (1..3).map { AdPlaces.retry(level48, practice = false, failed = it) },
        )
        for (level in Campaign.levels.filter { AdPlaces.offersRetry(it, practice = false) }) {
            for (failed in 1..6) {
                val offered = AdPlaces.retry(level, practice = false, failed = failed)!!
                assertTrue("${level.code} offers ${offered.text}", offered != Booster.UNDO && offered in level.boosters)
                if (level.adBoosters.size >= 2) assertNotEquals(level.code, offered, AdPlaces.retry(level, practice = false, failed = failed + 1))
            }
        }
    }

    @Test
    fun `only a chest of two boosters from World 2 offers to keep both`() {
        for (chest in Campaign.chests) assertEquals(chest.after.code, !chest.isSingle && chest.after.world > 1, AdPlaces.chest(chest))
        assertTrue("the chest after 2-15", AdPlaces.chest(Campaign.chests.first { !it.isSingle }))
        val worldOne = Chest(Campaign.level(1, 10), listOf(Reward(Booster.WALL, 2), Reward(Booster.BOMB, 2)))
        assertFalse("never in World 1", AdPlaces.chest(worldOne))
    }

    @Test
    fun `no offers for 24 hours after a purchase`() {
        runBlocking { log.paid(now) }
        assertFalse(offers.canOffer())
        now += AdRules.PAUSE_AFTER_PURCHASE - 1
        assertFalse("a minute before the 24 hours are up", offers.canOffer())
        now += 1
        assertTrue(offers.canOffer())
    }

    @Test
    fun `no offers with Show ad offers off`() {
        on.value = false
        assertFalse(offers.canOffer())
        offers.prepare()
        assertEquals("no ad loaded for an offer that can't show", 0, ads.loads)
        on.value = true
        assertTrue(offers.canOffer())
    }

    @Test
    fun `no offer until an ad is ready, and none before Google's consent form allows ads`() {
        ads.shown.value = AdsState(allowed = true, ready = false)
        assertFalse(offers.canOffer())
        ads.shown.value = AdsState(allowed = false, ready = true)
        assertFalse(offers.canOffer())
        ads.shown.value = AdsState(allowed = true, ready = true)
        assertTrue(offers.canOffer())
    }

    @Test
    fun `no offer and no ad loaded for a player under 13, or before Google Play's age rule is known`() {
        for (rule in listOf(AgeRule.CHILD, AgeRule.ASKING)) {
            age.value = rule
            assertFalse("$rule", offers.canOffer())
            offers.prepare()
            assertEquals("$rule: no ad loaded", 0, ads.loads)
            assertEquals("$rule: screens are told", rule, offers.inputs.value.age)
        }
        for (rule in listOf(AgeRule.TEEN, AgeRule.NO_LIMIT)) {
            age.value = rule
            assertTrue("$rule", offers.canOffer())
        }
    }

    @Test
    fun `the reward is given once, and only after the ad has been watched to its reward`() {
        var rewards = 0
        var closedWith: Boolean? = null
        offers.watch(activity, reward = { rewards++ }, closed = { closedWith = it })
        ads.onScreen()
        assertEquals("nothing while the ad plays", 0, rewards)
        ads.rewarded()
        ads.rewarded()
        assertEquals("once", 1, rewards)
        ads.gone()
        ads.gone()
        assertEquals(true, closedWith)
        assertEquals(1, rewards)
    }

    @Test
    fun `an ad closed early gives nothing, still counts toward the day, and the offer stays`() {
        var rewards = 0
        var closedWith: Boolean? = null
        offers.watch(activity, reward = { rewards++ }, closed = { closedWith = it })
        ads.onScreen()
        ads.gone()
        ads.rewarded() // too late: the ad has gone
        assertEquals(0, rewards)
        assertEquals(false, closedWith)
        assertEquals(1, log.record.value?.watchedOn(today))
        assertTrue("the offer is still there", offers.canOffer())
    }

    @Test
    fun `an ad is made ready only when today allows an offer, and the next one after each ad`() {
        offers.prepare()
        assertEquals(1, ads.loads)
        watchOne()
        assertEquals("the next ad, after the first", 2, ads.loads)
        watchOne()
        watchOne()
        assertEquals("none after the third of the day", 3, ads.loads)
        offers.prepare()
        assertEquals(3, ads.loads)
    }
}
