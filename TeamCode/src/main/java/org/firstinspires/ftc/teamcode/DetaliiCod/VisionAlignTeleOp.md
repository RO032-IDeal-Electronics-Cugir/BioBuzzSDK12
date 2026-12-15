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
  - **Gamepad 1**: stick stânga = drive, L2 = rotire stânga, R2 = rotire dreapta, `share` comută modul field/robot centric;
  - **Gamepad 1**: DPad sus = ridicare bară intake, DPad jos = coborâre bară intake;
  - **Gamepad 1**: Cross = pornire/oprire intake (blochează opritorul), Triunghi = pornire/oprire colectare flori (`collectFlowerON` coboară bara și pornește intake-ul, `collectFlowerOFF` ridică bara și oprește intake-ul);
  - **Gamepad 1**: stick dreapta (Y) = intake manual, doar cât timp modul intake e `OFF` și nu rulează salva. Sus = trage înăuntru, jos = scoate. Deadzone 0.05. Când intake-ul e pornit din Cross/Triunghi, stick-ul e ignorat;
  - **Gamepad 2**: R1 = shooting cu salvă (`toggleSalvo`), L2 = deschidere/închidere opritor salvă;
  - **Gamepad 2**: Triunghi = turelă AUTO_AIM, Pătrat = turelă MANUAL, Circle = resetare turelă la 0 grade (encoder + țintă 0), Cross = LOCK_FORWARD;
  - **Gamepad 2**: în MANUAL, stick dreapta mișcă turela; altfel DPad sus/jos schimbă RPM cu 100;
  - **Gamepad 2**: L1 — `resetHeading()`.

## Dependențe
`RobotOpMode`, `Robot`, `VisionAlignCommand`, `PDController`, `ShootSalvoCommand`, `TurretSubsystem`, `IntakeSubsystem`, `FindingBallConfig`, `TurretConfig`, `Alliance`.

## Ce trebuie verificat la modificare
- Alinierea pe bilă **nu** e activă în `loop()`; drivetrain-ul e condus direct. Programează `visionAlignCommand.build()` dacă vrei auto-align.
- Intake-ul nu ascultă comenzi în timpul salvei (`isSalvoRunning()`). După salvă, modul intake rămâne cel dinainte.
- L2 de pe gamepad 2 are detecție de front (`gateTriggerPrevPressed`), ca un trigger ținut apăsat să nu comute opritorul de mai multe ori.
- Circle (gamepad 2) resetează encoderul turelei la 0 pentru `getTurretAngleDeg()`. Poziția fizică a turelei trebuie să fie pe centru când apeși.
- `updateTelemetry(MATCH)` e apelat la sfârșitul lui `loop()`.
