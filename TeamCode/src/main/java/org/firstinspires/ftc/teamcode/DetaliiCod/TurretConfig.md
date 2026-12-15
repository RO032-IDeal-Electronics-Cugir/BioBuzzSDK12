# TurretConfig.java

**Fișier:** `org/firstinspires/ftc/teamcode/configurables/TurretConfig.java`

## Rol
Geometria terenului și a turelei: coordonatele coșurilor, pozițiile de start, limitele mecanice și câștigurile PD.

## Grupe de valori
- **Coșuri (inchi):** `RED_GOAL_BOTTOM_X/Y` (58, 58), `RED_GOAL_TOP_X/Y` (58, 84), `BLUE_GOAL_BOTTOM_X/Y` (84, 58), `BLUE_GOAL_TOP_X/Y` (84, 84).
- **Start:** `RED_START_X/Y/HEADING_DEG` (58, 8, 90), `BLUE_START_*` (84, 8, 90).
- **Turelă:** `TURRET_OFFSET_Y_CM` (-10), `TICKS_PER_TURRET_REV` (24576), `MIN_LIMIT_DEG` (-100) / `MAX_LIMIT_DEG` (100).
- **Sensuri:** `INVERT_ENCODER`, `INVERT_SERVO`, `ENABLED_IN_INIT`.
- **Alegere coș:** `MIDLINE_Y` (71), `HYSTERESIS_MARGIN` (5).
- **PD:** `P_GAIN` (0.03), `D_GAIN` (0.001), `TOLERANCE_DEG` (1.0).
- **Distanță shooter:** `MIN_DISTANCE_INCHES` (24), `MAX_DISTANCE_INCHES` (120), `MIN/MAX_SHOOTER_POWER`.

## Dependențe
Folosit de `TurretSubsystem`, `AutoOpMode`, `VisionAlignTeleOp`, `ShooterTuningTeleOp`, `ShooterSubsystem`.

## Ce trebuie verificat la modificare
- Coordonatele coșurilor și pozițiile de start trebuie să corespundă terenului real.
- `INVERT_SERVO` / `INVERT_ENCODER` schimbă semnul mișcării; verifică pe robot.
- `MIN/MAX_SHOOTER_POWER` nu mai sunt folosite (controlul e pe RPM) — de curățat dacă nu mai trebuie.
