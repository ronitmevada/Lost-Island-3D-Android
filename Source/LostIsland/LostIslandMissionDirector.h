#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "LostIslandMissionDirector.generated.h"

class ALostIslandEnemy;
UCLASS()
class LOSTISLAND_API ALostIslandMissionDirector : public AActor
{
    GENERATED_BODY()
public:
    ALostIslandMissionDirector();
    virtual void Tick(float DeltaSeconds) override;
    UPROPERTY(EditAnywhere, Category="Mission") TSubclassOf<ALostIslandEnemy> EnemyClass;
    UPROPERTY(EditAnywhere, Category="Mission", meta=(ClampMin="1",ClampMax="30")) int32 EnemiesToSpawn=8;
    UPROPERTY(EditAnywhere, Category="Mission") float SpawnRadius=6500.f;
    UPROPERTY(BlueprintReadOnly, Category="Mission") int32 EnemiesRemaining=0;
    UFUNCTION(BlueprintCallable, Category="Mission") void StartMission(int32 Level=1);
    UFUNCTION(BlueprintCallable, Category="Mission") bool IsMissionComplete() const { return bMissionStarted && EnemiesRemaining<=0; }
protected:
    bool bMissionStarted=false;
};
