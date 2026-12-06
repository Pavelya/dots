package io.github.pavelya.dots.shop

import android.app.Activity
import com.android.billingclient.api.BillingClient.BillingResponseCode
import dots.campaign.Cosmetic
import dots.campaign.Progress
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import kotlin.time.Duration.Companion.milliseconds

/**
 * The Shop's Google Play (docs/design/money.md, "Owning an item" and "Prices by country"), against
 * a Google Play that answers with the billing library's response codes ([FakePlay]): buying,
 * acknowledging, restoring, refunds, an item also earned, and where Google Play can't sell.
 */
@RunWith(RobolectricTestRunner::class)
class PlayStoreTest {
    private val play = FakePlay()
    private val cache = Memory()

    /** Every answer comes at once, so each call has finished when it returns. */
    private fun store(cached: Memory = cache) = PlayStore(play, cached, CoroutineScope(Dispatchers.Unconfined))

    private val activity: Activity get() = Robolectric.buildActivity(Activity::class.java).get()

    @Test
    fun `where Google Play sells, the Shop has its prices in the player's currency`() {
        val store = store().apply { refresh() }
        assertEquals(Selling.YES, store.state.value.selling)
        assertEquals("11,99 zł", store.state.value.price(Cosmetic.STAR_CHART))
        assertEquals("3,99 zł", store.state.value.price(Cosmetic.LASSO))
        assertNull("not found, so not for sale", store.state.value.price(Cosmetic.RUBBER_STAMP))
    }

    @Test
    fun `every cosmetic is a product, with underscores for its hyphens`() {
        assertEquals(listOf("hearts_and_clubs", "lasso", "flame_and_frost", "rubber_stamp", "star_chart", "neon_arcade"), PlayStore.PRODUCTS)
        for (cosmetic in Cosmetic.entries) assertEquals(cosmetic, cosmeticOfProduct(cosmetic.productId))
    }

    @Test
    fun `a purchase is owned at once, acknowledged, and remembered for offline`() {
        val store = store().apply { refresh() }
        store.buy(activity, Cosmetic.STAR_CHART)
        assertEquals(listOf("star_chart"), play.launched)
        play.closes(BillingResponseCode.OK, listOf(paid("star_chart")))

        assertEquals(setOf(Cosmetic.STAR_CHART), store.state.value.bought)
        assertEquals(listOf("token-star_chart"), play.acknowledged)
        assertEquals(setOf(Cosmetic.STAR_CHART), cache.saved)

        // Offline on the next start: Google Play can't be reached, the purchase still counts.
        play.setup = BillingResponseCode.SERVICE_UNAVAILABLE
        val offline = store().apply { refresh() }
        assertEquals(setOf(Cosmetic.STAR_CHART), offline.state.value.bought)
        assertEquals(Selling.UNKNOWN, offline.state.value.selling)
    }

    @Test
    fun `each payment made on this phone is reported once, and a restore or a pending purchase is not`() {
        val payments = mutableListOf<Cosmetic>()
        play.purchases = listOf(paid("lasso", acknowledged = true))
        val store = store(Memory())
        CoroutineScope(Dispatchers.Unconfined).launch { store.paid.collect { payments += it } }
        store.refresh()
        assertEquals("restored, not paid now", emptyList<Cosmetic>(), payments)

        store.buy(activity, Cosmetic.STAR_CHART)
        play.closes(BillingResponseCode.OK, listOf(pending("star_chart")))
        assertEquals("pending: not paid yet", emptyList<Cosmetic>(), payments)
        play.purchases = listOf(paid("lasso", acknowledged = true), paid("star_chart"))
        store.refresh()
        assertEquals("paid at the shop later", listOf(Cosmetic.STAR_CHART), payments)

        store.buy(activity, Cosmetic.NEON_ARCADE)
        play.closes(BillingResponseCode.OK, listOf(paid("neon_arcade")))
        play.purchases = play.purchases + paid("neon_arcade", acknowledged = true)
        store.refresh()
        assertEquals(listOf(Cosmetic.STAR_CHART, Cosmetic.NEON_ARCADE), payments)
    }

    @Test
    fun `restoring on a new phone brings the purchases back, and acknowledges only those not acknowledged`() {
        play.purchases = listOf(paid("lasso", acknowledged = true), paid("neon_arcade"))
        val store = store(Memory()).apply { refresh() }
        assertEquals(setOf(Cosmetic.LASSO, Cosmetic.NEON_ARCADE), store.state.value.bought)
        assertEquals(listOf("token-neon_arcade"), play.acknowledged)
    }

    @Test
    fun `a refund takes the purchase away, and an item also earned stays owned`() {
        play.purchases = listOf(paid("star_chart", acknowledged = true), paid("lasso", acknowledged = true))
        val store = store().apply { refresh() }
        val earned = Progress(mapOf("1-1" to 3)).copy(cosmetics = setOf(Cosmetic.STAR_CHART.id))
        assertTrue(Owned.of(earned, store.state.value).owns(Cosmetic.LASSO))

        // Both refunded: Google Play no longer lists them.
        play.purchases = emptyList()
        store.refresh()
        assertEquals(emptySet<Cosmetic>(), store.state.value.bought)
        assertEquals("the phone forgets them too", emptySet<Cosmetic>(), cache.saved)
        val owned = Owned.of(earned, store.state.value)
        assertTrue("earned from a chest, so still owned", owned.owns(Cosmetic.STAR_CHART))
        assertFalse("only bought, so gone", owned.owns(Cosmetic.LASSO))
    }

    @Test
    fun `an item earned with stars stays owned after a refund of the same item`() {
        play.purchases = listOf(paid("hearts_and_clubs", acknowledged = true))
        val store = store().apply { refresh() }
        // 45 stars earn Hearts and clubs (40).
        val progress = Progress((1..15).associate { "1-$it" to 3 })
        assertTrue(Cosmetic.HEARTS_AND_CLUBS in progress.earned)

        play.purchases = emptyList()
        store.refresh()
        assertTrue(Owned.of(progress, store.state.value).owns(Cosmetic.HEARTS_AND_CLUBS))
    }

    @Test
    fun `with billing unavailable, the Shop only shows how to earn`() {
        play.setup = BillingResponseCode.BILLING_UNAVAILABLE
        val store = store().apply { refresh() }
        assertEquals(Selling.EARN_ONLY, store.state.value.selling)
        assertNull(store.state.value.price(Cosmetic.STAR_CHART))
    }

    @Test
    fun `in Russia and Belarus the Shop only shows how to earn, and purchases made elsewhere still count`() {
        for (country in listOf("RU", "by")) {
            play.country = country
            play.purchases = listOf(paid("star_chart", acknowledged = true))
            val store = store(Memory()).apply { refresh() }
            assertEquals(country, Selling.EARN_ONLY, store.state.value.selling)
            assertNull(country, store.state.value.price(Cosmetic.STAR_CHART))
            assertEquals(country, setOf(Cosmetic.STAR_CHART), store.state.value.bought)
        }
    }

    @Test
    fun `where Google Play has no product on sale, the Shop only shows how to earn`() {
        play.prices = emptyMap()
        val store = store().apply { refresh() }
        assertEquals(Selling.EARN_ONLY, store.state.value.selling)
    }

    @Test
    fun `an answer that doesn't come keeps what was known`() {
        val store = store().apply { refresh() }
        play.pricesCode = BillingResponseCode.NETWORK_ERROR
        play.purchasesCode = BillingResponseCode.NETWORK_ERROR
        play.purchases = emptyList()
        store.buy(activity, Cosmetic.LASSO)
        play.closes(BillingResponseCode.OK, listOf(paid("lasso", acknowledged = true)))
        store.refresh()
        assertEquals(Selling.YES, store.state.value.selling)
        assertEquals("11,99 zł", store.state.value.price(Cosmetic.STAR_CHART))
        assertEquals("not dropped while Google Play can't list purchases", setOf(Cosmetic.LASSO), store.state.value.bought)
    }

    @Test
    fun `a cancelled or failed Buy says so, and a failure can be tried again`() {
        val store = store().apply { refresh() }
        store.buy(activity, Cosmetic.NEON_ARCADE)
        play.closes(BillingResponseCode.USER_CANCELED)
        assertEquals(BuyOutcome.CANCELLED, store.state.value.outcomes[Cosmetic.NEON_ARCADE])

        store.buy(activity, Cosmetic.NEON_ARCADE)
        assertNull("a new Buy clears the last outcome", store.state.value.outcomes[Cosmetic.NEON_ARCADE])
        play.closes(BillingResponseCode.ERROR)
        assertEquals(BuyOutcome.FAILED, store.state.value.outcomes[Cosmetic.NEON_ARCADE])

        play.launchCode = BillingResponseCode.SERVICE_UNAVAILABLE
        store.buy(activity, Cosmetic.LASSO)
        assertEquals("the purchase screen didn't open", BuyOutcome.FAILED, store.state.value.outcomes[Cosmetic.LASSO])

        play.launchCode = BillingResponseCode.OK
        store.buy(activity, Cosmetic.NEON_ARCADE)
        play.closes(BillingResponseCode.OK, listOf(paid("neon_arcade")))
        assertEquals(setOf(Cosmetic.NEON_ARCADE), store.state.value.bought)
        assertNull(store.state.value.outcomes[Cosmetic.NEON_ARCADE])
    }

    @Test
    fun `a pending payment is not owned until it is paid, and one declined goes back on sale`() {
        val store = store().apply { refresh() }
        store.buy(activity, Cosmetic.STAR_CHART)
        play.closes(BillingResponseCode.OK, listOf(pending("star_chart")))
        assertEquals(BuyOutcome.PENDING, store.state.value.outcomes[Cosmetic.STAR_CHART])
        assertFalse(Cosmetic.STAR_CHART in store.state.value.bought)
        assertTrue("nothing to acknowledge yet", play.acknowledged.isEmpty())

        // Still pending at the next start; then paid.
        play.purchases = listOf(pending("star_chart"))
        store.refresh()
        assertEquals(BuyOutcome.PENDING, store.state.value.outcomes[Cosmetic.STAR_CHART])
        play.purchases = listOf(paid("star_chart"))
        store.refresh()
        assertEquals(setOf(Cosmetic.STAR_CHART), store.state.value.bought)
        assertNull(store.state.value.outcomes[Cosmetic.STAR_CHART])
        assertEquals(listOf("token-star_chart"), play.acknowledged)

        // Another one pending, then declined: Google Play no longer lists it.
        play.purchases = listOf(paid("star_chart", acknowledged = true), pending("lasso"))
        store.refresh()
        assertEquals(BuyOutcome.PENDING, store.state.value.outcomes[Cosmetic.LASSO])
        play.purchases = listOf(paid("star_chart", acknowledged = true))
        store.refresh()
        assertNull(store.state.value.outcomes[Cosmetic.LASSO])
        assertFalse(Cosmetic.LASSO in store.state.value.bought)
    }

    @Test
    fun `an item already owned on the account comes back instead of an error`() {
        val store = store().apply { refresh() }
        play.purchases = listOf(paid("neon_arcade", acknowledged = true))
        store.buy(activity, Cosmetic.NEON_ARCADE)
        play.closes(BillingResponseCode.ITEM_ALREADY_OWNED)
        assertEquals(setOf(Cosmetic.NEON_ARCADE), store.state.value.bought)
        assertNull(store.state.value.outcomes[Cosmetic.NEON_ARCADE])
    }

    @Test
    fun `Restore purchases names every item Google Play lists as paid, not one pending`() {
        play.purchases = listOf(paid("star_chart", acknowledged = true), paid("neon_arcade"), pending("lasso"))
        val store = store(Memory())
        val restored = runBlocking { store.restore() }
        assertEquals(Restored.Items(setOf(Cosmetic.STAR_CHART, Cosmetic.NEON_ARCADE)), restored)
        assertEquals(setOf(Cosmetic.STAR_CHART, Cosmetic.NEON_ARCADE), store.state.value.bought)
        assertEquals("the prices come with it", Selling.YES, store.state.value.selling)

        // Asked again, with everything already back: still named, not "no purchases".
        assertEquals(restored, runBlocking { store.restore() })
    }

    @Test
    fun `Restore purchases says when the account has nothing to restore`() {
        play.purchases = listOf(pending("lasso"))
        assertEquals(Restored.NoPurchases, runBlocking { store().restore() })
    }

    @Test
    fun `Restore purchases says when Google Play can't be reached, and keeps what was known`() {
        cache.saved = setOf(Cosmetic.LASSO)
        play.setup = BillingResponseCode.SERVICE_UNAVAILABLE
        val offline = store()
        assertEquals("no connection", Restored.NoAnswer, runBlocking { offline.restore() })
        assertEquals(setOf(Cosmetic.LASSO), offline.state.value.bought)

        play.setup = BillingResponseCode.OK
        play.purchasesCode = BillingResponseCode.NETWORK_ERROR
        val noList = store()
        assertEquals("connected, but no list of purchases", Restored.NoAnswer, runBlocking { noList.restore() })
        assertEquals(setOf(Cosmetic.LASSO), noList.state.value.bought)
    }

    @Test
    fun `Restore purchases stops waiting for a Google Play that doesn't answer, and takes its answer later`() {
        val hold = CompletableDeferred<Unit>()
        play.hold = hold
        play.purchases = listOf(paid("star_chart", acknowledged = true))
        val store = PlayStore(play, cache, CoroutineScope(Dispatchers.Unconfined), restoreWait = 50.milliseconds)
        assertEquals(Restored.NoAnswer, runBlocking { store.restore() })
        assertEquals(emptySet<Cosmetic>(), store.state.value.bought)

        hold.complete(Unit)
        assertEquals("the asking went on", setOf(Cosmetic.STAR_CHART), store.state.value.bought)
    }
}
