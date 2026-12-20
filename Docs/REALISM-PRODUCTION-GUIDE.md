# Lost Island 3D — Realism Production Guide

This branch is the Unreal Engine 5.5 development track. The Kotlin/OpenGL prototype remains on `main`.

## Added in this pass
- A reusable outdoor environment actor: `ALostIslandEnvironment`.
- Sky atmosphere, directional sunlight, movable skylight, exponential height haze, optional volumetric clouds and a restrained post-process baseline.
- Editor-exposed controls for sun direction/intensity, fog density/falloff and cloud visibility.
- Intended workflow: place one environment actor in the level, then tune its values for the desired time of day.

## Build a convincing island (content work still required)
1. Replace the blockout tree cylinders with licensed, optimized tropical foliage meshes. Use foliage painting/instancing, LODs and cull distances.
2. Replace vertex-color-only terrain with layered PBR landscape materials: sand, wet sand, grass, rock and cliff strata. Add macro variation, roughness breakup and slope masks.
3. Create authored coastline meshes and a water material with shallow-water tint, depth fade, normal layers and foam. Do not rely on a flat blue plane.
4. Add rock formations, fallen logs, roots, palms, broadleaf plants, beach debris and a few readable landmarks. Keep silhouettes varied and avoid evenly spaced procedural props.
5. Add a detailed player/enemy skeletal mesh, retargeted locomotion/aim/fire/reload animations, weapon meshes, muzzle flash, impact decals, shell ejection and spatial audio.
6. Build weather and time-of-day variants (clear, overcast, rain and golden hour). Profile volumetric effects before enabling them on mobile.
7. Create mobile HUD, touch aim/fire/reload controls, pause/settings and mission flow in UMG. Test on the minimum target Android device.

## Rendering profiles
- **Desktop preview:** use high-quality shadows, atmospheric scattering, reflection captures and volumetric clouds; enable expensive features only after checking the target GPU.
- **Android:** use a separate scalable profile. Prefer baked/static lighting where practical, restrained dynamic shadows, simplified materials, low-cost fog, reduced foliage density and aggressive LOD/culling. Volumetric clouds and real-time skylight capture may need to be disabled.
- Keep Nanite/Lumen/Virtual Shadow Maps decisions device-specific. Their presence in an Unreal project does not guarantee Android support or acceptable frame time.

## Honest status
The environment actor and C++ foundation are source changes only. They have **not** been compiled in Unreal Editor or packaged to Android in this workspace. A photorealistic result also requires actual authored/imported PBR textures, meshes, animations, audio, level design and device profiling; code alone cannot create those production assets.
