package com.funpixelnest.slots.data

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import java.lang.ref.WeakReference

/** Coin-pack purchases (Google Play Billing in the app, an instant stand-in in screenshot tests). */
interface Billing {
    /**
     * Starts a purchase of [productId]. [onPurchased] runs on the main thread once Google Play
     * confirms it; the caller grants the coins there. Cancelled or failed purchases never call it.
     */
    fun buy(productId: String, onPurchased: () -> Unit)

    /** Localised price from Google Play ("₹89.00"), or null until the store has answered. */
    fun price(productId: String): String? = null
}

/** Grants immediately; used where Google Play is not available (Robolectric screenshot tests). */
class PlaceholderBilling : Billing {
    override fun buy(productId: String, onPurchased: () -> Unit) = onPurchased()
}

/** Every one-time product sold in the app (all consumable). Create them with these ids in Play Console. */
object Products {
    val COIN_PACKS = listOf("coins_1", "coins_2", "coins_3", "coins_4", "coins_5", "coins_6")
    const val WELCOME_OFFER = "welcome_offer"
    const val PIGGY_BANK = "piggy_bank"
    val ALL = COIN_PACKS + WELCOME_OFFER + PIGGY_BANK
}

private const val TAG = "SlotsBilling"

/**
 * Google Play Billing for consumable coin products.
 *
 * A purchase is granted once: through the [buy] callback while the store screen is waiting, or
 * through [onUnclaimed] for purchases that completed while the app was closed or the screen was
 * gone. The purchase is consumed only after the coins were granted, so a crash in between makes
 * Google Play hand it back on the next start instead of losing it.
 */
class PlayBilling(
    context: Context,
    /** Grants a purchase nobody is waiting for (e.g. completed after the app was killed). */
    private val onUnclaimed: (productId: String) -> Unit,
) : Billing, PurchasesUpdatedListener {
    private val main = Handler(Looper.getMainLooper())
    private val client = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()
    private val details = HashMap<String, ProductDetails>()
    private val prices = mutableStateMapOf<String, String>()
    private val waiting = HashMap<String, () -> Unit>()
    private val handled = HashSet<String>() // purchase tokens already granted this run
    private var activity = WeakReference<Activity>(null)
    private var retryMs = 1_000L

    fun attach(activity: Activity) {
        this.activity = WeakReference(activity)
        connect()
    }

    private fun connect() {
        if (client.isReady || client.connectionState == BillingClient.ConnectionState.CONNECTING) return
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    Log.w(TAG, "setup failed: ${result.debugMessage}")
                    return
                }
                retryMs = 1_000L
                loadProducts()
                recoverPurchases()
            }

            override fun onBillingServiceDisconnected() {
                main.postDelayed({ connect() }, retryMs)
                retryMs = (retryMs * 2).coerceAtMost(60_000L)
            }
        })
    }

    private fun loadProducts() {
        val list = Products.ALL.map {
            QueryProductDetailsParams.Product.newBuilder().setProductId(it).setProductType(BillingClient.ProductType.INAPP).build()
        }
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(list).build()) { result, found ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "product query failed: ${result.debugMessage}")
                return@queryProductDetailsAsync
            }
            main.post {
                found.forEach { d ->
                    details[d.productId] = d
                    d.oneTimePurchaseOfferDetails?.formattedPrice?.let { prices[d.productId] = it }
                }
            }
        }
    }

    /** Purchases bought earlier but never consumed (app closed mid-purchase, slow payments). */
    private fun recoverPurchases() {
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) main.post { purchases.forEach(::process) }
        }
    }

    override fun price(productId: String): String? = prices[productId]

    override fun buy(productId: String, onPurchased: () -> Unit) {
        val act = activity.get()
        val d = details[productId]
        if (act == null || d == null || !client.isReady) {
            Log.w(TAG, "store not ready for $productId")
            act?.let { android.widget.Toast.makeText(it, "Store is not available right now. Please try again.", android.widget.Toast.LENGTH_SHORT).show() }
            connect()
            return
        }
        waiting[productId] = onPurchased
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).build()))
            .build()
        val r = client.launchBillingFlow(act, params)
        if (r.responseCode != BillingClient.BillingResponseCode.OK) {
            waiting.remove(productId)
            Log.w(TAG, "launch failed: ${r.debugMessage}")
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        main.post {
            when (result.responseCode) {
                BillingClient.BillingResponseCode.OK -> purchases?.forEach(::process)
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> recoverPurchases()
                else -> purchases.orEmpty().flatMap { it.products }.forEach { waiting.remove(it) } // cancelled / failed
            }
        }
    }

    /** Grants a completed purchase (once) and then consumes it so it can be bought again. */
    private fun process(p: Purchase) {
        if (p.purchaseState != Purchase.PurchaseState.PURCHASED) return // pending: granted when it completes
        if (!handled.add(p.purchaseToken)) return
        p.products.forEach { id ->
            val cb = waiting.remove(id)
            if (cb != null) cb() else onUnclaimed(id)
        }
        client.consumeAsync(ConsumeParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) { r, _ ->
            if (r.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "consume failed: ${r.debugMessage}")
                // keep it acknowledged at least, so Google Play does not refund it after 3 days
                if (!p.isAcknowledged) client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) { }
            }
        }
    }
}

/** Web pages linked from the app (hosted on the FunPixelNest website). */
object Links {
    const val PRIVACY = "https://www.funpixelnest.com/funpixel-slots/privacy-policy.html"
    const val TERMS = "https://www.funpixelnest.com/funpixel-slots/terms.html"
}

/** Full-screen sheets that any screen can open. */
enum class Overlay { Store, Piggy, Profile }
