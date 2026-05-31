package com.example.eibunsaku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eibunsaku.navigation.AppNavigation
import com.example.eibunsaku.tts.SpeechManager
import com.example.eibunsaku.ui.AppViewModel
import com.example.eibunsaku.ui.theme.EibunsakuTheme

class MainActivity : ComponentActivity() {

    private lateinit var speechManager: SpeechManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        speechManager = SpeechManager(this)

        setContent {
            EibunsakuTheme {
                val appViewModel: AppViewModel = viewModel()
                AppNavigation(
                    appViewModel = appViewModel,
                    speechManager = speechManager,
                )
            }
        }
    }

    override fun onDestroy() {
        speechManager.shutdown()
        super.onDestroy()
    }
}
