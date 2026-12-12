# VisionAlignTeleOp.java

**Fișier:** `org/firstinspires/ftc/teamcode/opmodes/VisionAlignTeleOp.java`

## Rol
OpMode-ul principal de meci. Conduce șasiul, controlează intake-ul, lansează salve, comută modurile turelei și arată telemetria live.

## Date/Stare
- `pdController` — PD pentru aliniere, reîncărcat din `FindingBallConfig` la fiecare `loop()`.
- `visionAlignCommand` — comanda de aliniere (creată în INIT).

## Comportament
- `init()`: creează PD-ul și comanda, ridică bara, aplică poziția anterioară sau poziția de start după alianță. `isAllianceSelected = false` aici.
- `init_loop()`: L1 = RED, R1 = BLUE (schimbă și poziția de start), apoi telemetrie `INIT`.
- `start()`: activează auto-aim pentru shooter și, dacă alianța nu e selectată, pune turela pe `LOCK_FORWARD`.
- `loop()`:
  - drive cu stick stânga + triggere, `share` comută modul;
  - DPad sus/jos — bară intake;
  - R1 (gamepad 2) — toggle salvă;
  - fără salvă: L1/L2 = intake + opritor blocat; L1 (gamepad 1) = reverse scurt; Circle (gamepad 1) = reverse;
  - turelă: Cross = AUTO_AIM, Pătrat = LOCK_FORWARD, Circle = MANUAL;
  - în MANUAL: DPad stânga/dreapta mișcă turela; altfel DPad sus/jos schimbă RPM cu 100;
  - Triunghi — `resetHeading()`.

## Dependențe
`RobotOpMode`, `Robot`, `VisionAlignCommand`, `PDController`, `ShootSalvoCommand`, `TurretSubsystem`, `FindingBallConfig`, `TurretConfig`, `Alliance`.

## Ce trebuie verificat la modificare
- Alinierea pe bilă **nu** e activă în `loop()`; drivetrain-ul e condus direct. Programează `visionAlignCommand.build()` dacă vrei auto-align.
- Ordinea de prioritate intake: salvă > L1/L2 > reverse scurt > reverse > stop.
- `updateTelemetry(MATCH)` e apelat la sfârșitul lui `loop()`.
