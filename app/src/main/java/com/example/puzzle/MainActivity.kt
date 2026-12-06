package com.example.puzzle

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import com.example.puzzle.data.StripeConfig
import com.example.puzzle.network.AndroidUrlContext
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.PlatformStorage

class MainActivity : ComponentActivity() {
    private val proUnlockSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlatformStorage.init(this)
        AndroidUrlContext.appContext = applicationContext
        handleStripeDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            PuzzleApp(externalProSignal = proUnlockSignal.intValue)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleStripeDeepLink(intent)
    }

    private fun handleStripeDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == StripeConfig.DEEP_LINK_SCHEME && data.host == StripeConfig.DEEP_LINK_PRO_HOST) {
            val current = GameSaveRepository.loadPlayerProgress()
            if (!current.isPro) {
                GameSaveRepository.savePlayerProgress(current.copy(isPro = true))
            }
            proUnlockSignal.intValue++
        }
    }
}
