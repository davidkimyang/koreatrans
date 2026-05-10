package com.ktranslate.camera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ktranslate.camera.feature.scanner.ScannerScreen
import com.ktranslate.camera.feature.scanner.ScannerViewModel
import com.ktranslate.camera.ui.KTranslateCameraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KTranslateCameraTheme {
                val scannerViewModel: ScannerViewModel = viewModel()
                ScannerScreen(viewModel = scannerViewModel)
            }
        }
    }
}
