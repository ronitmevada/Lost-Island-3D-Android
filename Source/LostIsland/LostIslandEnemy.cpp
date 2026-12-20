#include "LostIslandEnemy.h"
#include "AIController.h"
#include "LostIslandCharacter.h"
#include "GameFramework/CharacterMovementComponent.h"
#include "Kismet/GameplayStatics.h"
#include "Components/CapsuleComponent.h"

ALostIslandEnemy::ALostIslandEnemy()
{
    PrimaryActorTick.bCanEverTick=true;
    AutoPossessAI=EAutoPossessAI::PlacedInWorldOrSpawned;
    GetCharacterMovement()->MaxWalkSpeed=310.f;
    GetCharacterMovement()->bOrientRotationToMovement=true;
    GetCapsuleComponent()->SetCapsuleSize(48.f,100.f);
}
void ALostIslandEnemy::BeginPlay()
{
    Super::BeginPlay();
    Health=MaxHealth;
}
void ALostIslandEnemy::Tick(float DeltaSeconds)
{
    Super::Tick(DeltaSeconds);
    AttackCooldown=FMath::Max(0.f,AttackCooldown-DeltaSeconds);
    APawn* Player=UGameplayStatics::GetPlayerPawn(this,0);
    if(!Player) return;
    const float Distance=FVector::Dist(GetActorLocation(),Player->GetActorLocation());
    if(Distance>DetectionRange) return;
    if(Distance>AttackRange) { if(AAIController* AI=Cast<AAIController>(GetController())) AI->MoveToActor(Player,80.f); }
    else if(AttackCooldown<=0.f) AttackPlayer(Player);
}
void ALostIslandEnemy::AttackPlayer(AActor* Player)
{
    if(ALostIslandCharacter* Character=Cast<ALostIslandCharacter>(Player))
        Character->ApplyDamage(AttackDamage);
    AttackCooldown=AttackInterval;
}
float ALostIslandEnemy::TakeDamage(float DamageAmount,FDamageEvent const& DamageEvent,AController* EventInstigator,AActor* DamageCauser)
{
    const float Applied=Super::TakeDamage(DamageAmount,DamageEvent,EventInstigator,DamageCauser);
    Health=FMath::Max(0.f,Health-DamageAmount);
    if(Health<=0.f)
    {
        if(ALostIslandCharacter* Shooter=Cast<ALostIslandCharacter>(DamageCauser)) Shooter->Score+=100;
        Destroy();
    }
    return Applied;
}
