package com.ktranslate.camera.feature.scanner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ktranslate.camera.model.ScannerStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TranslationResultCard(
    sourceText: String,
    translatedText: String,
    status: ScannerStatus,
    lastUpdatedAtMillis: Long?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Text("Translation", style = MaterialTheme.typography.titleMedium, color = Color.White)
        TextBlock(title = "Korean", text = sourceText.ifBlank { "Waiting for Korean text..." })
        TextBlock(title = "Result", text = translatedText.ifBlank { "Translation will appear here." })

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(statusLabel(status), color = Color.White.copy(alpha = 0.75f), modifier = Modifier.weight(1f))
            lastUpdatedAtMillis?.let {
                Text(formatTime(it), color = Color.White.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
private fun TextBlock(title: String, text: String) {
    Column(modifier = Modifier.padding(top = 12.dp)) {
        Text(title, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelMedium)
        Text(
            text,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .background(Color.Black.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                .padding(12.dp)
        )
    }
}

private fun statusLabel(status: ScannerStatus): String = when (status) {
    ScannerStatus.Idle -> "Starting camera"
    ScannerStatus.RequestingPermission -> "Requesting camera access"
    ScannerStatus.Ready -> "Ready"
    ScannerStatus.Scanning -> "Scanning Korean text"
    ScannerStatus.Paused -> "Paused"
    ScannerStatus.NoTextDetected -> "No Korean text detected"
    ScannerStatus.Translating -> "Translating"
    is ScannerStatus.Failed -> status.message
}

private fun formatTime(timestamp: Long): String {
    return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
}
