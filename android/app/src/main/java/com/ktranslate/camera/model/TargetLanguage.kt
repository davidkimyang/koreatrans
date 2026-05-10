package com.ktranslate.camera.model

import com.google.mlkit.nl.translate.TranslateLanguage

enum class TargetLanguage(
    val label: String,
    val localeCode: String,
    val shortLabel: String,
    val mlKitLanguageTag: String
) {
    English("English", "en", "EN", TranslateLanguage.ENGLISH),
    Japanese("Japanese", "ja", "JP", TranslateLanguage.JAPANESE),
    SimplifiedChinese("Chinese (Simplified)", "zh", "CN", TranslateLanguage.CHINESE)
}
