# TurretSubsystem.java

**Fișier:** `org/firstinspires/ftc/teamcode/subsystems/TurretSubsystem.java`

## Rol
Turela: un `CRServo` condus cu controller PD și un encoder separat. Calculează unghiul și distanța până la coș, alege coșul (sus/jos) și țintește automat, blochează în față sau merge manual.

## Date/Stare
- `Mode` — `AUTO_AIM`, `LOCK_FORWARD`, `MANUAL`.
- `TargetGoal` — `BOTTOM`, `TOP`; schimbarea se face cu histerezis față de `MIDLINE_Y`.
- `isOpModeActive` — blochează mișcarea în INIT dacă `ENABLED_IN_INIT` e `false`.
- `manualTargetAngleDeg`, `lastError`, `lastTimeNano` — stare pentru PD.
- `currentDistanceInches`, `currentTargetAngleDeg`, `currentServoPower` — valori pentru telemetrie.

## API public
- Setări: `setFollower`, `setDrivetrain`, `setAlliance`, `setMode`, `setOpModeActive`.
- Citiri: `getMode`, `getCurrentGoal`, `getCurrentDistanceInches`, `getCurrentTargetAngleDeg`, `getTurretAngleDeg`.
- `isAimed(toleranceDeg)` — `true` când diferența dintre unghiul țintă curent și unghiul real e în toleranță. Folosit înainte de salvare, ca bila să nu plece cât timp turela se rotește.
- Manual: `setManualTargetAngleDeg`, `adjustManualAngle`.
- `resetEncoder()` — resetează encoderul la 0 (turela drept înainte).
- `periodic()` — bucla principală: poziție robot → poziție turelă → alegere coș → unghi țintă → PD → putere servo.
- `printTelemetry(telemetry, level)`.

## Dependențe
`TurretConfig`, `Alliance`, `DrivetrainSubsystem` (sau `Follower`), `CRServo` `turretServo`, encoder pe portul `bl`.

## Ce trebuie verificat la modificare
- Encoderul folosește portul motorului `bl`; dacă schimbi șasiul, schimbă și aici.
- „Smart Cable Unwinding”: unghiul țintă e mutat cu ±360° cât timp rămâne în limite — logica trebuie păstrată când modifici PID-ul.
- `TICKS_PER_TURRET_REV` (24576) și `TURRET_OFFSET_Y_CM` (-10 cm) sunt calibrate fizic.
- `Robot.periodic()` citește `getCurrentDistanceInches()` când modul e `AUTO_AIM`.
