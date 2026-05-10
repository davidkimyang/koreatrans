# K-Translate Camera Tech Spec

## 1. Purpose
This document translates the PRD into an implementation-oriented specification for the first MVP.
The current priority is an Android-first native app for Google Play, with iOS as a later secondary release.

## 2. MVP Build Target
- Platform: Android 14+ target SDK planning, support a practical modern baseline such as Android 10+
- UI: Jetpack Compose
- Camera: CameraX
- OCR: ML Kit text recognition with Korean-focused filtering
- Translation: abstraction layer with a mock/local provider first, replaceable with production provider later
- Architecture: MVVM with service boundaries
- Distribution target: Google Play internal testing first

## 3. Product Decisions For V1
- The first working version will use a bottom result panel instead of live text boxes over every detected region.
- OCR will run on throttled frames every 700ms by default.
- Translation requests will only execute when normalized OCR text meaningfully changes.
- Recent OCR and translation results will be cached in memory.
- Website scope for now is a landing page, not a real-time browser camera translator.
- iOS source can stay as reference only until Android MVP is complete.

## 4. App Flow
1. App launches into scanner screen.
2. Camera permission is requested.
3. Live preview fills the screen.
4. User chooses target language.
5. App samples frames on an interval.
6. OCR extracts Korean text.
7. ViewModel compares normalized text with the previous result.
8. If text changed, translation runs.
9. Result panel updates with source text, translated text, status, and timestamp.
10. User can pause or resume scanning.

## 5. Module Breakdown

### App Layer
- `KTranslateCameraApp`
- `MainActivity`

### Feature Layer
- `ScannerScreen`
- `ScannerViewModel`
- `LanguagePickerRow`
- `TranslationResultCard`
- `PermissionNotice`

### Service Layer
- `CameraManager`
- `OCRService`
- `TranslationService`
- `TranslationCache`

### Model Layer
- `TargetLanguage`
- `OCRResult`
- `TranslationResult`
- `ScannerUiState`

## 6. State Model

### ScannerUiState
- `idle`
- `requestingPermission`
- `ready`
- `scanning`
- `paused`
- `noTextDetected`
- `translating`
- `failed(message)`

### ViewModel State
- `selectedLanguage`
- `scannerState`
- `detectedSourceText`
- `translatedText`
- `isPaused`
- `permissionDenied`
- `lastUpdatedAt`

## 7. OCR Strategy
- Use ML Kit text recognition or an equivalent Android OCR stack.
- Prefer practical accuracy over aggressive frame rate for the first MVP.
- Filter recognized text to Korean-heavy content before translation.
- Join lines into a normalized text block.
- Discard low-signal results with too little Korean content.

### Basic Korean Detection Rule
A text block is eligible for translation if:
- It contains Hangul characters.
- It is not identical to the last normalized OCR payload.
- It is above a minimum character threshold.

## 8. Translation Strategy

### V1 Provider Abstraction
Use a provider interface so the translation engine can change without touching the UI layer.

```kotlin
interface TranslationService {
    suspend fun translate(text: String, language: TargetLanguage): TranslationResult
}
```

### Initial Implementation Plan
- Start with `MockTranslationService` for UI and flow validation.
- Replace with `LiveTranslationService` when provider choice is finalized.
- Keep the app functional if translation fails by showing original Korean text.

### Provider Options To Decide Later
- On-device capable provider if quality is acceptable
- Remote API provider
- Hybrid approach with fallback behavior

## 9. Caching Strategy
- Use in-memory cache keyed by `normalizedSourceText + targetLanguage`.
- TTL is optional for MVP; simple session cache is enough.
- Cache hit should skip translation work and update the UI immediately.

## 10. Performance Rules
- Camera preview must not wait on OCR or translation.
- OCR processing is throttled to one task at a time.
- Drop incoming frames when a previous OCR task is still running.
- UI updates occur only on meaningful content changes.

## 11. Error Handling
- Permission denied: show settings guidance.
- OCR empty result: show `No Korean text detected` after a short quiet period.
- Translation failure: preserve source text and show a lightweight warning.
- Camera initialization failure: show blocking error state.

## 12. File Structure
```text
android/
  app/
    src/
      main/
        java/com/ktranslate/camera/
          feature/scanner/
          model/
          service/
          ui/
ios/
  KTranslateCamera/
docs/
web/
```

## 13. Android Implementation Direction
Recommended stack:
- `Kotlin`
- `Jetpack Compose`
- `CameraX`
- `ML Kit`
- `ViewModel`
- `StateFlow`
- `Hilt` only if dependency graph grows enough to justify it

## 14. iOS Later Follow-up Spec
When iOS starts later, mirror the validated Android boundaries:
- `CameraManager` -> AVFoundation controller
- `OCRService` -> Vision text recognition
- `TranslationService` -> same product contract
- `ScannerViewModel` -> SwiftUI observable state

## 15. Website Follow-up Spec
First web release should include:
- Product summary
- Supported languages
- Feature list
- Screenshots or app flow visuals
- Download section for Android first, iOS later
- Privacy policy link

## 16. Immediate Build Order
1. Create Android app shell and scanner UI.
2. Add camera permission and CameraX preview.
3. Add OCR pipeline with mocked frame processing hook.
4. Add translation service abstraction and mock provider.
5. Add result panel, pause/resume, and language switcher.
6. Replace mock translator with production provider after validation.
7. Prepare Play Store internal testing assets and policy requirements.
