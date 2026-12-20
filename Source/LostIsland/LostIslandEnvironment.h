#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "LostIslandEnvironment.generated.h"

class USceneComponent;
class UDirectionalLightComponent;
class USkyLightComponent;
class USkyAtmosphereComponent;
class UExponentialHeightFogComponent;
class UVolumetricCloudComponent;
class UPostProcessComponent;

// Drop this actor into the level to establish a physically based outdoor lighting rig.
UCLASS()
class LOSTISLAND_API ALostIslandEnvironment : public AActor
{
    GENERATED_BODY()
public:
    ALostIslandEnvironment();
    virtual void OnConstruction(const FTransform& Transform) override;

    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<USceneComponent> SceneRoot;
    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<UDirectionalLightComponent> Sun;
    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<USkyLightComponent> SkyLight;
    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<USkyAtmosphereComponent> Atmosphere;
    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<UExponentialHeightFogComponent> Fog;
    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<UVolumetricCloudComponent> Clouds;
    UPROPERTY(VisibleAnywhere, Category="Environment") TObjectPtr<UPostProcessComponent> PostProcess;

    UPROPERTY(EditAnywhere, Category="Environment|Lighting") float SunIntensity=8.0f;
    UPROPERTY(EditAnywhere, Category="Environment|Lighting") FRotator SunRotation=FRotator(-28.0f, -35.0f, 0.0f);
    UPROPERTY(EditAnywhere, Category="Environment|Atmosphere", meta=(ClampMin="0.0", ClampMax="0.05")) float FogDensity=0.008f;
    UPROPERTY(EditAnywhere, Category="Environment|Atmosphere") float FogHeightFalloff=0.22f;
    UPROPERTY(EditAnywhere, Category="Environment|Atmosphere") bool bEnableVolumetricClouds=true;
};
