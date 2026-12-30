package com.example.puzzle

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.puzzle.data.DesktopAdConfigRepository
import com.example.puzzle.data.DesktopRemoteAd
import com.example.puzzle.ui.DesktopGalleryAdBanner
import com.example.puzzle.ui.DesktopVisualAdModal
import javax.imageio.ImageIO

fun main() = application {
    val windowState = rememberWindowState(placement = WindowPlacement.Fullscreen)
    val appIcon = remember {
        Thread.currentThread().contextClassLoader
            .getResourceAsStream("app_icon.png")
            ?.use { ImageIO.read(it)?.toPainter() }
    }

    val toggleFullscreen = {
        windowState.placement = if (windowState.placement == WindowPlacement.Fullscreen) {
            WindowPlacement.Maximized
        } else {
            WindowPlacement.Fullscreen
        }
    }

    var externalProSignal by remember { mutableIntStateOf(0) }
    var externalRevokeProSignal by remember { mutableIntStateOf(0) }
    var externalOpenProSignal by remember { mutableIntStateOf(0) }
    var desktopAds by remember { mutableStateOf(DesktopAdConfigRepository.fallbackAds) }
    var activeRewardedModal by remember { mutableStateOf<Pair<DesktopRemoteAd, (Int) -> Unit>?>(null) }

    val stripeBilling = remember {
        DesktopStripeBillingController(
            onProUnlocked = { externalProSignal += 1 },
            onProRevoked = { externalRevokeProSignal += 1 }
        )
    }

    LaunchedEffect(Unit) {
        stripeBilling.initialize()
        desktopAds = DesktopAdConfigRepository.fetchDesktopAds()
    }

    DisposableEffect(stripeBilling) {
        onDispose { stripeBilling.destroy() }
    }

    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "EdgeFirst Puzzle",
        icon = appIcon,
        onKeyEvent = { event ->
            if (event.key == Key.F11 && event.type == KeyEventType.KeyDown) {
                toggleFullscreen()
                true
            } else {
                false
            }
        }
    ) {
        CompositionLocalProvider(
            LocalExitApp provides ::exitApplication,
            LocalFullscreenController provides FullscreenController(
                isFullscreen = windowState.placement == WindowPlacement.Fullscreen,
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
            ),
            LocalDesktopGalleryBanner provides { isPro, onOpenQr, onOpenPro, onGrantHints ->
                if (!isPro) {
                    DesktopGalleryAdBanner(
                        ads = desktopAds,
                        onOpenQr = onOpenQr,
                        onOpenPro = onOpenPro,
                        onWatchRewarded = { ad ->
                            activeRewardedModal = ad to onGrantHints
                        }
                    )
                }
            }
        ) {
            PuzzleApp(
                externalProSignal = externalProSignal,
                externalRevokeProSignal = externalRevokeProSignal,
                externalOpenProSignal = externalOpenProSignal
            )

            activeRewardedModal?.let { (ad, grantHints) ->
                DesktopVisualAdModal(
                    ad = ad,
                    isRewarded = true,
                    onOpenQr = {},
                    onOpenPro = { externalOpenProSignal += 1 },
                    onRewardGranted = grantHints,
                    onDismiss = { activeRewardedModal = null }
                )
            }
        }
    }
}
