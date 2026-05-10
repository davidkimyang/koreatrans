# Repository Roadmap

## Current Scope
- PRD completed
- Android-first tech spec completed
- Android MVP scaffold added
- Web landing page scaffold added
- iOS source retained only as later-reference material

## Recommended Next Steps
1. Create the Android Studio project and wire the Kotlin source into the app module.
2. Implement CameraX preview.
3. Implement ML Kit OCR service.
4. Decide translation provider and replace the mock translator.
5. Prepare Play Store internal testing assets, privacy policy, and store listing basics.
6. Start iOS only after the Android MVP flow is validated.

## Translation Provider Decision Needed
Before public release, choose one of:
- On-device capable provider
- External API provider
- Hybrid provider with offline fallback where possible
