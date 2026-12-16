# pedro/procedures/ThreeWheelIMUTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/ThreeWheelIMUTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru localizatorul cu trei poduri și IMU. Nu este înregistrat în `Tuning` (fișier generat pentru bibliotecă, nefolosit pe robotul actual).

## Date/Stare
- Nume implicite: encodere `lf`, `rr`, `lr`; motoare `lf`, `lr`, `rf`, `rr`; IMU `imu`.
- Orientare implicită control hub: logo `UP`, USB `BACKWARD`.
- Subclase-proceduri: `ThreeWheelIMUResolution`, `ThreeWheelIMUOffsets`, `ThreeWheelIMUTurn`.
- Metode ajutătoare statice: `config(...)`, `localizer(...)`, `direction(...)`.

## Comportament
- Cere numele encoderelor, motoarelor, IMU-ului și orientarea hub-ului.
- Cere distanța de împins (implicit 48 in, trebuie pozitivă).
- Măsoară rezoluția și direcția fiecărui pod prin împingere dreaptă (stânga, dreapta, strafe); sub 50 ticks pasul e respins.
- `ThreeWheelIMUOffsets` — rotire de ~180° în jurul centrului pentru fiecare pod lateral; folosește IMU (`useIMU = true`). Aruncă eroare dacă podul stâng/drept apare pe partea greșită (orientare IMU greșită).
- `ThreeWheelIMUTurn` — rotire de 360° în sens trigonometric, fără IMU (`useIMU = false`), pentru `turnTicksToRadians`.
- Starea `ThreeWheelIMULocalizer.useIMU` este salvată și restaurată în `finally`.
- La măsurători, motoarele de șasiu sunt pe putere 0 și `FLOAT`, iar hub-urile pe bulk caching `AUTO`.
- La final scrie rezultatele și codul Java pentru `ThreeWheelIMUConfig`.

## API public
- `ThreeWheelIMUTuner()`.

## Dependențe
`ThreeWheelIMUConfig`, `ThreeWheelIMULocalizer`, `Encoder`, `RevHubIMU`, `RevHubOrientationOnRobot`, `AutoOffsets.turnOffset`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Pentru a-l folosi, adaugă un `@Tuner` în `Tuning`.
- Orientarea IMU (logo/USB) trebuie să fie corectă; altfel pașii de offset-uri aruncă eroare.
- Ordinea pașilor este obligatorie: rezoluție → offset-uri → multiplicator rotire.
