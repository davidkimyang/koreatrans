package com.ktranslate.camera.model

data class OCRResult(
    val sourceText: String,
    val capturedAtMillis: Long
) {
    val normalizedText: String
        get() = sourceText.replace(Regex("\\s+"), " ").trim()
}
