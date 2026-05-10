# Korean Sign/Menu Translation Camera App PRD

## 1. Product Overview

### Product Name
Working title: `K-Translate Camera`

### Product Summary
`K-Translate Camera` is a mobile-first translation app for foreigners visiting Korea.
The app detects Korean text from restaurant menus, storefront signs, and printed notices through the camera, then translates that text into the user's selected language in near real time.

The first public release target is Android on Google Play. iOS will follow later after the Android MVP is validated.

## 2. Product Goal
Help non-Korean speakers understand Korean signs and menu text instantly by pointing their camera at printed Korean text and receiving a translation overlay or result panel.

## 3. Target Users
- Foreign travelers visiting Korea
- Short-term residents who cannot read Korean well
- Users who need quick menu or sign translation without typing text manually

## 4. Main Use Cases
- A user opens the app in front of a restaurant menu.
- A user selects a target language such as English, Japanese, or Simplified Chinese.
- A user points the camera at Korean text on a sign, menu board, or printed notice.
- The app detects visible Korean text from the live camera feed.
- The app translates the detected Korean text.
- The app shows the original Korean text and translated result together in an easy-to-read UI.
- A user can pause scanning to inspect results more comfortably.

## 5. Product Scope

### MVP Scope
- Mobile camera-based Korean text recognition
- Translation into supported target languages
- Real-time or near-real-time result display
- Simple language switcher
- Pause and resume scanning
- Basic handling for repeated text and translation caching
- Android release packaging for Google Play internal testing

### Out of Scope for MVP
- Login or account system
- Cloud backend
- Payments
- Social sharing
- OCR for handwriting
- Full document scanning workflow
- Favorites/history
- Image save/export
- Voice conversation translation

## 6. Platform Strategy

### Phase 1: MVP
- Android app first
- Kotlin + Jetpack Compose
- Google Play internal testing and staged release preparation

### Phase 2: Expansion
- Public-facing website for product introduction, demo explanation, download links, and feature overview
- Operational improvements based on Android user feedback

### Phase 3: Secondary Platform
- iPhone app release later
- Reuse the validated product flow and service contracts from Android

### Phase 4: Optional Future Web Experience
- Simple web viewer or landing page
- Possible future browser-based image upload demo for static photo translation

Note: Real-time camera translation quality and performance should be prioritized on native mobile apps first. A website should initially serve as a product site rather than the main translation experience.

## 7. Supported Languages

### Source Language
- Korean

### Target Languages for Initial Release
- English
- Japanese
- Simplified Chinese

### Future Language Expansion
- Traditional Chinese
- Thai
- Vietnamese
- Spanish

## 8. Input and Output

### Input
- Live camera feed
- Printed Korean text on:
  - Restaurant menus
  - Store signs
  - Price boards
  - Notices and labels

### Output
- Detected Korean text
- Translated text in the selected language
- Overlay boxes or a result panel
- Clear loading/error/status messages when needed

## 9. Core Features
1. Open camera preview in full screen
2. Detect Korean text from camera frames
3. Translate detected text into the selected language
4. Show original Korean text and translated text together
5. Switch target language quickly from a simple UI
6. Pause and resume scanning
7. Reduce flicker by throttling updates and skipping repeated results
8. Reuse cached translations when the same text appears again

## 10. UX Requirements
- Keep the interface simple enough for first-time travelers
- Use large, obvious language selection buttons
- Let the camera view fill most of the screen
- Keep translation text readable in bright outdoor and indoor restaurant conditions
- Avoid rapid UI flickering
- Process frames every `0.5` to `1.0` seconds if full real-time processing is too unstable
- Show a visible paused state when scanning is stopped
- Show a small hint when no Korean text is detected
- Make it usable one-handed

## 11. Functional Requirements

### Camera
- Request camera permission on first launch
- Show a fallback permission message if access is denied
- Display a stable live preview

### OCR
- Detect Korean printed text from live frames
- Focus on visible Hangul-heavy text
- Ignore empty frames or extremely low-confidence results
- Group OCR text into meaningful lines or blocks when possible

### Translation
- Translate OCR output into the selected target language
- Skip repeated translation requests for unchanged text
- Cache recent text-to-translation results
- Show original Korean text if translation fails

### Result Presentation
- Show original text and translated text together
- Prefer a bottom result sheet or overlay card for MVP
- Optionally highlight detected text regions later

### Language Selection
- Support English, Japanese, and Simplified Chinese at minimum
- Allow switching target language without leaving the camera screen

## 12. Non-Functional Requirements

### Performance
- Camera preview should remain smooth
- OCR and translation should feel responsive on normal Android devices
- Translation updates should not block the UI

### Reliability
- The app should handle temporary OCR or translation failure gracefully
- Repeated detections should not cause excessive UI churn

### Privacy
- Prefer on-device processing where possible
- If any online translation API is used later, clearly document that captured text may be sent for translation

## 13. Suggested Technical Architecture

### Mobile App Structure
- `CameraManager`
  - Handles camera session and frame capture
- `OCRService`
  - Runs Korean text recognition on selected frames
- `TranslationService`
  - Converts recognized Korean text into the chosen target language
- `TranslationCache`
  - Stores recent OCR and translation pairs
- `ScanViewModel`
  - Coordinates camera, OCR, translation, throttling, and UI state
- `OverlayView` / `ResultPanel`
  - Presents original and translated text

### Preferred Android Stack
- `Kotlin` for language
- `Jetpack Compose` for UI
- `CameraX` for camera preview and frame capture
- `ML Kit` or equivalent OCR option for text recognition
- Translation layer behind a provider abstraction
- `ViewModel` + `StateFlow` for presentation state

### iOS Later Release Direction
- Mirror the validated Android architecture later using:
  - `SwiftUI`
  - `AVFoundation`
  - `Vision`
  - Same translation service contract where practical

## 14. Translation Logic Rules
- Only process visible Korean text
- Ignore empty OCR results
- Ignore repeated results within a short interval
- Normalize whitespace before comparing text
- Reuse recent cached translations for matching text
- Update the UI only when content meaningfully changes

## 15. Error Handling
- If camera permission is denied, show a clear permission guide
- If no Korean text is detected, show a small hint such as `No Korean text detected`
- If OCR fails temporarily, keep the last stable result visible
- If translation fails, display the original Korean text only
- If the translation engine is loading or unavailable, show a loading or unavailable status
- If the network is required later and unavailable, show an offline notice

## 16. MVP Success Criteria
- A user can open the app and see a live camera view on Android
- A user can switch among English, Japanese, and Simplified Chinese
- The app detects Korean printed text from menus or signs
- The app returns usable translated text within a short delay
- The UI remains understandable and usable during repeated scanning
- The app is ready for Google Play internal testing

## 17. Release Roadmap

### Release 1
- Android-first MVP
- Camera preview
- Korean OCR
- Translation into English, Japanese, and Simplified Chinese
- Simple result UI
- Google Play internal test release

### Release 2
- Improve OCR stability
- Improve translation caching
- Add freeze frame inspection
- Improve text region highlighting
- Prepare staged public Play Store release

### Release 3
- Website launch with product information, screenshots, FAQ, privacy policy, and app download links
- iOS app planning and implementation start

## 18. Play Store Readiness Considerations
- Privacy policy page will be needed before public distribution
- Camera permission usage description must be clear and localized
- Any third-party translation API usage must be disclosed
- Basic app icon, screenshots, feature graphic, and store description copy will be required
- Target SDK, Data safety, and content rating forms must be completed
- Crash/error monitoring may be added before public launch even if excluded from MVP

## 19. Open Product Decisions
- Should translation run fully on-device, online, or hybrid?
- Should the first public release remain camera-only, or also support photo import?
- Should the website stay as a marketing page only, or include an upload-and-translate demo later?
- Should the app prioritize overlay translation boxes or a simpler text result panel first?

## 20. Deliverable Request
Build the first MVP version with:
1. Android-first native app
2. Full-screen camera preview
3. Korean OCR
4. Translation into English, Japanese, and Simplified Chinese
5. Simple on-screen result UI
6. Clean and modular code structure
7. Play Store internal test readiness

Then prepare the product and architecture so it can expand into:
1. Public Play Store distribution
2. Public website / landing page
3. iOS app release later
