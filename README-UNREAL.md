# Lost Island - Unreal Engine 5

This is the Unreal Engine 5 migration foundation for **Lost Island: Operation Last Light**. It lives on the `unreal-engine-5` branch so the existing Kotlin/OpenGL Android prototype on `main` remains untouched.

## Open the project
1. Install Unreal Engine 5.5 or a compatible UE5 release with Android support.
2. Clone this repository and switch to `unreal-engine-5`.
3. Open `LostIsland.uproject`. Allow Unreal to generate project files and compile the C++ module.
4. Package for Android ARM64 after installing/configuring the Android toolchain required by your UE version.

## Included C++ foundation
- Third-person character with spring-arm camera and movement.
- Walk, sprint, jump, mouse look and keyboard movement.
- Hitscan weapon, damage application, magazine/reserve ammo and reload.
- Health and score values exposed to Blueprints.
- Android ARM64/Vulkan project settings and high-end renderer defaults.

## Important status
This is a **playable-code foundation**, not a finished photorealistic game. It does not yet include a finished island map, licensed environment/character/weapon assets, animations, enemy AI, mission UI, save system, audio, or mobile touch HUD. Those require Unreal Editor content creation and testing on target Android hardware. Nanite/Lumen/Virtual Shadow Maps and high-end post processing must be profiled and selectively reduced for mobile; a desktop-quality UE5 scene cannot simply be assumed to run well on phones.

## Planned production stages
1. Build a large World Partition island with sculpted terrain, foliage, beaches, cliffs, caves and settlements.
2. Add PBR materials, realistic lighting, weather, water and optimized mobile rendering.
3. Add animated player/enemy characters, enemy AI, weapon models, recoil, hit reactions and sound.
4. Create title, story, campaign/level selection, armoury/upgrades, settings, leaderboard and mission result screens.
5. Add mobile touch controls, save progression, performance tiers and Android packaging.
