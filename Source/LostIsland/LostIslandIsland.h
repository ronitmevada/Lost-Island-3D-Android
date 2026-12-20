#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "LostIslandIsland.generated.h"

class UProceduralMeshComponent;
class UInstancedStaticMeshComponent;
class UStaticMesh;
class UMaterialInterface;

/**
 * Runtime island blockout for Lost Island.
 *
 * For production visuals, assign authored PBR terrain materials and foliage
 * meshes in the editor. The generated mesh is intended as a scalable
 * foundation, not a replacement for a sculpted Nanite landscape.
 */
UCLASS()
class LOSTISLAND_API ALostIslandIsland : public AActor
{
    GENERATED_BODY()
public:
    ALostIslandIsland();
    virtual void OnConstruction(const FTransform& Transform) override;

    UPROPERTY(VisibleAnywhere, Category="Island")
    TObjectPtr<UProceduralMeshComponent> Terrain;

    UPROPERTY(VisibleAnywhere, Category="Island")
    TObjectPtr<UInstancedStaticMeshComponent> Forest;

    UPROPERTY(VisibleAnywhere, Category="Island")
    TObjectPtr<UInstancedStaticMeshComponent> Canopy;

    UPROPERTY(EditAnywhere, Category="Island|Terrain", meta=(ClampMin="32", ClampMax="256"))
    int32 GridResolution = 160;

    UPROPERTY(EditAnywhere, Category="Island|Terrain", meta=(ClampMin="1000", ClampMax="20000"))
    float IslandRadius = 9000.f;

    UPROPERTY(EditAnywhere, Category="Island|Terrain")
    float HeightScale = 1550.f;

    UPROPERTY(EditAnywhere, Category="Island|Terrain")
    float ShorelineWidth = 0.16f;

    UPROPERTY(EditAnywhere, Category="Island|Vegetation")
    int32 TreeCount = 520;

    UPROPERTY(EditAnywhere, Category="Island|Vegetation")
    TObjectPtr<UStaticMesh> TrunkMesh;

    UPROPERTY(EditAnywhere, Category="Island|Vegetation")
    TObjectPtr<UStaticMesh> CanopyMesh;

    UPROPERTY(EditAnywhere, Category="Island|Materials")
    TObjectPtr<UMaterialInterface> TerrainMaterial;

    UPROPERTY(EditAnywhere, Category="Island|Materials")
    TObjectPtr<UMaterialInterface> SandMaterial;

    UPROPERTY(EditAnywhere, Category="Island|Materials")
    TObjectPtr<UMaterialInterface> RockMaterial;

protected:
    void GenerateTerrain();
    void GenerateForest();
    float GetHeight(float X, float Y) const;
    float GetBiomeNoise(float X, float Y) const;
};
