#include "LostIslandGameMode.h"
#include "LostIslandCharacter.h"
#include "GameFramework/PlayerController.h"

ALostIslandGameMode::ALostIslandGameMode()
{
    DefaultPawnClass = ALostIslandCharacter::StaticClass();
    PlayerControllerClass = APlayerController::StaticClass();
}
