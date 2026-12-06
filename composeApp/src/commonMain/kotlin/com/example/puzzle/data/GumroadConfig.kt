package com.example.puzzle.data

/**
 * Gumroad configuration for Pro edition and "Invítame a un café".
 * Paste your Gumroad product URLs and the Product ID (for per-sale unique license keys).
 */
object GumroadConfig {
    const val PRO_URL = "https://kantabrian.gumroad.com/l/mcvtpl"
    const val COFFEE_URL = "https://kantabrian.gumroad.com/l/vroztx"
    const val PRODUCT_ID = "RD_Xx-NjZJWd5qpngtWTLg=="

    val isProConfigured: Boolean get() = PRO_URL.startsWith("https://")
    val isCoffeeConfigured: Boolean get() = COFFEE_URL.startsWith("https://")
}
