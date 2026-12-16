# pedro/procedures/PinpointTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/PinpointTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru localizatorul Pinpoint. Este înregistrat în `Tuning.pinpointTuner()` și generează `PinpointConfig` pentru `Constants.localizerConfig`.

## Date/Stare
- `PodType` — `SWING_ARM`, `FOUR_BAR`, `CUSTOM`.
- Subclase-proceduri: `PinpointCustomPodScalar`, `PinpointForwardDirection`, `PinpointStrafeDirection`, `PinpointOffsets`.
- `offsetsLocalizer(...)` — construiește localizatorul cu offset-uri 0 pentru măsurători.

## Comportament
- Cere numele (implicit `pinpoint`) și tipul podului (implicit `FOUR_BAR`).
- Dacă tipul e `CUSTOM`, cere distanța de împins (implicit 48 in) și măsoară scalarul; cere minim 100 ticks.
- `PinpointForwardDirection` — robotul este împins înainte minim 5 in; întoarce `true` dacă `x < 0` (pod inversat).
- `PinpointStrafeDirection` — robotul este împins la stânga minim 5 in; întoarce `true` dacă `y < 0`.
- Direcțiile citesc ultima poză dinainte de Stop, pentru că după Stop Pinpoint raportează poza resetată.
- Offset-urile: `AUTO` cu `AutoOffsets` doar dacă există `drivetrainFunction`; altfel `PinpointOffsets` (rotire manuală ~180°). În `Tuning.pinpointTuner()` nu se dă `drivetrainFunction`, deci se folosește varianta manuală.
- La final scrie rezultatele și codul Java pentru `PinpointConfig`.

## API public
- `PinpointTuner()`, `PinpointTuner(Function<HardwareMap, Drivetrain>)`.
- `static Function<HardwareMap, Localizer> offsetsLocalizer(...)`.
- `static void zeroPose(Localizer)` — resetează poza și așteaptă până la 100 ms ca localizatorul să ajungă la zero.

## Dependențe
`PinpointConfig`, `PinpointLocalizer`, `GoBildaPinpointDriver`, `AutoOffsets`, `Drivetrain`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Offset-urile măsurate se copiază în `Constants.localizerConfig`; verifică semnele X/Y pe robot.
- Tipul podului trebuie să fie `FOUR_BAR` (implicitul) pe robotul actual.
- Nu citi poza după Stop în timpul măsurătorilor.
- Dacă vrei offset-uri automate din tuner, schimbă `Tuning.pinpointTuner()` să dea `Constants` cu șasiu Mecanum.
