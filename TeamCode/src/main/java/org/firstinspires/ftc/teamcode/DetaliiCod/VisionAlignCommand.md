# VisionAlignCommand.java

**Fișier:** `org/firstinspires/ftc/teamcode/commands/VisionAlignCommand.java`

## Rol
Aliniază robotul pe o bilă văzută de Limelight, cu un controller PD pe eroarea `tx`. Folosește pipeline-ul de bile cât timp rulează.

## Date/Stare
- `robot` — referință la `Robot`.
- `pdController` — controllerul PD primit din exterior (OpMode-ul îl configurează).

## API public
- `start()` — resetează PD-ul și filtrul, comută pe `BALL_PIPELINE`.
- `execute()` / `execute(forward, strafe)` — calculează `turn` din `getFilteredTargetX()`; fără țintă, `turn = 0`.
- `isAligned()` — `true` când eroarea filtrată e în toleranță.
- `stop()` — revine pe `GOAL_PIPELINE`.
- `build()` — împachetează totul într-un `Command` Ivy (start / execute / done / end).

## Dependențe
`Robot`, `VisionSubsystem`, `PDController`, `FindingBallConfig`.

## Ce trebuie verificat la modificare
- `execute(forward, strafe)` apelează `drivetrain.drive(..., false)` — nu aplică `signedSquare` pe turn.
- Câștigurile PD se citesc la fiecare `loop()` în `VisionAlignTeleOp`, deci se pot regla din Panels.
- `VisionAlignTeleOp` creează comanda, dar în `loop()` conduce drivetrain-ul direct; dacă vrei aliniere automată, programează `build()`.
