# K-Translate Camera

Korean sign and menu translation camera app for foreign visitors in Korea.

## Included
- Product PRD
- Android-first technical spec
- Android MVP scaffold
- Web landing page scaffold
- iOS reference scaffold for later

## Current Status
This repository is now aligned to an Android-first release strategy. The immediate goal is a Google Play internal test build. iOS is explicitly deferred until after the Android MVP is validated.

## Next Build Steps
1. Create the Android app target in Android Studio.
2. Add the files under `android/` into the project.
3. Implement CameraX preview and ML Kit OCR.
4. Replace the mock translation service with the production provider.
5. Prepare Play Store listing, privacy policy, screenshots, and testing track setup.
6. Revisit iOS only after Android release readiness is achieved.
