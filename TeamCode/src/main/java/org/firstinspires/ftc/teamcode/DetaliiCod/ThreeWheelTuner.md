# pedro/procedures/ThreeWheelTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/ThreeWheelTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru localizatorul cu trei poduri cu encodere (fără IMU). Nu este înregistrat în `Tuning` (fișier generat pentru bibliotecă, nefolosit pe robotul actual).

## Date/Stare
- Nume implicite: encodere `lf`, `rr`, `lr`; motoare `lf`, `lr`, `rf`, `rr`.
- Subclase-proceduri: `ThreeWheelResolution`, `ThreeWheelOffsets`, `ThreeWheelTurn`.
- Metode ajutătoare statice: `config(...)`, `localizer(...)`, `direction(...)`.

## Comportament
- Cere numele celor trei encodere și ale celor patru motoare de șasiu.
- Cere distanța de împins (implicit 48 in, trebuie pozitivă).
- Măsoară separat stânga, dreapta și strafe: robotul este împins exact distanța cerută, fără rotire; rezultatul dă ticks/inch și direcția encoderului (`Encoder.FORWARD` / `Encoder.REVERSE`). Dacă mișcarea e sub 50 ticks, pasul e respins.
- `ThreeWheelOffsets` — câte o rotire de 180° în sens trigonometric, în jurul centrului, pentru podul stâng și cel drept.
- `ThreeWheelTurn` — rotire de 360° în sens trigonometric; calculează `turnTicksToRadians`.
- La măsurători, `localizer()` setează bulk caching `AUTO` pe hub-uri și pune motoarele de șasiu pe putere 0 și `FLOAT`.
- La final scrie rezultatele și codul Java pentru `ThreeWheelConfig`.

## API public
- `ThreeWheelTuner()`.

## Dependențe
`ThreeWheelConfig`, `ThreeWheelLocalizer`, `Encoder`, `LynxModule`, `DcMotorEx`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Pentru a-l folosi, adaugă un `@Tuner` în `Tuning`.
- Encoderele trebuie să fie pe porturi de motor; verifică numele din HardwareMap.
- Ordinea pașilor este obligatorie: rezoluție → offset-uri → multiplicator rotire.
