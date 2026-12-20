#include "LostIslandEnvironment.h"
#include "Components/DirectionalLightComponent.h"
#include "Components/SkyLightComponent.h"
#include "Components/ExponentialHeightFogComponent.h"
#include "Components/PostProcessComponent.h"
#include "Components/SkyAtmosphereComponent.h"
#include "Components/VolumetricCloudComponent.h"
#include "Components/SceneComponent.h"

ALostIslandEnvironment::ALostIslandEnvironment()
{
    PrimaryActorTick.bCanEverTick=false;
    SceneRoot=CreateDefaultSubobject<USceneComponent>(TEXT("EnvironmentRoot"));
    RootComponent=SceneRoot;

    Atmosphere=CreateDefaultSubobject<USkyAtmosphereComponent>(TEXT("SkyAtmosphere"));
    Atmosphere->SetupAttachment(SceneRoot);

    Sun=CreateDefaultSubobject<UDirectionalLightComponent>(TEXT("SunLight"));
    Sun->SetupAttachment(SceneRoot);
    Sun->SetMobility(EComponentMobility::Movable);
    Sun->SetIntensity(SunIntensity);
    Sun->SetLightSourceAngle(0.545f);
    Sun->AtmosphereSunLightIndex=0;
    Sun->SetCastShadows(true);

    SkyLight=CreateDefaultSubobject<USkyLightComponent>(TEXT("AmbientSkyLight"));
    SkyLight->SetupAttachment(SceneRoot);
    SkyLight->SetMobility(EComponentMobility::Movable);
    SkyLight->bRealTimeCapture=true;
    SkyLight->SetIntensity(1.0f);

    Fog=CreateDefaultSubobject<UExponentialHeightFogComponent>(TEXT("IslandHaze"));
    Fog->SetupAttachment(SceneRoot);
    Fog->SetFogDensity(FogDensity);
    Fog->SetFogHeightFalloff(FogHeightFalloff);
    Fog->SetVolumetricFog(true);

    Clouds=CreateDefaultSubobject<UVolumetricCloudComponent>(TEXT("VolumetricClouds"));
    Clouds->SetupAttachment(SceneRoot);
    Clouds->SetVisibility(bEnableVolumetricClouds);

    PostProcess=CreateDefaultSubobject<UPostProcessComponent>(TEXT("CinematicPostProcess"));
    PostProcess->SetupAttachment(SceneRoot);
    PostProcess->bUnbound=true;
    PostProcess->Settings.bOverride_AutoExposureMethod=true;
    PostProcess->Settings.AutoExposureMethod=EAutoExposureMethod::AEM_Histogram;
    PostProcess->Settings.bOverride_BloomIntensity=true;
    PostProcess->Settings.BloomIntensity=0.25f;
    PostProcess->Settings.bOverride_VignetteIntensity=true;
    PostProcess->Settings.VignetteIntensity=0.22f;
    PostProcess->Settings.bOverride_SceneFringeIntensity=true;
    PostProcess->Settings.SceneFringeIntensity=0.0f;
}

void ALostIslandEnvironment::OnConstruction(const FTransform& Transform)
{
    Super::OnConstruction(Transform);
    if(Sun)
    {
        Sun->SetWorldRotation(SunRotation);
        Sun->SetIntensity(SunIntensity);
    }
    if(Fog)
    {
        Fog->SetFogDensity(FogDensity);
        Fog->SetFogHeightFalloff(FogHeightFalloff);
    }
    if(Clouds) Clouds->SetVisibility(bEnableVolumetricClouds);
}
