# pedro/procedures/TwoWheelTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/TwoWheelTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru localizatorul cu două poduri și IMU. Nu este înregistrat în `Tuning` (fișier generat pentru bibliotecă, nefolosit pe robotul actual).

## Date/Stare
- Nume implicite: pod înainte `lf`, pod strafe `rr`, IMU `imu`; logo `UP`, USB `BACKWARD`.
- Intrări: distanța de împins (implicit 48 in) și metoda de offset-uri (`AUTOMATIC` / `MANUAL`).
- Subclase-proceduri: `TwoWheelForwardResolution`, `TwoWheelStrafeResolution`, `TwoWheelForwardDirection`, `TwoWheelStrafeDirection`, `TwoWheelOffsets`.
- `TwoWheelSetup` — ține numele și orientarea IMU.

## Comportament
- Cere numele podurilor, IMU-ului, orientarea hub-ului și distanța de împins.
- Măsoară rezoluția podului înainte (împingere înainte) și a podului strafe (împingere la stânga).
- Măsoară direcțiile: împingere înainte/la stânga de minim 5 in; eroare sub 5 in. Întoarce `true` dacă axa e negativă (pod inversat).
- Offset-urile: `AUTOMATIC` cu `AutoOffsets` doar dacă există `drivetrainFunction`; altfel `TwoWheelOffsets` (rotire manuală ~180°).
- Dacă rezoluția măsurată e zero, tunerul se oprește cu mesaj de eroare.
- La final scrie rezultatele și codul Java pentru `TwoWheelConfig`.

## API public
- `TwoWheelTuner()`, `TwoWheelTuner(Function<HardwareMap, Drivetrain>)`.

## Dependențe
`TwoWheelConfig`, `TwoWheelLocalizer`, `Encoder`, `RevHubIMU`, `RevHubOrientationOnRobot`, `AutoOffsets`, `Drivetrain`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Pentru a-l folosi, adaugă un `@Tuner` în `Tuning`; dă-i `Drivetrain` doar dacă vrei offset-uri automate.
- Orientarea IMU (logo/USB) trebuie să fie corectă.
- Ordinea pașilor: rezoluție → direcție → offset-uri.
