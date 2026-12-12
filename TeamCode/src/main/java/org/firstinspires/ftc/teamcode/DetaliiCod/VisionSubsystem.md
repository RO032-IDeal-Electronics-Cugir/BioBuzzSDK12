# VisionSubsystem.java

**Fișier:** `org/firstinspires/ftc/teamcode/subsystems/VisionSubsystem.java`

## Rol
Interfața cu Limelight 3A. Ține ultimul rezultat, filtrează `tx`/`ty` cu medie exponențială (EMA), comută între pipeline-ul de coș (AprilTags) și cel de bile.

## Date/Stare
- `GOAL_PIPELINE = 0`, `BALL_PIPELINE = 1` — indexele pipeline-urilor.
- `latestResult` — ultimul `LLResult`; `limelight` poate fi `null` dacă nu e conectat.
- `filteredTx`, `filteredTy`, `isFilterInitialized` — starea filtrului EMA.

## API public
- `update()` — citește rezultatul și actualizează filtrul; îl resetează când nu există țintă.
- `hasTarget()`, `getTargetX()`, `getTargetY()`, `getFilteredTargetX()`, `getFilteredTargetY()`, `resetFilter()`.
- `getDistanceToTargetCm()` — distanță din unghiul `ty` și geometria camerei.
- `getBotPose()` — poziția robotului din AprilTags (poate fi `null`).
- `setPipeline`, `getPipeline`, `switchToBallPipeline`, `switchToGoalPipeline`, `getLimelight`.
- `periodic()`, `printTelemetry(telemetry, level)`.

## Dependențe
`FindingBallConfig` (`VISION_ALPHA`, înălțimi cameră/bilă, pitch cameră), `Limelight3A` pe numele `limelight`.

## Ce trebuie verificat la modificare
- `VISION_ALPHA` mic = filtru mai lent, dar mai stabil. Valori sub 0.01 sunt limitate la 0.01.
- Schimbarea pipeline-ului resetează filtrul (vezi `setPipeline`).
- `VisionAlignCommand` depinde de `getFilteredTargetX()` pentru eroare.
