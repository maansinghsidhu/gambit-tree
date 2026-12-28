package com.northfield.gambittree.data.billing

import android.app.Activity
import android.content.Context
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
import com.northfield.gambittree.data.local.UserPreferencesRepository
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

data class BillingPlanOffer(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

data class BillingState(
    val isBillingAvailable: Boolean = false,
    val hasStoreEntitlement: Boolean = false,
    val isDebugPreviewActive: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val activeProductId: String? = null,
    val formattedPrices: Map<String, String> = emptyMap(),
    val statusMessage: String? = null,
) {
    val isPro: Boolean get() = hasStoreEntitlement || isDebugPreviewActive
}

class PlayBillingManager(
    context: Context,
    private val prefsRepo: UserPreferencesRepository,
) : PurchasesUpdatedListener {

    companion object {
        const val PRODUCT_MONTHLY = "gambittree_pro_monthly"
        const val PRODUCT_YEARLY = "gambittree_pro_yearly"
        const val PRODUCT_LIFETIME = "gambittree_pro_lifetime"

        val catalog = listOf(
            BillingPlanOffer(
                productId = PRODUCT_YEARLY,
                title = "Annual Pro",
                fallbackPrice = "$39.99 / yr",
                isSubscription = true,
                isBestValue = true,
            ),
            BillingPlanOffer(
                productId = PRODUCT_MONTHLY,
                title = "Monthly Pro",
                fallbackPrice = "$5.99 / mo",
                isSubscription = true,
            ),
            BillingPlanOffer(
                productId = PRODUCT_LIFETIME,
                title = "Lifetime Unlock",
                fallbackPrice = "$59.99",
                isSubscription = false,
            ),
        )
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val internalState = MutableStateFlow(BillingState())
    private val productDetailsMap = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())

    val billingState: StateFlow<BillingState> = combine(
        internalState,
        prefsRepo.preferencesFlow,
    ) { state, prefs ->
        state.copy(isDebugPreviewActive = prefs.debugProPreview)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = BillingState(),
    )

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            scope.launch { refreshAll() }
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ready = result.responseCode == BillingClient.BillingResponseCode.OK
                        internalState.value = internalState.value.copy(isBillingAvailable = ready)
                        if (ready) {
                            scope.launch { refreshAll() }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        internalState.value = internalState.value.copy(isBillingAvailable = false)
                    }
                },
            )
        }
    }

    fun onResumeReconcile() {
        scope.launch {
            if (billingClient.isReady) {
                reconcilePurchases()
            } else {
                startConnection()
            }
        }
    }

    fun restorePurchases() {
        scope.launch {
            if (!billingClient.isReady) {
                internalState.value = internalState.value.copy(
                    statusMessage = "Play Store unavailable offline. Check connection and retry.",
                )
                return@launch
            }
            reconcilePurchases()
            val hasPro = internalState.value.hasStoreEntitlement
            internalState.value = internalState.value.copy(
                statusMessage = if (hasPro) {
                    "Pro entitlement restored."
                } else {
                    "No active Play Store purchase found."
                },
            )
        }
    }

    fun setDebugPreview(enabled: Boolean) {
        scope.launch {
            prefsRepo.setDebugProPreview(enabled)
        }
    }

    fun clearStatusMessage() {
        internalState.value = internalState.value.copy(statusMessage = null)
    }

    fun shutdown() {
        runCatching { billingClient.endConnection() }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap.value[productId]
        if (!billingClient.isReady || details == null) {
            internalState.value = internalState.value.copy(
                statusMessage = "Google Play Billing unavailable here. Use Pro Preview in Settings for testing.",
            )
            return
        }
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken == null) {
                internalState.value = internalState.value.copy(
                    statusMessage = "Subscription offer unavailable right now.",
                )
                return
            }
            paramsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch {
                    handlePurchases(purchases.orEmpty())
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                internalState.value = internalState.value.copy(statusMessage = "Purchase canceled.")
            }
            else -> {
                internalState.value = internalState.value.copy(
                    statusMessage = result.debugMessage.ifBlank { "Billing error (${result.responseCode})." },
                )
            }
        }
    }

    private suspend fun refreshAll() {
        queryCatalog()
        reconcilePurchases()
    }

    private suspend fun queryCatalog() {
        val subs = queryProductDetailsByType(
            listOf(PRODUCT_MONTHLY, PRODUCT_YEARLY),
            BillingClient.ProductType.SUBS,
        )
        val inapp = queryProductDetailsByType(
            listOf(PRODUCT_LIFETIME),
            BillingClient.ProductType.INAPP,
        )
        val all = subs + inapp
        productDetailsMap.value = all.associateBy { it.productId }
        val prices = mutableMapOf<String, String>()
        for (item in all) {
            val price = if (item.productType == BillingClient.ProductType.SUBS) {
                item.subscriptionOfferDetails?.firstOrNull()
                    ?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice
            } else {
                item.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (!price.isNullOrBlank()) {
                prices[item.productId] = price
            }
        }
        internalState.value = internalState.value.copy(formattedPrices = prices)
    }

    private suspend fun reconcilePurchases() {
        val subsPurchases = queryPurchasesByType(BillingClient.ProductType.SUBS)
        val inappPurchases = queryPurchasesByType(BillingClient.ProductType.INAPP)
        handlePurchases(subsPurchases + inappPurchases)
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        var hasEntitled = false
        var hasPending = false
        var activeProduct: String? = null
        val proIds = setOf(PRODUCT_MONTHLY, PRODUCT_YEARLY, PRODUCT_LIFETIME)

        for (purchase in purchases) {
            val matched = purchase.products.firstOrNull { it in proIds } ?: continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (!purchase.isAcknowledged) {
                        acknowledge(purchase.purchaseToken)
                    }
                    hasEntitled = true
                    activeProduct = matched
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
                else -> Unit
            }
        }

        internalState.value = internalState.value.copy(
            hasStoreEntitlement = hasEntitled,
            hasPendingPurchase = hasPending,
            activeProductId = activeProduct,
        )
    }

    private suspend fun queryProductDetailsByType(
        ids: List<String>,
        productType: String,
    ): List<ProductDetails> = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine { cont ->
            val products = ids.map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(productType)
                    .build()
            }
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build()
            billingClient.queryProductDetailsAsync(params) { result, queryResult ->
                if (cont.isActive) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        cont.resume(queryResult.productDetailsList)
                    } else {
                        cont.resume(emptyList())
                    }
                }
            }
        }
    }

    private suspend fun queryPurchasesByType(productType: String): List<Purchase> =
        withContext(Dispatchers.IO) {
            suspendCancellableCoroutine { cont ->
                val params = QueryPurchasesParams.newBuilder()
                    .setProductType(productType)
                    .build()
                billingClient.queryPurchasesAsync(params) { result, purchases ->
                    if (cont.isActive) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            cont.resume(purchases)
                        } else {
                            cont.resume(emptyList())
                        }
                    }
                }
            }
        }

    private suspend fun acknowledge(token: String) {
        suspendCancellableCoroutine { cont ->
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(token)
                .build()
            billingClient.acknowledgePurchase(params) {
                if (cont.isActive) cont.resume(Unit)
            }
        }
    }
}
