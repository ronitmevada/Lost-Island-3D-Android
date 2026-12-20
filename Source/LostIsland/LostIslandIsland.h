#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "LostIslandIsland.generated.h"

class UProceduralMeshComponent;
class UInstancedStaticMeshComponent;

UCLASS()
class LOSTISLAND_API ALostIslandIsland : public AActor
{
    GENERATED_BODY()
public:
    ALostIslandIsland();
    virtual void OnConstruction(const FTransform& Transform) override;
    UPROPERTY(VisibleAnywhere, Category="Island") TObjectPtr<UProceduralMeshComponent> Terrain;
    UPROPERTY(VisibleAnywhere, Category="Island") TObjectPtr<UInstancedStaticMeshComponent> Forest;
    UPROPERTY(EditAnywhere, Category="Island", meta=(ClampMin="32", ClampMax="256")) int32 GridResolution=128;
    UPROPERTY(EditAnywhere, Category="Island", meta=(ClampMin="1000", ClampMax="20000")) float IslandRadius=9000.f;
    UPROPERTY(EditAnywhere, Category="Island") float HeightScale=1250.f;
    UPROPERTY(EditAnywhere, Category="Island") int32 TreeCount=420;
protected:
    void GenerateTerrain();
    void GenerateForest();
    float GetHeight(float X, float Y) const;
};
