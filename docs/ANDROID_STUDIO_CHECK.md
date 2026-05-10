# Android Studio Check

## Goal
Open the Android project and complete the first successful Gradle sync.

## Open Project
- Open folder: `C:\Users\LG\Downloads\koreatrans\android`
- Do not open the repo root. Open the `android` folder directly.

## Expected First-Time Steps
1. Android Studio detects `settings.gradle.kts`.
2. Android Studio asks for Gradle sync.
3. Android Studio asks for Android SDK components if missing.
4. Android Studio may generate `.idea/`, `local.properties`, and Gradle cache files.

## Required Local Checks
- JDK: use Android Studio embedded JDK 17
- Android SDK: install platform for API 34
- Build Tools: latest compatible version for API 34
- Emulator or real device: Android 10+ recommended

## If Sync Fails
### Check 1: SDK location
Create `android/local.properties` automatically via Android Studio or set:
```properties
sdk.dir=C:\\Users\\LG\\AppData\\Local\\Android\\Sdk
```

### Check 2: Gradle wrapper
This repo currently has Gradle build files but not generated wrapper files. If Android Studio requests them, generate wrapper from the IDE or via local Gradle installation.
Expected files after that:
- `gradlew`
- `gradlew.bat`
- `gradle/wrapper/gradle-wrapper.properties`
- `gradle/wrapper/gradle-wrapper.jar`

### Check 3: ML Kit / CameraX dependency resolution
If dependency download fails, verify:
- Internet access is available
- Repositories include `google()` and `mavenCentral()`

## First Functional Checks
- Camera permission prompt appears on launch
- Preview surface shows camera output
- Status label changes while scanning
- OCR extracts visible Korean printed text
- Translation result appears in selected language
- Pause and resume work without crashing

## Known Current Limitations
- App icon assets are not added yet
- No splash screen yet
- No Play Store signing config yet
- No screenshot assets yet
- Error messaging is basic
