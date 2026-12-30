@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.puzzle

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event

private fun jsIsBrowserFullscreen(): Boolean =
    js("Boolean(document.fullscreenElement || document.webkitFullscreenElement)")

private fun jsRequestBrowserFullscreen(): Unit =
    js("(document.documentElement.requestFullscreen ? document.documentElement.requestFullscreen() : document.documentElement.webkitRequestFullscreen?.())?.catch?.(() => {})")

private fun jsExitBrowserFullscreen(): Unit =
    js("(document.exitFullscreen ? document.exitFullscreen() : document.webkitExitFullscreen?.())?.catch?.(() => {})")

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val body = document.body ?: return
    ComposeViewport(body) {
        var isFullscreen by remember { mutableStateOf(runCatching { jsIsBrowserFullscreen() }.getOrDefault(false)) }
        var externalProSignal by remember { mutableIntStateOf(0) }
        var externalRevokeProSignal by remember { mutableIntStateOf(0) }

        val stripeBilling = remember {
            WebStripeBillingController(
                onProUnlocked = { externalProSignal += 1 },
                onProRevoked = { externalRevokeProSignal += 1 }
            )
        }

        LaunchedEffect(Unit) {
            stripeBilling.initialize()
        }

        DisposableEffect(Unit) {
            val listener: (Event) -> Unit = {
                isFullscreen = runCatching { jsIsBrowserFullscreen() }.getOrDefault(false)
            }
            document.addEventListener("fullscreenchange", listener)
            document.addEventListener("webkitfullscreenchange", listener)
            onDispose {
                document.removeEventListener("fullscreenchange", listener)
                document.removeEventListener("webkitfullscreenchange", listener)
                stripeBilling.destroy()
            }
        }

        val toggleFullscreen = {
            if (isFullscreen) {
                runCatching { jsExitBrowserFullscreen() }
            } else {
                runCatching { jsRequestBrowserFullscreen() }
            }
            Unit
        }

        val isHiddenProRoute = runCatching {
            window.location.pathname.contains("/wp84m", ignoreCase = true)
        }.getOrDefault(false)

        CompositionLocalProvider(
            LocalFullscreenController provides FullscreenController(
                isFullscreen = isFullscreen,
                onToggle = toggleFullscreen
            ),
            LocalProStoreController provides ProStoreController(
                priceLabel = stripeBilling.priceLabel,
                isBillingReady = stripeBilling.isBillingReady,
                statusMessage = stripeBilling.statusMessage,
                onBuyPro = { stripeBilling.buyPro() },
                onRestorePro = { stripeBilling.restoreOrVerify() },
                providerName = "Stripe",
                isBusy = stripeBilling.isBusy,
                isStatusError = stripeBilling.isError,
                supportsLicenseKeyEntry = true,
                hasPendingCheckout = stripeBilling.pendingSessionId != null,
                activeLicenseKey = stripeBilling.activeLicenseKey,
                activeEmailMasked = stripeBilling.activeEmailMasked,
                onActivateWithKeyOrEmail = { input -> stripeBilling.activateWithKeyOrEmail(input) },
                onCheckPendingPayment = { stripeBilling.checkPendingPaymentNow() }
            )
        ) {
            PuzzleApp(
                externalProSignal = externalProSignal,
                externalRevokeProSignal = externalRevokeProSignal,
                sessionProOverride = isHiddenProRoute
            )
        }
    }
}
