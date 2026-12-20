#include "LostIslandCharacter.h"
#include "Camera/CameraComponent.h"
#include "GameFramework/SpringArmComponent.h"
#include "GameFramework/CharacterMovementComponent.h"
#include "Components/StaticMeshComponent.h"
#include "Kismet/GameplayStatics.h"
#include "DrawDebugHelpers.h"
#include "TimerManager.h"
#include "Engine/DamageEvents.h"

ALostIslandCharacter::ALostIslandCharacter()
{
    PrimaryActorTick.bCanEverTick = true;
    bUseControllerRotationYaw = false;
    GetCharacterMovement()->bOrientRotationToMovement = true;
    GetCharacterMovement()->RotationRate = FRotator(0.f, 560.f, 0.f);
    GetCharacterMovement()->MaxWalkSpeed = 480.f;
    GetCharacterMovement()->MaxWalkSpeedCrouched = 180.f;
    GetCharacterMovement()->JumpZVelocity = 520.f;
    GetCharacterMovement()->AirControl = 0.35f;

    CameraBoom = CreateDefaultSubobject<USpringArmComponent>(TEXT("CameraBoom"));
    CameraBoom->SetupAttachment(RootComponent);
    CameraBoom->TargetArmLength = 360.f;
    CameraBoom->SocketOffset = FVector(0.f, 65.f, 70.f);
    CameraBoom->bUsePawnControlRotation = true;
    CameraBoom->bEnableCameraLag = true;
    CameraBoom->CameraLagSpeed = 12.f;

    FollowCamera = CreateDefaultSubobject<UCameraComponent>(TEXT("FollowCamera"));
    FollowCamera->SetupAttachment(CameraBoom, USpringArmComponent::SocketName);
    FollowCamera->bUsePawnControlRotation = false;

    WeaponPlaceholder = CreateDefaultSubobject<UStaticMeshComponent>(TEXT("WeaponPlaceholder"));
    WeaponPlaceholder->SetupAttachment(GetMesh(), TEXT("hand_r"));
    WeaponPlaceholder->SetCollisionEnabled(ECollisionEnabled::NoCollision);
}

void ALostIslandCharacter::BeginPlay()
{
    Super::BeginPlay();
    AmmoInMagazine = MagazineSize;
}

void ALostIslandCharacter::Tick(float DeltaSeconds)
{
    Super::Tick(DeltaSeconds);
}

void ALostIslandCharacter::SetupPlayerInputComponent(UInputComponent* PlayerInputComponent)
{
    Super::SetupPlayerInputComponent(PlayerInputComponent);
    PlayerInputComponent->BindAxis("MoveForward", this, &ALostIslandCharacter::MoveForward);
    PlayerInputComponent->BindAxis("MoveRight", this, &ALostIslandCharacter::MoveRight);
    PlayerInputComponent->BindAxis("Turn", this, &ALostIslandCharacter::TurnCamera);
    PlayerInputComponent->BindAxis("LookUp", this, &ALostIslandCharacter::LookCamera);
    PlayerInputComponent->BindAction("Jump", IE_Pressed, this, &ALostIslandCharacter::StartJump);
    PlayerInputComponent->BindAction("Jump", IE_Released, this, &ALostIslandCharacter::StopJump);
    PlayerInputComponent->BindAction("Fire", IE_Pressed, this, &ALostIslandCharacter::StartFire);
    PlayerInputComponent->BindAction("Reload", IE_Pressed, this, &ALostIslandCharacter::ReloadWeapon);
    PlayerInputComponent->BindAction("Sprint", IE_Pressed, this, &ALostIslandCharacter::StartSprint);
    PlayerInputComponent->BindAction("Sprint", IE_Released, this, &ALostIslandCharacter::StopSprint);
}

void ALostIslandCharacter::MoveForward(float Value)
{
    if (Controller && FMath::Abs(Value) > KINDA_SMALL_NUMBER)
        AddMovementInput(FRotationMatrix(Controller->GetControlRotation()).GetUnitAxis(EAxis::X), Value);
}
void ALostIslandCharacter::MoveRight(float Value)
{
    if (Controller && FMath::Abs(Value) > KINDA_SMALL_NUMBER)
        AddMovementInput(FRotationMatrix(Controller->GetControlRotation()).GetUnitAxis(EAxis::Y), Value);
}
void ALostIslandCharacter::TurnCamera(float Value) { AddControllerYawInput(Value); }
void ALostIslandCharacter::LookCamera(float Value) { AddControllerPitchInput(Value); }
void ALostIslandCharacter::StartJump() { Jump(); }
void ALostIslandCharacter::StopJump() { StopJumping(); }
void ALostIslandCharacter::StartFire() { FireWeapon(); }
void ALostIslandCharacter::StartSprint() { SetSprinting(true); }
void ALostIslandCharacter::StopSprint() { SetSprinting(false); }

void ALostIslandCharacter::SetSprinting(bool bEnabled)
{
    GetCharacterMovement()->MaxWalkSpeed = bEnabled ? 760.f : 480.f;
}

void ALostIslandCharacter::FireWeapon()
{
    if (bIsReloading || AmmoInMagazine <= 0) { if (AmmoInMagazine <= 0) ReloadWeapon(); return; }
    --AmmoInMagazine;
    FVector EyeLocation;
    FRotator EyeRotation;
    if (!Controller) return;
    Controller->GetPlayerViewPoint(EyeLocation, EyeRotation);
    const FVector End = EyeLocation + EyeRotation.Vector() * WeaponRange;
    FHitResult Hit;
    FCollisionQueryParams Params(SCENE_QUERY_STAT(WeaponTrace), true, this);
    if (GetWorld()->LineTraceSingleByChannel(Hit, EyeLocation, End, ECC_Visibility, Params))
    {
        if (AActor* HitActor = Hit.GetActor())
        {
            UGameplayStatics::ApplyPointDamage(HitActor, WeaponDamage, EyeRotation.Vector(), Hit,
                Controller, this, UDamageType::StaticClass());
            Score += 10;
        }
    }
}

void ALostIslandCharacter::ReloadWeapon()
{
    if (bIsReloading || AmmoInMagazine >= MagazineSize || ReserveAmmo <= 0) return;
    bIsReloading = true;
    GetWorldTimerManager().SetTimer(ReloadTimer, [this]()
    {
        const int32 Needed = MagazineSize - AmmoInMagazine;
        const int32 Loaded = FMath::Min(Needed, ReserveAmmo);
        AmmoInMagazine += Loaded;
        ReserveAmmo -= Loaded;
        bIsReloading = false;
    }, 1.7f, false);
}

void ALostIslandCharacter::ApplyDamage(float Amount)
{
    Health = FMath::Clamp(Health - Amount, 0.f, 100.f);
    if (Health <= 0.f) DisableInput(nullptr);
}
