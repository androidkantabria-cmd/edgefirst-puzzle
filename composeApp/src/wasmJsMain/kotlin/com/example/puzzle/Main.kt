@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.puzzle

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.puzzle.storage.GameSaveRepository
import kotlinx.browser.document
import kotlin.js.JsString
import kotlin.js.toJsString

private fun jsUpdateWebAdConfig(soundOn: Boolean): Unit =
    js("window.__edgeFirstAdConfig?.(soundOn)")

private fun jsShowWebInterstitial(placementName: JsString): Unit =
    js("window.__edgeFirstShowInterstitial?.(placementName)")

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val body = document.body ?: return
    runCatching { jsUpdateWebAdConfig(GameSaveRepository.loadSoundEnabled()) }
    ComposeViewport(body) {
        CompositionLocalProvider(
            LocalShowInterstitialAd provides {
                runCatching {
                    jsUpdateWebAdConfig(GameSaveRepository.loadSoundEnabled())
                    jsShowWebInterstitial("puzzle-transition".toJsString())
                }
            }
        ) {
            PuzzleApp()
        }
    }
}
