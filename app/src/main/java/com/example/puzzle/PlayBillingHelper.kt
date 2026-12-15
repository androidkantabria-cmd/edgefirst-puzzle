package com.example.puzzle

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

class PlayBillingHelper(
    private val activity: Activity,
    private val hasPlayServices: Boolean,
    private val onProUnlocked: () -> Unit
) : PurchasesUpdatedListener {

    companion object {
        const val PRO_PRODUCT_ID = "edgefirst_pro"
        private const val TAG = "PlayBilling"
    }

    var priceLabel by mutableStateOf<String?>(null)
        private set
    var isBillingReady by mutableStateOf(false)
        private set
    var statusMessage by mutableStateOf<String?>(null)
        private set

    private var productDetails: ProductDetails? = null
    private var billingClient: BillingClient? = null

    fun initialize() {
        if (!hasPlayServices || billingClient != null) return
        val client = BillingClient.newBuilder(activity)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()
        billingClient = client
        connectAndQuery()
    }

    fun destroy() {
        runCatching { billingClient?.endConnection() }
        billingClient = null
    }

    private fun connectAndQuery(onReady: (() -> Unit)? = null) {
        val client = billingClient ?: return
        if (client.isReady) {
            isBillingReady = true
            queryProductDetails(onReady)
            restorePurchases(silent = true)
            return
        }
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                activity.runOnUiThread {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        isBillingReady = true
                        queryProductDetails(onReady)
                        restorePurchases(silent = true)
                    } else {
                        isBillingReady = false
                        Log.w(TAG, "Billing setup failed: ${result.responseCode} ${result.debugMessage}")
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                activity.runOnUiThread { isBillingReady = false }
            }
        })
    }

    private fun queryProductDetails(onReady: (() -> Unit)? = null) {
        val client = billingClient ?: return
        if (!client.isReady) return
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRO_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()
        client.queryProductDetailsAsync(params) { result, queryResult ->
            val detailsList = queryResult.productDetailsList
            activity.runOnUiThread {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    val found = detailsList.firstOrNull { it.productId == PRO_PRODUCT_ID }
                    productDetails = found
                    priceLabel = found?.oneTimePurchaseOfferDetails?.formattedPrice
                    onReady?.invoke()
                } else {
                    Log.w(TAG, "queryProductDetails failed: ${result.responseCode} ${result.debugMessage}")
                }
            }
        }
    }

    fun buyPro() {
        if (!hasPlayServices) {
            statusMessage = "Google Play Services no disponible en este dispositivo."
            openPlayStoreFallback()
            return
        }
        val client = billingClient
        if (client == null) {
            initialize()
        }
        val activeClient = billingClient ?: return
        val details = productDetails
        if (activeClient.isReady && details != null) {
            statusMessage = null
            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(details)
                            .build()
                    )
                )
                .build()
            val launchResult = activeClient.launchBillingFlow(activity, flowParams)
            if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                statusMessage = "Google Play Billing: ${launchResult.debugMessage.ifBlank { "error ${launchResult.responseCode}" }}"
            }
            return
        }

        statusMessage = "Conectando con Google Play Store..."
        connectAndQuery {
            val loaded = productDetails
            if (loaded != null) {
                buyPro()
            } else {
                statusMessage = "Conectado a Google Play Billing. Activa el producto '$PRO_PRODUCT_ID' en Google Play Console para completar compras."
            }
        }
    }

    fun restorePurchases(silent: Boolean = false) {
        val client = billingClient
        if (client == null || !client.isReady) {
            if (!silent) {
                statusMessage = "Conectando con Google Play para restaurar compra..."
                connectAndQuery { restorePurchases(silent = false) }
            }
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryPurchasesAsync(params) { result, purchases ->
            activity.runOnUiThread {
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    if (!silent) {
                        statusMessage = "No se pudo consultar Google Play (${result.responseCode})."
                    }
                    return@runOnUiThread
                }
                val owned = purchases.firstOrNull { p ->
                    p.products.contains(PRO_PRODUCT_ID) && p.purchaseState == Purchase.PurchaseState.PURCHASED
                }
                if (owned != null) {
                    acknowledgeIfNeeded(owned)
                    statusMessage = "Compra Pro restaurada desde Google Play."
                    onProUnlocked()
                } else if (!silent) {
                    statusMessage = "No hay compras Pro previas asociadas a tu cuenta de Google Play."
                }
            }
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        activity.runOnUiThread {
            when (result.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    val proPurchase = purchases?.firstOrNull {
                        it.products.contains(PRO_PRODUCT_ID) && it.purchaseState == Purchase.PurchaseState.PURCHASED
                    }
                    if (proPurchase != null) {
                        acknowledgeIfNeeded(proPurchase)
                        statusMessage = "¡EdgeFirst Puzzle Pro activado en Google Play!"
                        onProUnlocked()
                    }
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    statusMessage = "Compra cancelada en Google Play."
                }
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    restorePurchases(silent = false)
                }
                else -> {
                    statusMessage = "Google Play (${result.responseCode}): ${result.debugMessage}".trim()
                }
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val client = billingClient ?: return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.acknowledgePurchase(params) { ackResult ->
            Log.i(TAG, "Acknowledge purchase: ${ackResult.responseCode}")
        }
    }

    private fun openPlayStoreFallback() {
        val pkg = activity.packageName
        runCatching {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")))
        }.onFailure {
            runCatching {
                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")))
            }
        }
    }
}
