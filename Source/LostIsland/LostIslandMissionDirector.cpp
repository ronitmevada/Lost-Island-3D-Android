#include "LostIslandMissionDirector.h"
#include "LostIslandEnemy.h"
#include "Engine/World.h"
#include "EngineUtils.h"

ALostIslandMissionDirector::ALostIslandMissionDirector()
{
    PrimaryActorTick.bCanEverTick=true;
}
void ALostIslandMissionDirector::Tick(float DeltaSeconds)
{
    Super::Tick(DeltaSeconds);
    if(!bMissionStarted) return;
    int32 Alive=0;
    for(TActorIterator<ALostIslandEnemy> It(GetWorld());It;++It) ++Alive;
    EnemiesRemaining=Alive;
}
void ALostIslandMissionDirector::StartMission(int32 Level)
{
    if(!EnemyClass || !GetWorld()) return;
    bMissionStarted=true;
    EnemiesRemaining=0;
    const int32 Count=FMath::Clamp(EnemiesToSpawn+FMath::Max(0,Level-1)*3,1,30);
    FRandomStream Random(Level*197+41);
    for(int32 I=0;I<Count;++I)
    {
        const float Angle=2.f*PI*I/Count+Random.FRandRange(-0.25f,0.25f);
        const float Radius=Random.FRandRange(SpawnRadius*0.55f,SpawnRadius);
        const FVector Location=GetActorLocation()+FVector(FMath::Cos(Angle)*Radius,FMath::Sin(Angle)*Radius,500.f);
        FActorSpawnParameters Params;
        Params.SpawnCollisionHandlingOverride=ESpawnActorCollisionHandlingMethod::AdjustIfPossibleButAlwaysSpawn;
        if(ALostIslandEnemy* Enemy=GetWorld()->SpawnActor<ALostIslandEnemy>(EnemyClass,Location,FRotator::ZeroRotator,Params))
        {
            Enemy->MaxHealth=100.f+FMath::Max(0,Level-1)*20.f;
            Enemy->Health=Enemy->MaxHealth;
            ++EnemiesRemaining;
        }
    }
}
