package com.ktranslate.camera.feature.scanner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ktranslate.camera.model.TargetLanguage

@Composable
fun LanguagePickerRow(
    selectedLanguage: TargetLanguage,
    onSelect: (TargetLanguage) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TargetLanguage.entries.forEach { language ->
            Button(
                onClick = { onSelect(language) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedLanguage == language) Color(0xFF1A9E8A) else Color(0xFF4C5650)
                )
            ) {
                Text(
                    text = "${language.shortLabel}\n${language.label}",
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
