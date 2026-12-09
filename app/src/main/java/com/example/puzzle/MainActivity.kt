package com.example.puzzle

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.example.puzzle.network.AndroidUrlContext
import com.example.puzzle.storage.PlatformStorage
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.io.File

class MainActivity : ComponentActivity() {
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingAd = false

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlatformStorage.init(this)
        AndroidUrlContext.appContext = applicationContext
        runCatching { File(filesDir, "ad_status.txt").writeText("") }
        recordAdStatus("onCreate init MobileAds (unit=$interstitialUnitId)")
        MobileAds.initialize(this) { status ->
            recordAdStatus("MobileAds initialized: ${status.adapterStatusMap.keys}")
            loadInterstitialAd()
        }
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(
                LocalShowInterstitialAd provides { showInterstitialIfReady() }
            ) {
                PuzzleApp()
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

    private fun showInterstitialIfReady() {
        val ad = interstitialAd
        if (ad == null) {
            Log.w("MuseoAds", "Interstitial not ready yet, reloading...")
            recordAdStatus("showInterstitialIfReady -> ad==null")
            loadInterstitialAd()
            return
        }
        Log.i("MuseoAds", "Showing interstitial ad")
        recordAdStatus("showInterstitialIfReady -> ad.show()")
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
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
