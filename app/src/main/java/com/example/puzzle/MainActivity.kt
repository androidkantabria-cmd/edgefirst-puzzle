package com.example.puzzle

import android.Manifest
import android.app.UiModeManager
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.findViewTreeSavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.puzzle.data.BugReportRepository
import com.example.puzzle.data.PlayHubHeartbeat
import com.example.puzzle.network.AndroidQrHost
import com.example.puzzle.network.AndroidUrlContext
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.PlatformStorage
import com.example.puzzle.ui.AgeCompliancePolicy
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingAd = false
    private var adFailureStreak = 0
    private var adFailureReportedThisSession = false
    private var pendingShowInterstitialUntilMs = 0L
    private var pendingAdWatchedCallback: (() -> Unit)? = null
    private var pendingAdUnavailableCallback: ((String) -> Unit)? = null
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private var pendingAdTimeoutRunnable: Runnable? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewardedAd = false
    private var rewardedFailureStreak = 0
    private var pendingShowRewardedUntilMs = 0L
    private var pendingRewardedWatchedCallback: (() -> Unit)? = null
    private var pendingRewardedUnavailableCallback: ((String) -> Unit)? = null
    private var pendingRewardedTimeoutRunnable: Runnable? = null
    private var externalPairSignal by mutableIntStateOf(0)
    private var externalProSignal by mutableIntStateOf(0)
    private var isFullscreen by mutableStateOf(false)
    private var isPrivacyOptionsRequired by mutableStateOf(false)
    private var isMobileAdsInitialized = false
    private var isMobileAdsReadyForBanner by mutableStateOf(false)
    private var currentAdsIsMinor: Boolean? = null
    private var consentSetupGeneration = 0
    private var isTvMode = false
    private var hasPlayServices = false
    private lateinit var playBilling: PlayBillingHelper
    private var pendingQrResultCallback: ((String?) -> Unit)? = null

    private val zxingQrLauncher = registerForActivityResult(ScanContract()) { result ->
        val cb = pendingQrResultCallback
        pendingQrResultCallback = null
        cb?.invoke(result.contents?.takeIf { it.isNotBlank() })
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchZxingQrScan()
        } else {
            val cb = pendingQrResultCallback
            pendingQrResultCallback = null
            cb?.invoke(null)
        }
    }

    companion object {
        private val TEST_DEVICE_IDS = listOf(
            AdRequest.DEVICE_ID_EMULATOR,
            "B9EA476441D71729FE9D9E98309DC7BA",
            "959780CA97598E4CB2278338A4B803E5"
        )
    }

    private val interstitialUnitId: String
        get() {
            val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            return if (isDebuggable) {
                "ca-app-pub-3940256099942544/1033173712"
            } else {
                "ca-app-pub-3288877800415312/4240113314"
            }
        }

    private val rewardedUnitId: String
        get() {
            val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            return if (isDebuggable) {
                "ca-app-pub-3940256099942544/5224354917"
            } else {
                BuildConfig.ADMOB_REWARDED_UNIT_ID
            }
        }

    private val bannerUnitId: String
        get() {
            val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            return if (isDebuggable) {
                "ca-app-pub-3940256099942544/9214589741"
            } else {
                BuildConfig.ADMOB_BANNER_UNIT_ID
            }
        }

    private fun recordAdStatus(msg: String) {
        runCatching {
            File(filesDir, "ad_status.txt").appendText("${System.currentTimeMillis()}: $msg\n")
        }
    }

    private fun appVersionInfo(): Pair<String, Int> = runCatching {
        val info = packageManager.getPackageInfo(packageName, 0)
        val verName = info.versionName ?: "1.0"
        val verCode = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt() else @Suppress("DEPRECATION") info.versionCode
        verName to verCode
    }.getOrDefault("1.0" to 1)

    private fun postBugJsonSync(payloadJson: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(BugReportRepository.ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connectTimeout = 8_000
                readTimeout = 10_000
            }
            conn.outputStream.use { it.write(payloadJson.toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Throwable) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun flushPendingCrashReport() {
        val crashFile = File(filesDir, "pending_crash.json")
        if (!crashFile.exists()) return
        Thread {
            runCatching {
                val payload = crashFile.readText()
                if (payload.isNotBlank() && postBugJsonSync(payload)) {
                    crashFile.delete()
                }
            }
        }.start()
    }

    private fun installCrashReporter() {
        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val (verName, verCode) = appVersionInfo()
                val payload = BugReportRepository.buildPayloadJson(
                    reportType = "auto_crash",
                    severity = "critical",
                    title = "${throwable.javaClass.simpleName}: ${(throwable.message ?: "Crash").take(110)}",
                    description = "Thread: ${thread.name}",
                    stacktrace = throwable.stackTraceToString(),
                    screen = "android_runtime",
                    deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                    osVersion = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
                    platform = if (isTvMode) "android_tv" else "android",
                    appVersion = verName,
                    versionCode = verCode
                )
                File(filesDir, "pending_crash.json").writeText(payload)
            }
            prevHandler?.uncaughtException(thread, throwable)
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM
            ) {
                val lp = window.attributes
                lp.layoutInDisplayCutoutMode = if (fullscreen) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    } else {
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                }
                window.attributes = lp
            }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (fullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.decorView.post {
                        val w = window.decorView.width
                        val h = window.decorView.height
                        if (w > 0 && h > 0) {
                            val edgePx = (28 * resources.displayMetrics.density).toInt()
                            val bandH = (200 * resources.displayMetrics.density).toInt().coerceAtMost(h)
                            val topY = ((h - bandH) / 2).coerceAtLeast(0)
                            window.decorView.systemGestureExclusionRects = listOf(
                                Rect(0, topY, edgePx, topY + bandH),
                                Rect((w - edgePx).coerceAtLeast(0), topY, w, topY + bandH)
                            )
                        }
                    }
                }
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.decorView.systemGestureExclusionRects = emptyList()
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && isFullscreen) {
            applySystemBarsFullscreen(true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AppIntegrityGuard.isAuthentic(this)) {
            Toast.makeText(
                this,
                "Please install official EdgeFirst Puzzle from Google Play.",
                Toast.LENGTH_LONG
            ).show()
            finishAffinity()
            return
        }
        PlatformStorage.init(this)
        AndroidUrlContext.appContext = applicationContext
        installCrashReporter()
        flushPendingCrashReport()
        isTvMode = runCatching {
            val uiMode = getSystemService(UI_MODE_SERVICE) as? UiModeManager
            uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
                packageManager.hasSystemFeature("android.software.leanback")
        }.getOrDefault(false)
        hasPlayServices = runCatching {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS
        }.getOrDefault(false)
        AndroidQrHost.isTelevisionDevice = isTvMode
        if (hasPlayServices && !isTvMode) {
            runCatching {
                val options = GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .enableAutoZoom()
                    .build()
                val scanner = GmsBarcodeScanning.getClient(this, options)
                val moduleInstall = ModuleInstall.getClient(this)
                moduleInstall.areModulesAvailable(scanner).addOnSuccessListener { resp ->
                    if (!resp.areModulesAvailable()) {
                        moduleInstall.installModules(ModuleInstallRequest.newBuilder().addApi(scanner).build())
                    }
                }
            }
        }
        AndroidQrHost.launchScanner = if (!isTvMode) {
            { onResult ->
                startQrScanWithFallback(onResult)
            }
        } else {
            null
        }
        handleIncomingPairIntent(intent)
        playBilling = PlayBillingHelper(
            activity = this,
            hasPlayServices = hasPlayServices && !BuildConfig.FORCE_PRO_EDITION,
            onProUnlocked = { externalProSignal += 1 }
        ).also { if (!BuildConfig.FORCE_PRO_EDITION) it.initialize() }
        runCatching { File(filesDir, "ad_status.txt").writeText("") }
        val initialBirthYear = GameSaveRepository.loadBirthYear()
        if (initialBirthYear != null) {
            configureAdsAndConsentForAge(
                birthYear = initialBirthYear,
                isMinor = AgeCompliancePolicy.isMinorOrUnknown(initialBirthYear)
            )
        } else {
            recordAdStatus("Waiting for Neutral Age Screen before AdMob/UMP init")
        }
        runCatching { enableEdgeToEdge() }
        if (isTvMode) {
            applySystemBarsFullscreen(true)
        }
        val showInitialSplash = savedInstanceState == null && externalPairSignal == 0
        setComposeContentSafely {
            CompositionLocalProvider(
                LocalIsTvMode provides isTvMode,
                LocalExitApp provides { finish() },
                LocalFullscreenController provides FullscreenController(
                    isFullscreen = isFullscreen,
                    onToggle = { applySystemBarsFullscreen(!isFullscreen) },
                    onSetFullscreen = { enabled -> applySystemBarsFullscreen(enabled) }
                ),
                LocalShowInterstitialAd provides { showInterstitialIfReady(waitIfLoading = false) },
                LocalShowQrInterstitialAd provides { showInterstitialIfReady(waitIfLoading = true) },
                LocalMobileAdUnlockLauncher provides MobileAdUnlockLauncher { onWatched, onUnavailable ->
                    showInterstitialIfReady(
                        waitIfLoading = true,
                        onWatched = onWatched,
                        onUnavailable = onUnavailable
                    )
                },
                LocalRewardedAdLauncher provides MobileAdUnlockLauncher { onWatched, onUnavailable ->
                    showRewardedOrFallback(
                        onWatched = onWatched,
                        onUnavailable = onUnavailable
                    )
                },
                LocalAndroidGalleryBanner provides if (!BuildConfig.FORCE_PRO_EDITION && hasPlayServices && !isTvMode && bannerUnitId.isNotBlank()) {
                    {
                        if (isMobileAdsReadyForBanner) {
                            AdaptiveGalleryBannerAd(
                                unitId = bannerUnitId,
                                ageMinorKey = currentAdsIsMinor ?: true
                            )
                        }
                    }
                } else {
                    null
                },
                LocalProStoreController provides ProStoreController(
                    priceLabel = playBilling.priceLabel,
                    isBillingReady = playBilling.isBillingReady,
                    statusMessage = playBilling.statusMessage,
                    onBuyPro = { playBilling.buyPro() },
                    onRestorePro = { playBilling.restorePurchases(silent = false) }
                )
            ) {
                PuzzleApp(
                    externalProSignal = externalProSignal,
                    externalPairSignal = externalPairSignal,
                    showSplash = showInitialSplash,
                    sessionProOverride = BuildConfig.FORCE_PRO_EDITION,
                    isPrivacyOptionsRequired = isPrivacyOptionsRequired,
                    onAgeProfileUpdated = { birthYear, isMinor ->
                        configureAdsAndConsentForAge(birthYear = birthYear, isMinor = isMinor)
                    },
                    onOpenPrivacyOptions = { showPrivacyOptionsForm() }
                )
            }
        }
    }

    /**
     * Guards against a Samsung / Android 15 OEM crash where ComponentActivity.setContent()
     * throws NullPointerException on window.decorView.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
     * when the decor content container has not been populated yet.
     */
    private fun setComposeContentSafely(content: @Composable () -> Unit) {
        val existingContentRoot = runCatching {
            window?.decorView?.findViewById<ViewGroup>(android.R.id.content)
        }.getOrNull()
        if (existingContentRoot != null) {
            setContent(content = content)
            return
        }
        val decorView = window?.decorView
        if (decorView != null) {
            if (decorView.findViewTreeLifecycleOwner() == null) {
                decorView.setViewTreeLifecycleOwner(this)
            }
            if (decorView.findViewTreeViewModelStoreOwner() == null) {
                decorView.setViewTreeViewModelStoreOwner(this)
            }
            if (decorView.findViewTreeSavedStateRegistryOwner() == null) {
                decorView.setViewTreeSavedStateRegistryOwner(this)
            }
        }
        val composeView = ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setContent(content)
        }
        setContentView(
            composeView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun applyAdMobRequestConfiguration(isMinor: Boolean) {
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        runCatching {
            val builder = RequestConfiguration.Builder()
                .setAgeRestrictedTreatment(
                    if (isMinor) {
                        AgeRestrictedTreatment.CHILD
                    } else {
                        AgeRestrictedTreatment.UNSPECIFIED
                    }
                )
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            if (isDebuggable) {
                builder.setTestDeviceIds(TEST_DEVICE_IDS)
            }
            MobileAds.setRequestConfiguration(builder.build())
        }
    }

    private fun initializeMobileAdsIfNeeded() {
        if (isFinishing || isDestroyed || BuildConfig.FORCE_PRO_EDITION || !hasPlayServices || isTvMode) return
        if (isMobileAdsInitialized) {
            isMobileAdsReadyForBanner = true
            loadInterstitialAd()
            loadRewardedAd()
            return
        }
        isMobileAdsInitialized = true
        recordAdStatus("Initializing MobileAds (unit=$interstitialUnitId, minor=$currentAdsIsMinor)")
        runCatching {
            MobileAds.initialize(this) { status ->
                if (isFinishing || isDestroyed) return@initialize
                isMobileAdsReadyForBanner = true
                recordAdStatus("MobileAds initialized: ${status.adapterStatusMap.keys}")
                loadInterstitialAd()
                loadRewardedAd()
            }
        }.onFailure {
            isMobileAdsInitialized = false
            isMobileAdsReadyForBanner = false
            recordAdStatus("MobileAds skipped: ${it.message}")
        }
    }

    private fun configureAdsAndConsentForAge(birthYear: Int, isMinor: Boolean) {
        if (BuildConfig.FORCE_PRO_EDITION || !hasPlayServices || isTvMode || isFinishing || isDestroyed) {
            recordAdStatus("MobileAds/UMP skipped (hasPlayServices=$hasPlayServices isTvMode=$isTvMode)")
            return
        }
        if (currentAdsIsMinor != null && currentAdsIsMinor != isMinor) {
            interstitialAd = null
            rewardedAd = null
            clearPendingAdWait()
            adFailureStreak = 0
            rewardedFailureStreak = 0
        }
        currentAdsIsMinor = isMinor
        applyAdMobRequestConfiguration(isMinor)
        val generation = ++consentSetupGeneration

        if (isMinor) {
            isPrivacyOptionsRequired = false
            recordAdStatus("Minor-safe mode (<16, year=$birthYear): TFCD=TRUE, TFUA=TRUE, MAX_RATING=G")
            initializeMobileAdsIfNeeded()
            return
        }

        val consentInfo = UserMessagingPlatform.getConsentInformation(this)
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()
        recordAdStatus("Adult (16+, year=$birthYear): requesting UMP consent info update")
        consentInfo.requestConsentInfoUpdate(
            this,
            params,
            {
                if (isFinishing || isDestroyed || generation != consentSetupGeneration) return@requestConsentInfoUpdate
                isPrivacyOptionsRequired =
                    consentInfo.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) { formError ->
                    if (isFinishing || isDestroyed || generation != consentSetupGeneration) return@loadAndShowConsentFormIfRequired
                    if (formError != null) {
                        recordAdStatus("UMP form note (${formError.errorCode}): ${formError.message}")
                    }
                    isPrivacyOptionsRequired =
                        consentInfo.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    if (consentInfo.canRequestAds()) {
                        initializeMobileAdsIfNeeded()
                    } else {
                        recordAdStatus("UMP canRequestAds=false after consent form")
                    }
                }
            },
            { requestError ->
                if (isFinishing || isDestroyed || generation != consentSetupGeneration) return@requestConsentInfoUpdate
                recordAdStatus("UMP update error (${requestError.errorCode}): ${requestError.message}")
                if (consentInfo.canRequestAds()) {
                    initializeMobileAdsIfNeeded()
                }
            }
        )
        if (consentInfo.canRequestAds()) {
            initializeMobileAdsIfNeeded()
        }
    }

    private fun showPrivacyOptionsForm() {
        if (isFinishing || isDestroyed || currentAdsIsMinor != false) return
        UserMessagingPlatform.showPrivacyOptionsForm(this) { formError ->
            if (isFinishing || isDestroyed) return@showPrivacyOptionsForm
            if (formError != null) {
                recordAdStatus("UMP privacy options note (${formError.errorCode}): ${formError.message}")
            }
            val consentInfo = UserMessagingPlatform.getConsentInformation(this)
            isPrivacyOptionsRequired =
                consentInfo.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
            if (consentInfo.canRequestAds()) {
                initializeMobileAdsIfNeeded()
            }
        }
    }

    private fun startQrScanWithFallback(onResult: (String?) -> Unit) {
        if (isFinishing || isDestroyed || isTvMode) {
            onResult(null)
            return
        }
        if (!hasPlayServices) {
            ensureCameraAndLaunchZxing(onResult)
            return
        }
        runCatching {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .enableAutoZoom()
                .build()
            val scanner = GmsBarcodeScanning.getClient(this, options)
            val moduleInstall = ModuleInstall.getClient(this)
            moduleInstall.areModulesAvailable(scanner)
                .addOnSuccessListener { resp ->
                    if (isFinishing || isDestroyed) return@addOnSuccessListener
                    if (resp.areModulesAvailable()) {
                        scanner.startScan()
                            .addOnSuccessListener { barcode -> onResult(barcode.rawValue) }
                            .addOnCanceledListener { onResult(null) }
                            .addOnFailureListener {
                                ensureCameraAndLaunchZxing(onResult)
                            }
                    } else {
                        runCatching {
                            moduleInstall.installModules(ModuleInstallRequest.newBuilder().addApi(scanner).build())
                        }
                        ensureCameraAndLaunchZxing(onResult)
                    }
                }
                .addOnFailureListener {
                    ensureCameraAndLaunchZxing(onResult)
                }
        }.onFailure {
            ensureCameraAndLaunchZxing(onResult)
        }
    }

    private fun ensureCameraAndLaunchZxing(onResult: (String?) -> Unit) {
        if (isFinishing || isDestroyed) {
            onResult(null)
            return
        }
        pendingQrResultCallback = onResult
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchZxingQrScan()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchZxingQrScan() {
        runCatching {
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                setPrompt("Apunta al código QR del PC")
                setBeepEnabled(false)
                setOrientationLocked(false)
            }
            zxingQrLauncher.launch(options)
        }.onFailure {
            val cb = pendingQrResultCallback
            pendingQrResultCallback = null
            cb?.invoke(null)
        }
    }

    override fun onStart() {
        super.onStart()
        PlayHubHeartbeat.start(this)
    }

    override fun onStop() {
        PlayHubHeartbeat.stop(this)
        super.onStop()
    }

    override fun onDestroy() {
        pendingQrResultCallback = null
        clearPendingAdWait()
        mainHandler.removeCallbacksAndMessages(null)
        if (::playBilling.isInitialized) {
            playBilling.destroy()
        }
        super.onDestroy()
    }

    private fun loadInterstitialAd() {
        if (
            isFinishing ||
            isDestroyed ||
            BuildConfig.FORCE_PRO_EDITION ||
            !hasPlayServices ||
            isTvMode ||
            !isMobileAdsInitialized ||
            currentAdsIsMinor == null ||
            isLoadingAd ||
            interstitialAd != null
        ) return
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
                            pendingAdTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                            pendingAdTimeoutRunnable = null
                            val watched = pendingAdWatchedCallback
                            val unavailable = pendingAdUnavailableCallback
                            pendingAdWatchedCallback = null
                            pendingAdUnavailableCallback = null
                            showInterstitialIfReady(
                                waitIfLoading = false,
                                onWatched = watched,
                                onUnavailable = unavailable
                            )
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w("MuseoAds", "Interstitial failed to load: ${error.code} ${error.message} ${error.responseInfo}")
                        recordAdStatus("onAdFailedToLoad code=${error.code} msg=${error.message} resp=${error.responseInfo?.responseId}")
                        interstitialAd = null
                        isLoadingAd = false
                        adFailureStreak++
                        if (pendingShowInterstitialUntilMs > 0L && adFailureStreak >= 2) {
                            pendingShowInterstitialUntilMs = 0L
                            pendingAdTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                            pendingAdTimeoutRunnable = null
                            val unavailable = pendingAdUnavailableCallback
                            pendingAdWatchedCallback = null
                            pendingAdUnavailableCallback = null
                            unavailable?.invoke("No hay anuncios disponibles ahora (${error.code}). Pulsa Reintentar.")
                        }
                        val isNoFill = error.code == AdRequest.ERROR_CODE_NO_FILL
                        val isNetworkErr = error.code == AdRequest.ERROR_CODE_NETWORK_ERROR
                        val shouldReportConfigError = !isNoFill && !isNetworkErr && adFailureStreak >= 3
                        val shouldReportNoFill = isNoFill && adFailureStreak >= 8
                        if ((shouldReportConfigError || shouldReportNoFill) && !adFailureReportedThisSession) {
                            adFailureReportedThisSession = true
                            val (verName, verCode) = appVersionInfo()
                            val deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
                            val osVersion = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
                            BugReportRepository.submitReportFireAndForget(
                                reportType = "ad_error",
                                severity = if (shouldReportConfigError) "high" else "low",
                                title = if (isNoFill) {
                                    "AdMob sin inventario (No fill · code=3)"
                                } else {
                                    "AdMob error de configuración/SDK (code=${error.code})"
                                },
                                description = "${error.message} | package=$packageName | unit=$interstitialUnitId",
                                screen = "admob_interstitial",
                                deviceModel = deviceModel,
                                osVersion = osVersion,
                                platform = if (isTvMode) "android_tv" else "android",
                                appVersion = verName,
                                versionCode = verCode
                            )
                        }
                        val maxRetries = if (isNoFill || isNetworkErr) 12 else 5
                        if (adFailureStreak <= maxRetries) {
                            val baseDelay = if (isNoFill || isNetworkErr) 5_000L else 3_000L
                            val delayMs = (baseDelay shl (adFailureStreak - 1).coerceAtMost(5)).coerceAtMost(120_000L)
                            mainHandler.postDelayed({ loadInterstitialAd() }, delayMs)
                        }
                    }
                }
            )
        }.onFailure {
            isLoadingAd = false
            recordAdStatus("InterstitialAd.load threw: ${it.message}")
        }
    }

    private fun clearPendingAdWait() {
        pendingShowInterstitialUntilMs = 0L
        pendingAdTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingAdTimeoutRunnable = null
        pendingAdWatchedCallback = null
        pendingAdUnavailableCallback = null
        pendingShowRewardedUntilMs = 0L
        pendingRewardedTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRewardedTimeoutRunnable = null
        pendingRewardedWatchedCallback = null
        pendingRewardedUnavailableCallback = null
    }

    private fun loadRewardedAd() {
        val unitId = rewardedUnitId
        if (
            unitId.isBlank() ||
            isFinishing ||
            isDestroyed ||
            BuildConfig.FORCE_PRO_EDITION ||
            !hasPlayServices ||
            isTvMode ||
            !isMobileAdsInitialized ||
            currentAdsIsMinor == null ||
            isLoadingRewardedAd ||
            rewardedAd != null
        ) return
        isLoadingRewardedAd = true
        recordAdStatus("Loading rewarded $unitId")
        val adRequest = AdRequest.Builder().build()
        runCatching {
            RewardedAd.load(
                this,
                unitId,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        Log.i("MuseoAds", "Rewarded loaded ($unitId)")
                        recordAdStatus("Rewarded onAdLoaded")
                        rewardedFailureStreak = 0
                        rewardedAd = ad
                        isLoadingRewardedAd = false
                        if (pendingShowRewardedUntilMs > System.currentTimeMillis()) {
                            pendingShowRewardedUntilMs = 0L
                            pendingRewardedTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                            pendingRewardedTimeoutRunnable = null
                            val watched = pendingRewardedWatchedCallback
                            val unavailable = pendingRewardedUnavailableCallback
                            pendingRewardedWatchedCallback = null
                            pendingRewardedUnavailableCallback = null
                            if (watched != null) {
                                showRewardedOrFallback(onWatched = watched, onUnavailable = unavailable)
                            }
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w("MuseoAds", "Rewarded failed: ${error.code} ${error.message}")
                        recordAdStatus("Rewarded failed code=${error.code} msg=${error.message}")
                        rewardedAd = null
                        isLoadingRewardedAd = false
                        rewardedFailureStreak++
                        if (pendingShowRewardedUntilMs > 0L) {
                            pendingShowRewardedUntilMs = 0L
                            pendingRewardedTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                            pendingRewardedTimeoutRunnable = null
                            val watched = pendingRewardedWatchedCallback
                            val unavailable = pendingRewardedUnavailableCallback
                            pendingRewardedWatchedCallback = null
                            pendingRewardedUnavailableCallback = null
                            if (watched != null) {
                                showInterstitialIfReady(waitIfLoading = true, onWatched = watched, onUnavailable = unavailable)
                            }
                        }
                        if (rewardedFailureStreak <= 6) {
                            val delayMs = (5_000L shl (rewardedFailureStreak - 1).coerceAtMost(4)).coerceAtMost(90_000L)
                            mainHandler.postDelayed({ loadRewardedAd() }, delayMs)
                        }
                    }
                }
            )
        }.onFailure {
            isLoadingRewardedAd = false
            recordAdStatus("RewardedAd.load threw: ${it.message}")
        }
    }

    private fun showRewardedOrFallback(
        onWatched: () -> Unit,
        onUnavailable: ((String) -> Unit)? = null
    ) {
        if (BuildConfig.FORCE_PRO_EDITION) {
            onWatched()
            return
        }
        if (!hasPlayServices || isTvMode || isFinishing || isDestroyed) {
            onUnavailable?.invoke("Anuncios no disponibles en este dispositivo.")
            return
        }
        val unitId = rewardedUnitId
        if (unitId.isBlank()) {
            showInterstitialIfReady(waitIfLoading = true, onWatched = onWatched, onUnavailable = onUnavailable)
            return
        }
        val rAd = rewardedAd
        if (rAd == null) {
            rewardedFailureStreak = 0
            clearPendingAdWait()
            pendingShowRewardedUntilMs = System.currentTimeMillis() + 8_000L
            pendingRewardedWatchedCallback = onWatched
            pendingRewardedUnavailableCallback = onUnavailable
            val timeout = Runnable {
                if (pendingShowRewardedUntilMs > 0L) {
                    val watched = pendingRewardedWatchedCallback
                    val unavail = pendingRewardedUnavailableCallback
                    clearPendingAdWait()
                    if (watched != null) {
                        showInterstitialIfReady(waitIfLoading = true, onWatched = watched, onUnavailable = unavail)
                    }
                }
            }
            pendingRewardedTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 8_200L)
            loadRewardedAd()
            return
        }
        clearPendingAdWait()
        var earnedReward = false
        rAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                rewardedAd = null
                loadRewardedAd()
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                if (earnedReward) {
                    onWatched()
                } else {
                    onUnavailable?.invoke("Completa el vídeo hasta el final para recibir la recompensa.")
                }
                loadRewardedAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                rewardedAd = null
                showInterstitialIfReady(waitIfLoading = true, onWatched = onWatched, onUnavailable = onUnavailable)
                loadRewardedAd()
            }
        }
        rAd.show(this) {
            earnedReward = true
        }
    }

    private fun showInterstitialIfReady(
        waitIfLoading: Boolean = false,
        onWatched: (() -> Unit)? = null,
        onUnavailable: ((String) -> Unit)? = null
    ) {
        if (BuildConfig.FORCE_PRO_EDITION) {
            onWatched?.invoke()
            return
        }
        if (!hasPlayServices || isTvMode || isFinishing || isDestroyed) {
            onUnavailable?.invoke("Anuncios no disponibles en este dispositivo.")
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            Log.w("MuseoAds", "Interstitial not ready yet, reloading...")
            adFailureStreak = 0
            if (waitIfLoading) {
                clearPendingAdWait()
                pendingShowInterstitialUntilMs = System.currentTimeMillis() + 12_000L
                pendingAdWatchedCallback = onWatched
                pendingAdUnavailableCallback = onUnavailable
                if (onWatched != null || onUnavailable != null) {
                    val timeout = Runnable {
                        if (pendingShowInterstitialUntilMs > 0L) {
                            val cb = pendingAdUnavailableCallback
                            clearPendingAdWait()
                            cb?.invoke("El anuncio tardó en cargar. Pulsa Reintentar.")
                        }
                    }
                    pendingAdTimeoutRunnable = timeout
                    mainHandler.postDelayed(timeout, 12_500L)
                }
                recordAdStatus("showInterstitialIfReady -> ad==null (queued 12s)")
            } else {
                recordAdStatus("showInterstitialIfReady -> ad==null")
                onUnavailable?.invoke("Anuncio aún cargando. Reintenta en unos segundos.")
            }
            loadInterstitialAd()
            return
        }
        clearPendingAdWait()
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
                onWatched?.invoke()
                loadInterstitialAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                recordAdStatus("onAdFailedToShow code=${adError.code} msg=${adError.message}")
                interstitialAd = null
                onUnavailable?.invoke("No se pudo mostrar el anuncio (${adError.code}).")
                loadInterstitialAd()
            }
        }
        ad.show(this)
    }

    @Composable
    private fun AdaptiveGalleryBannerAd(unitId: String, ageMinorKey: Boolean) {
        val context = LocalContext.current
        val widthDp = LocalConfiguration.current.screenWidthDp.coerceAtLeast(320)
        val retryRunnableState = remember { mutableStateOf<Runnable?>(null) }
        val adView = remember(unitId, widthDp, ageMinorKey) {
            var bannerRetryCount = 0
            AdView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                adUnitId = unitId
                @Suppress("DEPRECATION")
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp))
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        bannerRetryCount = 0
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        if (isFinishing || isDestroyed || bannerRetryCount >= 2) return
                        bannerRetryCount++
                        val delayMs = if (bannerRetryCount == 1) 6_000L else 15_000L
                        retryRunnableState.value?.let { mainHandler.removeCallbacks(it) }
                        val task = Runnable {
                            if (!isFinishing && !isDestroyed) {
                                loadAd(AdRequest.Builder().build())
                            }
                        }
                        retryRunnableState.value = task
                        mainHandler.postDelayed(task, delayMs)
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }
        DisposableEffect(adView) {
            onDispose {
                retryRunnableState.value?.let { mainHandler.removeCallbacks(it) }
                adView.destroy()
            }
        }
        AndroidView(factory = { adView })
    }
}
