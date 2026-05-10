package com.ktranslate.camera.feature.scanner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PermissionNotice() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF8A2F1E).copy(alpha = 0.75f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text("Camera access required", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text(
            "Enable camera permission in Android settings to scan Korean signs and menus.",
            color = Color.White.copy(alpha = 0.82f),
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
