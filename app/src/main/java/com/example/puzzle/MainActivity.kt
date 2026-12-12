package com.example.puzzle

import android.content.Intent
import android.content.pm.ApplicationInfo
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
import androidx.compose.runtime.setValue
import com.example.puzzle.network.AndroidQrHost
import com.example.puzzle.network.AndroidUrlContext
import com.example.puzzle.storage.PlatformStorage
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import java.io.File

class MainActivity : ComponentActivity() {
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingAd = false
    private var pendingShowInterstitialUntilMs = 0L
    private var externalPairSignal by mutableIntStateOf(0)

    private val interstitialUnitId: String by lazy {
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlatformStorage.init(this)
        AndroidUrlContext.appContext = applicationContext
        AndroidQrHost.launchScanner = { onResult ->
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
        handleIncomingPairIntent(intent)
        runCatching { File(filesDir, "ad_status.txt").writeText("") }
        recordAdStatus("onCreate init MobileAds (unit=$interstitialUnitId)")
        MobileAds.initialize(this) { status ->
            recordAdStatus("MobileAds initialized: ${status.adapterStatusMap.keys}")
            loadInterstitialAd()
        }
        enableEdgeToEdge()
        val showInitialSplash = savedInstanceState == null && externalPairSignal == 0
        setContent {
            CompositionLocalProvider(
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
        if (isLoadingAd || interstitialAd != null) return
        isLoadingAd = true
        recordAdStatus("Loading interstitial $interstitialUnitId")
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this,
            interstitialUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.i("MuseoAds", "Interstitial loaded ($interstitialUnitId)")
                    recordAdStatus("onAdLoaded")
                    interstitialAd = ad
                    isLoadingAd = false
                    if (pendingShowInterstitialUntilMs > System.currentTimeMillis()) {
                        pendingShowInterstitialUntilMs = 0L
                        showInterstitialIfReady(waitIfLoading = false)
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w("MuseoAds", "Interstitial failed to load: ${error.code} ${error.message}")
                    recordAdStatus("onAdFailedToLoad code=${error.code} msg=${error.message}")
                    interstitialAd = null
                    isLoadingAd = false
                    Handler(Looper.getMainLooper()).postDelayed({ loadInterstitialAd() }, 3000L)
                }
            }
        )
    }

    private fun showInterstitialIfReady(waitIfLoading: Boolean = false) {
        if (isFinishing || isDestroyed) return
        val ad = interstitialAd
        if (ad == null) {
            Log.w("MuseoAds", "Interstitial not ready yet, reloading...")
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
