#include "LostIslandIsland.h"
#include "ProceduralMeshComponent.h"
#include "Components/InstancedStaticMeshComponent.h"
#include "Engine/StaticMesh.h"
#include "Materials/MaterialInterface.h"
#include "UObject/ConstructorHelpers.h"

ALostIslandIsland::ALostIslandIsland()
{
    PrimaryActorTick.bCanEverTick = false;

    Terrain = CreateDefaultSubobject<UProceduralMeshComponent>(TEXT("IslandTerrain"));
    RootComponent = Terrain;
    Terrain->bUseAsyncCooking = true;
    Terrain->SetCollisionProfileName(TEXT("BlockAll"));
    Terrain->SetCastShadow(true);
    Terrain->bCastDynamicShadow = true;

    Forest = CreateDefaultSubobject<UInstancedStaticMeshComponent>(TEXT("ForestTrunks"));
    Forest->SetupAttachment(RootComponent);
    Forest->SetCollisionEnabled(ECollisionEnabled::QueryOnly);
    Forest->SetCastShadow(true);

    Canopy = CreateDefaultSubobject<UInstancedStaticMeshComponent>(TEXT("ForestCanopies"));
    Canopy->SetupAttachment(RootComponent);
    Canopy->SetCollisionEnabled(ECollisionEnabled::NoCollision);
    Canopy->SetCastShadow(true);

    static ConstructorHelpers::FObjectFinder<UStaticMesh> Cylinder(
        TEXT("/Engine/BasicShapes/Cylinder.Cylinder"));
    static ConstructorHelpers::FObjectFinder<UStaticMesh> Sphere(
        TEXT("/Engine/BasicShapes/Sphere.Sphere"));

    if (Cylinder.Succeeded())
    {
        TrunkMesh = Cylinder.Object;
        Forest->SetStaticMesh(TrunkMesh);
    }
    if (Sphere.Succeeded())
    {
        CanopyMesh = Sphere.Object;
        Canopy->SetStaticMesh(CanopyMesh);
    }
}

void ALostIslandIsland::OnConstruction(const FTransform& Transform)
{
    Super::OnConstruction(Transform);
    if (Terrain)
    {
        GenerateTerrain();
        GenerateForest();
    }
}

float ALostIslandIsland::GetBiomeNoise(float X, float Y) const
{
    const float Large = FMath::PerlinNoise2D(FVector2D(X * 0.00018f, Y * 0.00018f));
    const float Medium = FMath::PerlinNoise2D(FVector2D(X * 0.00063f + 19.f, Y * 0.00063f - 7.f));
    const float Fine = FMath::PerlinNoise2D(FVector2D(X * 0.0021f - 31.f, Y * 0.0021f + 13.f));
    return Large * 0.54f + Medium * 0.31f + Fine * 0.15f;
}

float ALostIslandIsland::GetHeight(float X, float Y) const
{
    const float Distance = FVector2D(X, Y).Length() / FMath::Max(IslandRadius, 1.f);
    const float Coast = FMath::Clamp((1.f - Distance) / FMath::Max(ShorelineWidth, 0.01f), 0.f, 1.f);
    const float ShoreProfile = FMath::SmoothStep(0.f, 1.f, Coast);
    const float Broad = GetBiomeNoise(X, Y);
    const float RidgeNoise = FMath::Abs(FMath::PerlinNoise2D(FVector2D(X * 0.00012f, Y * 0.00012f)));
    const float Ridge = FMath::Pow(FMath::Clamp(1.f - RidgeNoise, 0.f, 1.f), 3.2f);
    const float MountainMask = FMath::SmoothStep(0.22f, 0.86f, Distance + Broad * 0.24f);
    const float Hills = 0.18f + Broad * 0.20f + Ridge * MountainMask * 0.55f;
    const float Detail = FMath::PerlinNoise2D(FVector2D(X * 0.0037f, Y * 0.0037f)) * 0.025f;
    return ShoreProfile * HeightScale * FMath::Max(0.035f, Hills + Detail);
}

void ALostIslandIsland::GenerateTerrain()
{
    const int32 N = FMath::Clamp(GridResolution, 32, 256);
    const float Step = (IslandRadius * 2.f) / N;

    TArray<FVector> Vertices;
    TArray<int32> Triangles;
    TArray<FVector2D> UVs;
    TArray<FVector> Normals;
    TArray<FProcMeshTangent> Tangents;
    TArray<FColor> Colors;

    const int32 VertexCount = (N + 1) * (N + 1);
    Vertices.Reserve(VertexCount);
    UVs.Reserve(VertexCount);
    Colors.Reserve(VertexCount);
    Triangles.Reserve(N * N * 6);

    for (int32 Y = 0; Y <= N; ++Y)
    {
        for (int32 X = 0; X <= N; ++X)
        {
            const float WorldX = -IslandRadius + X * Step;
            const float WorldY = -IslandRadius + Y * Step;
            const float Height = GetHeight(WorldX, WorldY);
            const float Elevation = FMath::Clamp(Height / FMath::Max(HeightScale, 1.f), 0.f, 1.f);
            const float Noise = GetBiomeNoise(WorldX, WorldY);

            Vertices.Add(FVector(WorldX, WorldY, Height));
            UVs.Add(FVector2D((float)X / N * 18.f, (float)Y / N * 18.f));

            // Vertex colors are useful as masks for a layered landscape material.
            const float SandMask = 1.f - FMath::SmoothStep(0.075f, 0.19f, Elevation);
            const float RockMask = FMath::SmoothStep(0.61f, 0.9f, Elevation);
            const uint8 R = (uint8)FMath::Clamp(70.f + RockMask * 55.f + Noise * 12.f, 0.f, 255.f);
            const uint8 G = (uint8)FMath::Clamp(104.f + SandMask * 75.f + Noise * 10.f, 0.f, 255.f);
            const uint8 B = (uint8)FMath::Clamp(57.f + RockMask * 28.f + SandMask * 36.f, 0.f, 255.f);
            Colors.Add(FColor(R, G, B, (uint8)(SandMask * 255.f)));
        }
    }

    for (int32 Y = 0; Y < N; ++Y)
    {
        for (int32 X = 0; X < N; ++X)
        {
            const int32 A = Y * (N + 1) + X;
            const int32 B = A + 1;
            const int32 C = A + N + 1;
            const int32 D = C + 1;
            Triangles.Add(A); Triangles.Add(C); Triangles.Add(B);
            Triangles.Add(B); Triangles.Add(C); Triangles.Add(D);
        }
    }

    Terrain->ClearAllMeshSections();
    Terrain->CreateMeshSection(0, Vertices, Triangles, Normals, UVs, Colors, Tangents, true);
    Terrain->SetCollisionEnabled(ECollisionEnabled::QueryAndPhysics);

    if (TerrainMaterial)
    {
        Terrain->SetMaterial(0, TerrainMaterial);
    }
}

void ALostIslandIsland::GenerateForest()
{
    if (!Forest || !Canopy || !Forest->GetStaticMesh() || !Canopy->GetStaticMesh())
    {
        return;
    }

    Forest->ClearInstances();
    Canopy->ClearInstances();

    FRandomStream Random(82471);
    for (int32 Index = 0; Index < FMath::Max(0, TreeCount); ++Index)
    {
        const float Angle = Random.FRandRange(0.f, 2.f * PI);
        const float Radius = FMath::Sqrt(Random.FRandRange(0.08f, 0.84f)) * IslandRadius * 0.83f;
        const float X = FMath::Cos(Angle) * Radius;
        const float Y = FMath::Sin(Angle) * Radius;
        const float Height = GetHeight(X, Y);
        const float Elevation = Height / FMath::Max(HeightScale, 1.f);
        const float SlopeProbe = FMath::Abs(GetHeight(X + 150.f, Y) - GetHeight(X - 150.f, Y));

        // Keep vegetation off the beach, summit rock and steep cliff faces.
        if (Elevation < 0.14f || Elevation > 0.72f || SlopeProbe > 260.f)
        {
            continue;
        }

        const float Scale = Random.FRandRange(0.72f, 1.48f);
        const FRotator Rotation(0.f, Random.FRandRange(0.f, 360.f), 0.f);
        const FVector TrunkScale(0.12f * Scale, 0.12f * Scale, 1.55f * Scale);
        const FVector CanopyScale(0.95f * Scale, 0.9f * Scale, 1.35f * Scale);

        Forest->AddInstance(FTransform(Rotation, FVector(X, Y, Height + 150.f * Scale), TrunkScale));
        Canopy->AddInstance(FTransform(Rotation, FVector(X, Y, Height + 420.f * Scale), CanopyScale));
    }
}
