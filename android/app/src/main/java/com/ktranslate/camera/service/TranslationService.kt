package com.ktranslate.camera.service

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.ktranslate.camera.model.TargetLanguage
import com.ktranslate.camera.model.TranslationResult
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

interface TranslationService {
    suspend fun prepare(language: TargetLanguage)
    suspend fun translate(text: String, language: TargetLanguage): TranslationResult
    fun close() {}
}

class MlKitTranslationService : TranslationService {
    private val translators = mutableMapOf<TargetLanguage, Translator>()
    private val conditions = DownloadConditions.Builder().build()

    override suspend fun prepare(language: TargetLanguage) {
        val translator = translatorFor(language)
        suspendCancellableCoroutine<Unit> { continuation ->
            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { error -> continuation.resumeWithException(error) }
        }
    }

    override suspend fun translate(text: String, language: TargetLanguage): TranslationResult {
        val translator = translatorFor(language)
        prepare(language)

        val translatedText = suspendCancellableCoroutine<String> { continuation ->
            translator.translate(text)
                .addOnSuccessListener { translated -> continuation.resume(translated) }
                .addOnFailureListener { error -> continuation.resumeWithException(error) }
        }

        return TranslationResult(
            sourceText = text,
            translatedText = translatedText,
            targetLanguage = language,
            translatedAtMillis = System.currentTimeMillis(),
            isFromCache = false
        )
    }

    override fun close() {
        translators.values.forEach { it.close() }
        translators.clear()
    }

    private fun translatorFor(language: TargetLanguage): Translator {
        return translators.getOrPut(language) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.KOREAN)
                .setTargetLanguage(language.mlKitLanguageTag)
                .build()
            Translation.getClient(options)
        }
    }
}
