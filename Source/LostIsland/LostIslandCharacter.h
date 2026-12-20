#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Character.h"
#include "LostIslandCharacter.generated.h"

class USpringArmComponent;
class UCameraComponent;
class UStaticMeshComponent;

UCLASS()
class LOSTISLAND_API ALostIslandCharacter : public ACharacter
{
    GENERATED_BODY()
public:
    ALostIslandCharacter();
    virtual void SetupPlayerInputComponent(UInputComponent* PlayerInputComponent) override;
    virtual void Tick(float DeltaSeconds) override;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Camera")
    TObjectPtr<USpringArmComponent> CameraBoom;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Camera")
    TObjectPtr<UCameraComponent> FollowCamera;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Weapon")
    TObjectPtr<UStaticMeshComponent> WeaponPlaceholder;

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Combat")
    float WeaponDamage = 35.f;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Combat")
    float WeaponRange = 12000.f;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Combat")
    int32 MagazineSize = 30;
    UPROPERTY(BlueprintReadOnly, Category="Combat")
    int32 AmmoInMagazine = 30;
    UPROPERTY(BlueprintReadOnly, Category="Combat")
    int32 ReserveAmmo = 120;
    UPROPERTY(BlueprintReadOnly, Category="Player")
    float Health = 100.f;
    UPROPERTY(BlueprintReadOnly, Category="Player")
    int32 Score = 0;

    UFUNCTION(BlueprintCallable, Category="Combat") void FireWeapon();
    UFUNCTION(BlueprintCallable, Category="Combat") void ReloadWeapon();
    UFUNCTION(BlueprintCallable, Category="Player") void SetSprinting(bool bEnabled);
    UFUNCTION(BlueprintCallable, Category="Player") void ApplyDamage(float Amount);
protected:
    virtual void BeginPlay() override;
    void MoveForward(float Value);
    void MoveRight(float Value);
    void TurnCamera(float Value);
    void LookCamera(float Value);
    void StartFire();
    void StartJump();
    void StopJump();
    void StartSprint();
    void StopSprint();
    FTimerHandle ReloadTimer;
    bool bIsReloading = false;
};
