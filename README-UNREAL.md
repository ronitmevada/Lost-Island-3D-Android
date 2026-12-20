# Lost Island: Operation Last Light — Unreal Engine 5

This branch contains the Unreal Engine 5 C++ foundation for the game. The original Kotlin/OpenGL Android prototype remains untouched on `main`.

## Current foundation
- Third-person character, camera, movement, sprint and jump.
- Hitscan shooting, health, ammunition, reload and score values exposed to Blueprints.
- Runtime-generated island terrain with layered height noise, a coastal shelf, hill/mountain shaping and vertex masks.
- Instanced vegetation blockout with separate trunk and canopy meshes.
- Mission/enemy C++ foundation from the earlier migration.
- Android ARM64 / Vulkan project settings.

## Visual upgrade in this branch
The island generator now exposes terrain, sand and rock material slots; supports vertex-color masks; uses layered noise for more organic terrain; and separates trunks and canopy instances. Assign authored PBR materials and suitable foliage meshes to the actor in Unreal Editor. The default engine renderer config is intended for high-end desktop preview (Lumen GI/reflections, Virtual Shadow Maps, distance fields and post-processing).

## Important performance note
This is **not yet an ultra-realistic finished game** and no packaged APK is included. High-end UE5 rendering features are not automatically suitable for every Android device. Create and profile separate device profiles: use baked/static lighting or a cheaper mobile lighting path, lower shadow quality, reduce foliage density and mesh complexity, use texture streaming, and test sustained thermals on actual target phones. Do not assume Lumen, Nanite, or Virtual Shadow Maps will run acceptably on mobile.

## Required Unreal Editor work
1. Install Unreal Engine 5.5 with the Android toolchain configured.
2. Open `LostIsland.uproject` and compile the C++ module.
3. Create a level and place `ALostIslandIsland` and `ALostIslandMissionDirector`.
4. Assign a layered terrain material to the island. Use vertex color / vertex alpha to blend sand, grass and rock PBR layers. Assign authored trunk and canopy static meshes, then tune density and scale.
5. Create a sky atmosphere, skylight, directional sun, volumetric clouds/fog, ocean/water body, landscape decals and rock/cliff meshes.
6. Add high-quality human/enemy/weapon meshes, skeletons, animations, physical materials, VFX and spatial audio.
7. Build the title, campaign, armoury, mission HUD, settings, pause, result and save/progression UI in UMG.
8. Add mobile touch controls and Android performance tiers; package ARM64 and test on real devices.

## Art direction target
Tropical survival shooter with a grounded cinematic look: humid coastal atmosphere, pale wet sand, dense layered jungle, exposed dark rock, distant haze, high-contrast late-afternoon sun, physically based roughness/normal maps, authored foliage silhouettes and environmental storytelling. Use only assets with suitable licenses.

## Build status
The C++ and config changes in this commit have **not** been compiled or opened in Unreal Editor in this environment. Treat this as an upgraded source foundation pending editor compile, visual setup, QA and Android packaging.
