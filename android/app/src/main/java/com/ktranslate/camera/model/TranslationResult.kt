package com.ktranslate.camera.model

data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val targetLanguage: TargetLanguage,
    val translatedAtMillis: Long,
    val isFromCache: Boolean
)
