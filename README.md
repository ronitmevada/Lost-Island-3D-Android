# Lost Island 3D — Android

A native Android third-person island adventure built with Kotlin and OpenGL ES 2.0.

## Expanded gameplay
- Explore a larger low-poly island with jungle, ancient temple, ocean, shoreline and hidden locations.
- Complete the main quest: collect 8 ancient relics and defeat all 4 island guardians to unlock the escape portal.
- Find treasure chests for gold and healing orbs to restore health.
- Fight guardians, manage health and use sprint stamina while exploring.
- Third-person camera with swipe-to-look control.
- Animated collectibles, enemies, player movement and portal effects.

## Mobile controls
- Left joystick: move.
- Drag on the right-side open area: rotate the camera.
- JUMP: jump over obstacles.
- SPRINT: tap to toggle faster movement; stamina regenerates when sprint is off.
- ATTACK / USE: attack nearby guardians or interact with nearby relics, chests and healing orbs.

## Build
Open the repository in Android Studio with Android SDK 35 installed, then run the app.

Or run:
```bash
gradle :app:assembleDebug
```
The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions automatically builds a debug APK on pushes to main and uploads it as a workflow artifact.

## Technical details
- Application ID: `com.ronitmevada.lostisland`
- Minimum Android: 6.0 (API 23)
- OpenGL ES 2.0
- Version: 0.2.0

This is an expanded playable prototype. It uses procedural geometric models rather than production-grade scanned or artist-authored 3D assets, and still needs on-device performance testing, audio, save/load, richer animation and more detailed level design.
