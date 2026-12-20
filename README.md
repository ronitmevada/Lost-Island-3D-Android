# Lost Island — Operation: Last Light

A native Android 3D survival-shooter prototype built with Kotlin and OpenGL ES 2.0.

## Campaign and menus
- Main title screen with Play Campaign and Story Briefing.
- Three selectable operations with increasing enemy durability.
- Field settings for difficulty and graphics workload presets.
- Armoury with persistent rifle-damage upgrades purchased using mission credits.
- Local leaderboard storing best score, last score and completed missions.
- Mission-complete and mission-failed screens with redeploy and return-to-base actions.

## Shooter gameplay
- Third-person island survival shooter with a rifle, ammunition and reserve ammunition.
- Fire action, automatic reload when the magazine is empty, enemy pursuit and incoming damage.
- Score for hits and eliminations; credits earned when a mission ends.
- Eight relic objectives, four guardians, supply chests, healing pickups and extraction gate.
- Larger explorable island bounds, expanded terrain and a procedural forest belt.
- Mobile joystick, swipe-to-aim camera, jump, sprint and fire controls.
- Difficulty changes incoming damage; mission level increases enemy durability.

## Persistence
- Settings, graphics preset, credits, rifle upgrade level and local score records are saved with Android SharedPreferences.

## Build
Open in Android Studio with Android SDK 35 installed, or run:

```bash
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds a debug APK on pushes to the default branch and uploads it as an artifact.

## Graphics status and roadmap
This repository currently uses a custom OpenGL ES 2.0 renderer and procedural geometric assets. It is an expanded playable prototype, **not photorealistic / AAA quality**. True high-end realism requires migrating the renderer to a modern 3D engine such as Unity or Unreal and adding authored PBR materials, normal/roughness maps, detailed character and weapon models, skeletal animation, real-time shadows, post-processing, audio, and extensive device profiling. The current graphics presets adjust procedural world detail; they do not enable a true ultra graphics pipeline.

## Technical
- Package: `com.ronitmevada.lostisland`
- Minimum Android: API 23
- Rendering: OpenGL ES 2.0
- Landscape orientation
