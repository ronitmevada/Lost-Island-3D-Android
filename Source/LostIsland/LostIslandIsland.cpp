#include "LostIslandIsland.h"
#include "ProceduralMeshComponent.h"
#include "Components/InstancedStaticMeshComponent.h"
#include "UObject/ConstructorHelpers.h"

ALostIslandIsland::ALostIslandIsland()
{
    PrimaryActorTick.bCanEverTick=false;
    Terrain=CreateDefaultSubobject<UProceduralMeshComponent>(TEXT("IslandTerrain"));
    RootComponent=Terrain;
    Terrain->bUseAsyncCooking=true;
    Terrain->SetCollisionProfileName(TEXT("BlockAll"));
    Forest=CreateDefaultSubobject<UInstancedStaticMeshComponent>(TEXT("ForestInstances"));
    Forest->SetupAttachment(RootComponent);
    static ConstructorHelpers::FObjectFinder<UStaticMesh> TreeTrunk(TEXT("/Engine/BasicShapes/Cylinder.Cylinder"));
    if(TreeTrunk.Succeeded()) Forest->SetStaticMesh(TreeTrunk.Object);
}
void ALostIslandIsland::OnConstruction(const FTransform& Transform)
{
    Super::OnConstruction(Transform);
    GenerateTerrain();
    GenerateForest();
}
float ALostIslandIsland::GetHeight(float X,float Y) const
{
    const float R=FVector2D(X,Y).Length()/IslandRadius;
    const float Coast=FMath::Clamp((1.f-R)*3.8f,0.f,1.f);
    const float Broad=FMath::Sin(X*0.00042f+0.7f)*FMath::Cos(Y*0.00037f-0.4f);
    const float Detail=FMath::Sin(X*0.0011f)*FMath::Sin(Y*0.0013f)*0.22f;
    const float Ridge=FMath::Max(0.f,FMath::Sin(X*0.00019f+Y*0.00013f))*0.45f;
    return (Coast*Coast)*(HeightScale*(0.28f+Broad*0.18f+Detail+Ridge));
}
void ALostIslandIsland::GenerateTerrain()
{
    const int32 N=FMath::Clamp(GridResolution,32,256);
    const float Step=(IslandRadius*2.f)/N;
    TArray<FVector> V; TArray<int32> T; TArray<FVector2D> UV; TArray<FVector> Normals; TArray<FProcMeshTangent> Tangents; TArray<FColor> Colors;
    V.Reserve((N+1)*(N+1)); UV.Reserve((N+1)*(N+1)); Colors.Reserve((N+1)*(N+1));
    for(int32 Y=0;Y<=N;++Y) for(int32 X=0;X<=N;++X)
    {
        const float WX=-IslandRadius+X*Step, WY=-IslandRadius+Y*Step;
        const float H=GetHeight(WX,WY);
        V.Add(FVector(WX,WY,H));
        UV.Add(FVector2D((float)X/N*12.f,(float)Y/N*12.f));
        const float Elev=FMath::Clamp(H/HeightScale,0.f,1.f);
        Colors.Add(Elev<0.13f?FColor(194,177,128):Elev>0.72f?FColor(115,112,105):FColor(74,116,66));
    }
    for(int32 Y=0;Y<N;++Y) for(int32 X=0;X<N;++X)
    {
        const int32 A=Y*(N+1)+X, B=A+1, C=A+N+1, D=C+1;
        T.Add(A); T.Add(C); T.Add(B); T.Add(B); T.Add(C); T.Add(D);
    }
    Terrain->CreateMeshSection(0,V,T,Normals,UV,Colors,Tangents,true);
    Terrain->SetCollisionEnabled(ECollisionEnabled::QueryAndPhysics);
}
void ALostIslandIsland::GenerateForest()
{
    if(!Forest || !Forest->GetStaticMesh()) return;
    Forest->ClearInstances();
    FRandomStream Rng(82471);
    for(int32 I=0;I<TreeCount;++I)
    {
        const float A=Rng.FRandRange(0.f,2.f*PI), R=FMath::Sqrt(Rng.FRandRange(0.12f,0.82f))*IslandRadius*0.86f;
        const float X=FMath::Cos(A)*R, Y=FMath::Sin(A)*R, H=GetHeight(X,Y);
        if(H<HeightScale*0.12f || H>HeightScale*0.78f) continue;
        const float S=Rng.FRandRange(0.65f,1.65f);
        Forest->AddInstance(FTransform(FRotator(0,Rng.FRandRange(0,360),0),FVector(X,Y,H+110.f*S),FVector(0.22f*S,0.22f*S,1.5f*S)));
    }
}
