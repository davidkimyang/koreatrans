package com.ktranslate.camera.feature.scanner

import android.content.Context
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ktranslate.camera.model.OCRResult
import com.ktranslate.camera.model.ScannerStatus
import com.ktranslate.camera.model.ScannerUiState
import com.ktranslate.camera.model.TargetLanguage
import com.ktranslate.camera.service.AndroidCameraManager
import com.ktranslate.camera.service.CameraManager
import com.ktranslate.camera.service.InMemoryTranslationCache
import com.ktranslate.camera.service.MlKitOCRService
import com.ktranslate.camera.service.MlKitTranslationService
import com.ktranslate.camera.service.OCRService
import com.ktranslate.camera.service.TranslationCache
import com.ktranslate.camera.service.TranslationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScannerViewModel(
    private val cameraManager: CameraManager = AndroidCameraManager(),
    private val ocrService: OCRService = MlKitOCRService(),
    private val translationService: TranslationService = MlKitTranslationService(),
    private val cache: TranslationCache = InMemoryTranslationCache()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var lastNormalizedText = ""
    private var lastAnalyzedAtMillis = 0L
    private var isProcessingFrame = false
    private var isCameraBound = false

    fun start() {
        if (_uiState.value.permissionDenied) return
        _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Ready)
        warmupSelectedLanguage()
    }

    fun bindCamera(context: Context, lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        if (isCameraBound || _uiState.value.permissionDenied) return

        val didBind = cameraManager.bindToLifecycle(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            onFrame = ::onFrameReceived,
            onError = { error ->
                _uiState.value = _uiState.value.copy(
                    scannerStatus = ScannerStatus.Failed(error.message ?: "Camera initialization failed")
                )
            }
        )

        if (didBind) {
            isCameraBound = true
            _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Scanning)
        }
    }

    fun onPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            permissionDenied = true,
            scannerStatus = ScannerStatus.Failed("Camera permission denied")
        )
    }

    fun stop() {
        cameraManager.stop()
        ocrService.close()
        translationService.close()
        isCameraBound = false
    }

    fun togglePause() {
        val paused = !_uiState.value.isPaused
        _uiState.value = _uiState.value.copy(
            isPaused = paused,
            scannerStatus = if (paused) ScannerStatus.Paused else ScannerStatus.Scanning
        )
    }

    fun selectLanguage(language: TargetLanguage) {
        _uiState.value = _uiState.value.copy(selectedLanguage = language)
        warmupSelectedLanguage()
        if (_uiState.value.detectedSourceText.isNotBlank()) {
            viewModelScope.launch { translateCurrentText(force = true) }
        }
    }

    private fun warmupSelectedLanguage() {
        val language = _uiState.value.selectedLanguage
        viewModelScope.launch {
            runCatching {
                _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Translating)
                translationService.prepare(language)
            }.onSuccess {
                if (!_uiState.value.isPaused) {
                    _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Ready)
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    scannerStatus = ScannerStatus.Failed("Translation model unavailable")
                )
            }
        }
    }

    private fun onFrameReceived(imageProxy: ImageProxy) {
        val now = System.currentTimeMillis()
        if (_uiState.value.isPaused || isProcessingFrame || now - lastAnalyzedAtMillis < 700L) {
            imageProxy.close()
            return
        }

        lastAnalyzedAtMillis = now
        isProcessingFrame = true

        viewModelScope.launch {
            try {
                val result = ocrService.recognizeText(imageProxy)
                if (result == null) {
                    _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.NoTextDetected)
                } else {
                    handleOcrResult(result)
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Failed("OCR failed"))
            } finally {
                isProcessingFrame = false
                imageProxy.close()
            }
        }
    }

    private suspend fun handleOcrResult(result: OCRResult) {
        val normalized = result.normalizedText
        if (!containsKorean(normalized)) {
            _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.NoTextDetected)
            return
        }
        if (normalized == lastNormalizedText) {
            _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Scanning)
            return
        }

        lastNormalizedText = normalized
        _uiState.value = _uiState.value.copy(detectedSourceText = result.sourceText)
        translateCurrentText(force = false)
    }

    private suspend fun translateCurrentText(force: Boolean) {
        val source = _uiState.value.detectedSourceText.trim()
        if (source.isEmpty()) return

        val language = _uiState.value.selectedLanguage
        val cacheKey = "${language.localeCode}::$source"
        if (!force) {
            cache.get(cacheKey)?.let { cached ->
                _uiState.value = _uiState.value.copy(
                    translatedText = cached.translatedText,
                    lastUpdatedAtMillis = cached.translatedAtMillis,
                    scannerStatus = ScannerStatus.Scanning
                )
                return
            }
        }

        _uiState.value = _uiState.value.copy(scannerStatus = ScannerStatus.Translating)
        runCatching { translationService.translate(source, language) }
            .onSuccess { result ->
                cache.put(cacheKey, result)
                _uiState.value = _uiState.value.copy(
                    translatedText = result.translatedText,
                    lastUpdatedAtMillis = result.translatedAtMillis,
                    scannerStatus = ScannerStatus.Scanning
                )
            }
            .onFailure {
                _uiState.value = _uiState.value.copy(
                    translatedText = source,
                    scannerStatus = ScannerStatus.Failed("Translation failed")
                )
            }
    }

    private fun containsKorean(text: String): Boolean {
        return Regex("[°¡-ÆR]").containsMatchIn(text)
    }

    override fun onCleared() {
        stop()
        super.onCleared()
    }
}
