# pedro/procedures/OctoQuadTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/OctoQuadTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru localizatorul OctoQuad. Nu este înregistrat în `Tuning` (fișier generat pentru bibliotecă, nefolosit pe robotul actual).

## Date/Stare
- `PodType` — `SWING_ARM`, `FOUR_BAR`, `CUSTOM`.
- Constante: `SWING_ARM` = 336.878, `FOUR_BAR` = 505.317 (ticks pe unitate).
- Subclase-proceduri: `OctoQuadHeadingScalar`, `OctoQuadCustomPodScalar`, `OctoQuadForwardDirection`, `OctoQuadStrafeDirection`, `OctoQuadOffsets`.

## Comportament
- Cere numele (implicit `octoquad`), porturile X și Y (implicit 0 și 1), tipul podului și modul de recuperare I2C.
- Cere numărul de rotiri (implicit 10) și măsoară `headingScalar`.
- Dacă tipul e `CUSTOM`, cere distanța de împins (implicit 48 in) și măsoară scalarul podului.
- Măsoară direcțiile podurilor X și Y: robotul este împins înainte, respectiv la stânga, și se reține ultima citire dinainte de Stop.
- Offset-urile: `AUTOMATIC` cu `AutoOffsets` doar dacă există `drivetrainFunction`; altfel `OctoQuadOffsets` (rotire manuală ~180°).
- La final scrie rezultatele și codul Java pentru `OctoQuadConfig`.

## API public
- `OctoQuadTuner()`, `OctoQuadTuner(Function<HardwareMap, Drivetrain>)`.
- `static double SWING_ARM`, `static double FOUR_BAR`.

## Dependențe
`OctoQuadConfig`, `OctoQuadLocalizer`, `AutoOffsets`, `Drivetrain`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Pentru a-l folosi, adaugă un `@Tuner` în `Tuning`; dacă vrei offset-uri automate, dă-i și `Drivetrain`.
- Verifică porturile OctoQuad și modelele podurilor pe robot.
- Direcțiile se bazează pe ultima citire înainte de Stop; nu citi poza după Stop.
