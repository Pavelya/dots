package io.github.pavelya.dots.shop

import android.app.Activity
import com.android.billingclient.api.BillingClient.BillingResponseCode
import dots.campaign.Cosmetic
import kotlinx.coroutines.CompletableDeferred

/**
 * A Google Play that answers at once with what the test sets, or, while [hold] is set, only once
 * the test completes it.
 */
internal class FakePlay : BillingGateway {
    var setup = BillingResponseCode.OK
    var country: String? = "PL"
    var pricesCode = BillingResponseCode.OK
    var prices = mapOf("star_chart" to "11,99 zł", "neon_arcade" to "11,99 zł", "lasso" to "3,99 zł")
    var purchasesCode = BillingResponseCode.OK
    var purchases = emptyList<PlayPurchase>()
    var launchCode = BillingResponseCode.OK
    val acknowledged = mutableListOf<String>()
    val launched = mutableListOf<String>()
    var hold: CompletableDeferred<Unit>? = null
    var connects = 0
    private var listener: (Int, List<PlayPurchase>) -> Unit = { _, _ -> }

    override fun listen(listener: (code: Int, purchases: List<PlayPurchase>) -> Unit) {
        this.listener = listener
    }

    override suspend fun connect(): Int {
        connects++
        hold?.await()
        return setup
    }

    override suspend fun country() = country
    override suspend fun prices(productIds: List<String>) = Answer(pricesCode, prices.filterKeys { it in productIds }.takeIf { pricesCode == BillingResponseCode.OK }.orEmpty())
    override suspend fun purchases() = Answer(purchasesCode, purchases)
    override suspend fun acknowledge(token: String): Int {
        acknowledged += token
        return BillingResponseCode.OK
    }

    override fun launch(activity: Activity, productId: String): Int {
        launched += productId
        return launchCode
    }

    /** Google Play's purchase screen closes with [code] and the [purchases] it brought. */
    fun closes(code: Int, purchases: List<PlayPurchase> = emptyList()) = listener(code, purchases)
}

/** The purchases kept on the phone. */
internal class Memory(var saved: Set<Cosmetic> = emptySet()) : PurchaseCache {
    override suspend fun read() = saved
    override suspend fun save(bought: Set<Cosmetic>) {
        saved = bought
    }
}

/** A purchase of [id] Google Play lists as paid. */
internal fun paid(id: String, acknowledged: Boolean = false) = PlayPurchase(listOf(id), paid = true, pending = false, token = "token-$id", acknowledged = acknowledged)

/** A purchase of [id] waiting for its payment. */
internal fun pending(id: String) = PlayPurchase(listOf(id), paid = false, pending = true, token = "token-$id", acknowledged = false)
