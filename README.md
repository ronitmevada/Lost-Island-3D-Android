# Lost Island 3D — Android

A native Android, landscape 3D adventure prototype using Kotlin and OpenGL ES 2.0.

## Gameplay
- Fixed 16:9 gameplay viewport in landscape orientation.
- Third-person follow camera.
- Procedurally drawn low-poly island, ocean, jungle trees, rocks and ancient temple.
- Touch joystick, jump and action controls.
- Find all five golden relics.

## Controls
- Drag the left joystick to move.
- Tap JUMP to jump.
- Tap ACTION near a relic to collect it.

## Build
Open the repository in Android Studio with Android SDK 35 installed, then run the app.

Or run:
```bash
gradle :app:assembleDebug
```
The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions automatically builds a debug APK on pushes to main and uploads it as a workflow artifact.

## Details
- Application ID: `com.ronitmevada.lostisland`
- Minimum Android: 6.0 (API 23)
- OpenGL ES 2.0
- Version: 0.1.0

This is a playable prototype foundation, not a finished commercial game. It currently uses simple geometric models and has no external textures, character animation, audio or saved progress.
