package com.ktranslate.camera.feature.scanner

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ktranslate.camera.feature.scanner.components.LanguagePickerRow
import com.ktranslate.camera.feature.scanner.components.PermissionNotice
import com.ktranslate.camera.feature.scanner.components.TranslationResultCard
import com.ktranslate.camera.model.ScannerStatus
import com.ktranslate.camera.service.preview.createPreviewView

@Composable
fun ScannerScreen(viewModel: ScannerViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.start()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    LaunchedEffect(Unit) {
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasCameraPermission) {
            viewModel.start()
        } else {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stop() }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF111512), Color(0xFF2A3429))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                TopBar(
                    title = "K-Translate Camera",
                    paused = uiState.isPaused,
                    onPauseToggle = viewModel::togglePause
                )

                CameraPreviewCard(
                    status = uiState.scannerStatus,
                    onPreviewReady = { previewView ->
                        viewModel.bindCamera(context, lifecycleOwner, previewView)
                    }
                )

                LanguagePickerRow(
                    selectedLanguage = uiState.selectedLanguage,
                    onSelect = viewModel::selectLanguage
                )

                TranslationResultCard(
                    sourceText = uiState.detectedSourceText,
                    translatedText = uiState.translatedText,
                    status = uiState.scannerStatus,
                    lastUpdatedAtMillis = uiState.lastUpdatedAtMillis
                )

                if (uiState.permissionDenied) {
                    PermissionNotice()
                }
            }
        }
    }
}

@Composable
private fun TopBar(title: String, paused: Boolean, onPauseToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        Button(onClick = onPauseToggle) {
            Text(if (paused) "Resume" else "Pause")
        }
    }
}

@Composable
private fun CameraPreviewCard(
    status: ScannerStatus,
    onPreviewReady: (PreviewView) -> Unit
) {
    val statusText = when (status) {
        ScannerStatus.Idle -> "Starting camera"
        ScannerStatus.RequestingPermission -> "Requesting camera access"
        ScannerStatus.Ready -> "Ready"
        ScannerStatus.Scanning -> "Scanning Korean text"
        ScannerStatus.Paused -> "Paused"
        ScannerStatus.NoTextDetected -> "No Korean text detected"
        ScannerStatus.Translating -> "Translating"
        is ScannerStatus.Failed -> status.message
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
            .padding(14.dp)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { previewContext ->
                createPreviewView(previewContext).also(onPreviewReady)
            },
            update = onPreviewReady
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(text = statusText, color = Color.White)
        }
    }
}
