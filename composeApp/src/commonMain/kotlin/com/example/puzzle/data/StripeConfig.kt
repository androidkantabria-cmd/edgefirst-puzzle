package com.example.puzzle.data

/**
 * Stripe Payment Links configuration (no secret keys in the APK).
 * Create two Payment Links in https://dashboard.stripe.com/payment-links and paste their URLs here:
 * 1. PRO_PAYMENT_LINK: One-time payment for Museo Puzzle Pro (set redirect URL to: museopuzzle://pro-unlocked)
 * 2. COFFEE_PAYMENT_LINK: "Let customers choose what to pay" (or fixed 2 EUR) for "Invítame a un café".
 */
object StripeConfig {
    const val PRO_PAYMENT_LINK = "https://buy.stripe.com/test_00wcN6cjt0ar8To5yBfnO00"
    const val COFFEE_PAYMENT_LINK = "https://buy.stripe.com/test_fZu5kE0AL8GX6Lg8KNfnO01"
    const val DEEP_LINK_SCHEME = "museopuzzle"
    const val DEEP_LINK_PRO_HOST = "pro-unlocked"

    val isProLinkConfigured: Boolean get() = PRO_PAYMENT_LINK.startsWith("https://")
    val isCoffeeLinkConfigured: Boolean get() = COFFEE_PAYMENT_LINK.startsWith("https://")
}
