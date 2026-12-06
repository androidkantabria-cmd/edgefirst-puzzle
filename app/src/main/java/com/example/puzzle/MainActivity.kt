package com.example.puzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.puzzle.network.AndroidUrlContext
import com.example.puzzle.storage.PlatformStorage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlatformStorage.init(this)
        AndroidUrlContext.appContext = applicationContext
        enableEdgeToEdge()
        setContent {
            PuzzleApp()
        }
    }
}
