#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Character.h"
#include "LostIslandEnemy.generated.h"

UCLASS()
class LOSTISLAND_API ALostIslandEnemy : public ACharacter
{
    GENERATED_BODY()
public:
    ALostIslandEnemy();
    virtual void Tick(float DeltaSeconds) override;
    virtual float TakeDamage(float DamageAmount, FDamageEvent const& DamageEvent, AController* EventInstigator, AActor* DamageCauser) override;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Enemy") float MaxHealth=100.f;
    UPROPERTY(BlueprintReadOnly, Category="Enemy") float Health=100.f;
    UPROPERTY(EditAnywhere, Category="Enemy") float DetectionRange=4200.f;
    UPROPERTY(EditAnywhere, Category="Enemy") float AttackRange=220.f;
    UPROPERTY(EditAnywhere, Category="Enemy") float AttackDamage=8.f;
    UPROPERTY(EditAnywhere, Category="Enemy") float AttackInterval=1.25f;
protected:
    virtual void BeginPlay() override;
    float AttackCooldown=0.f;
    void AttackPlayer(AActor* Player);
};
