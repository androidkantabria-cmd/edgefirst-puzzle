package com.example.puzzle

import android.app.UiModeManager
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.puzzle.network.AndroidQrHost
import com.example.puzzle.network.AndroidUrlContext
import com.example.puzzle.storage.PlatformStorage
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import java.io.File

class MainActivity : ComponentActivity() {
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingAd = false
    private var adFailureStreak = 0
    private var pendingShowInterstitialUntilMs = 0L
    private var externalPairSignal by mutableIntStateOf(0)
    private var isFullscreen by mutableStateOf(false)
    private var isTvMode = false
    private var hasPlayServices = false

    private val interstitialUnitId: String
        get() {
            val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            return if (isDebuggable) {
                "ca-app-pub-3940256099942544/1033173712"
            } else {
                "ca-app-pub-3288877800415312/4240113314"
            }
        }

    private fun recordAdStatus(msg: String) {
        runCatching {
            File(filesDir, "ad_status.txt").appendText("${System.currentTimeMillis()}: $msg\n")
        }
    }

    private fun handleIncomingPairIntent(intent: Intent?) {
        val dataStr = intent?.dataString ?: return
        if (dataStr.contains("pair", ignoreCase = true) || dataStr.contains("code=", ignoreCase = true)) {
            AndroidQrHost.pendingPairUriOrCode = dataStr
            externalPairSignal += 1
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingPairIntent(intent)
    }

    private fun applySystemBarsFullscreen(fullscreen: Boolean) {
        isFullscreen = fullscreen
        runCatching {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (fullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlatformStorage.init(this)
        AndroidUrlContext.appContext = applicationContext
        isTvMode = runCatching {
            val uiMode = getSystemService(UI_MODE_SERVICE) as? UiModeManager
            uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
                packageManager.hasSystemFeature("android.software.leanback")
        }.getOrDefault(false)
        hasPlayServices = runCatching {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS
        }.getOrDefault(false)
        AndroidQrHost.isTelevisionDevice = isTvMode
        AndroidQrHost.launchScanner = if (hasPlayServices && !isTvMode) {
            { onResult ->
                runCatching {
                    val options = GmsBarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .enableAutoZoom()
                        .build()
                    GmsBarcodeScanning.getClient(this, options)
                        .startScan()
                        .addOnSuccessListener { barcode -> onResult(barcode.rawValue) }
                        .addOnCanceledListener { onResult(null) }
                        .addOnFailureListener { onResult(null) }
                }.onFailure {
                    onResult(null)
                }
            }
        } else {
            null
        }
        handleIncomingPairIntent(intent)
        runCatching { File(filesDir, "ad_status.txt").writeText("") }
        if (hasPlayServices && !isTvMode) {
            val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            if (isDebuggable) {
                runCatching {
                    MobileAds.setRequestConfiguration(
                        RequestConfiguration.Builder()
                            .setTestDeviceIds(
                                listOf(
                                    AdRequest.DEVICE_ID_EMULATOR,
                                    "B9EA476441D71729FE9D9E98309DC7BA",
                                    "959780CA97598E4CB2278338A4B803E5"
                                )
                            )
                            .build()
                    )
                }
            }
            recordAdStatus("onCreate init MobileAds (unit=$interstitialUnitId)")
            runCatching {
                MobileAds.initialize(this) { status ->
                    recordAdStatus("MobileAds initialized: ${status.adapterStatusMap.keys}")
                    loadInterstitialAd()
                }
            }.onFailure {
                recordAdStatus("MobileAds skipped: ${it.message}")
            }
        } else {
            recordAdStatus("MobileAds skipped (hasPlayServices=$hasPlayServices isTvMode=$isTvMode)")
        }
        enableEdgeToEdge()
        if (isTvMode) {
            applySystemBarsFullscreen(true)
        }
        val showInitialSplash = savedInstanceState == null && externalPairSignal == 0
        setContent {
            CompositionLocalProvider(
                LocalIsTvMode provides isTvMode,
                LocalFullscreenController provides FullscreenController(
                    isFullscreen = isFullscreen,
                    onToggle = { applySystemBarsFullscreen(!isFullscreen) }
                ),
                LocalShowInterstitialAd provides { showInterstitialIfReady(waitIfLoading = false) },
                LocalShowQrInterstitialAd provides { showInterstitialIfReady(waitIfLoading = true) }
            ) {
                PuzzleApp(
                    externalPairSignal = externalPairSignal,
                    showSplash = showInitialSplash
                )
            }
        }
    }

    private fun loadInterstitialAd() {
        if (!hasPlayServices || isTvMode || isLoadingAd || interstitialAd != null) return
        isLoadingAd = true
        recordAdStatus("Loading interstitial $interstitialUnitId")
        val adRequest = AdRequest.Builder().build()
        runCatching {
            InterstitialAd.load(
                this,
                interstitialUnitId,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        Log.i("MuseoAds", "Interstitial loaded ($interstitialUnitId)")
                        recordAdStatus("onAdLoaded")
                        adFailureStreak = 0
                        interstitialAd = ad
                        isLoadingAd = false
                        if (pendingShowInterstitialUntilMs > System.currentTimeMillis()) {
                            pendingShowInterstitialUntilMs = 0L
                            showInterstitialIfReady(waitIfLoading = false)
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w("MuseoAds", "Interstitial failed to load: ${error.code} ${error.message} ${error.responseInfo}")
                        recordAdStatus("onAdFailedToLoad code=${error.code} msg=${error.message} resp=${error.responseInfo?.responseId}")
                        interstitialAd = null
                        isLoadingAd = false
                        adFailureStreak++
                        if (adFailureStreak <= 5) {
                            val delayMs = (3000L shl (adFailureStreak - 1).coerceAtMost(4)).coerceAtMost(60_000L)
                            Handler(Looper.getMainLooper()).postDelayed({ loadInterstitialAd() }, delayMs)
                        }
                    }
                }
            )
        }.onFailure {
            isLoadingAd = false
            recordAdStatus("InterstitialAd.load threw: ${it.message}")
        }
    }

    private fun showInterstitialIfReady(waitIfLoading: Boolean = false) {
        if (!hasPlayServices || isTvMode || isFinishing || isDestroyed) return
        val ad = interstitialAd
        if (ad == null) {
            Log.w("MuseoAds", "Interstitial not ready yet, reloading...")
            adFailureStreak = 0
            if (waitIfLoading) {
                pendingShowInterstitialUntilMs = System.currentTimeMillis() + 12_000L
                recordAdStatus("showInterstitialIfReady -> ad==null (queued 12s)")
            } else {
                recordAdStatus("showInterstitialIfReady -> ad==null")
            }
            loadInterstitialAd()
            return
        }
        pendingShowInterstitialUntilMs = 0L
        Log.i("MuseoAds", "Showing interstitial ad")
        recordAdStatus("showInterstitialIfReady -> ad.show()")
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                recordAdStatus("onAdShowedFullScreenContent -> preloading next")
                interstitialAd = null
                loadInterstitialAd()
            }

            override fun onAdDismissedFullScreenContent() {
                recordAdStatus("onAdDismissedFullScreenContent")
                interstitialAd = null
                loadInterstitialAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                recordAdStatus("onAdFailedToShow code=${adError.code} msg=${adError.message}")
                interstitialAd = null
                loadInterstitialAd()
            }
        }
        ad.show(this)
    }
}
