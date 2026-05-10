package com.ktranslate.camera.service

import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.ktranslate.camera.model.OCRResult
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

interface OCRService {
    suspend fun recognizeText(imageProxy: ImageProxy): OCRResult?
    fun close() {}
}

class MlKitOCRService : OCRService {
    private val recognizer = TextRecognition.getClient(
        KoreanTextRecognizerOptions.Builder().build()
    )

    override suspend fun recognizeText(imageProxy: ImageProxy): OCRResult? {
        val mediaImage = imageProxy.image ?: return null
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        val text = suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { result -> continuation.resume(result) }
                .addOnFailureListener { error -> continuation.resumeWithException(error) }
        }

        val combined = text.textBlocks
            .flatMap { block -> block.lines }
            .map { line -> line.text.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(separator = "\n")

        return combined.takeIf { it.isNotBlank() }
            ?.let { OCRResult(sourceText = it, capturedAtMillis = System.currentTimeMillis()) }
    }

    override fun close() {
        recognizer.close()
    }
}
