package com.ktranslate.camera.model

sealed interface ScannerStatus {
    data object Idle : ScannerStatus
    data object RequestingPermission : ScannerStatus
    data object Ready : ScannerStatus
    data object Scanning : ScannerStatus
    data object Paused : ScannerStatus
    data object NoTextDetected : ScannerStatus
    data object Translating : ScannerStatus
    data class Failed(val message: String) : ScannerStatus
}

data class ScannerUiState(
    val selectedLanguage: TargetLanguage = TargetLanguage.English,
    val scannerStatus: ScannerStatus = ScannerStatus.Idle,
    val detectedSourceText: String = "",
    val translatedText: String = "",
    val isPaused: Boolean = false,
    val permissionDenied: Boolean = false,
    val lastUpdatedAtMillis: Long? = null
)
