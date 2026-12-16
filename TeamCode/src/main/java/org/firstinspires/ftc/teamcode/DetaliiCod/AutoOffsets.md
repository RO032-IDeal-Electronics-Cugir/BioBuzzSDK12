# pedro/procedures/AutoOffsets.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/AutoOffsets.java`
**Actualizat:** 16.12.2026

## Rol
Procedură ajutătoare pentru aflarea offset-urilor localizatorului prin rotirea automată a robotului pe loc. Este folosită de `PinpointTuner`, `OctoQuadTuner` și `TwoWheelTuner`. Nu are `@Tuner` propriu.

## Date/Stare
- `POWER` = 0.5, `RUNTIME` = 5 — puterea de rotire și durata maximă (secunde).
- `Method` — `MANUAL` sau `AUTOMATIC`; alege modul în tunerul părinte.
- Clasa extinde `TuningOpMode<Vector2D>` și întoarce centrul cercului descris de localizator.

## Comportament
- Resetează poza, așteaptă Start, apoi rotește robotul pe loc cu `DrivePowers(0, 0, POWER)` până la `RUNTIME` sau Stop.
- Salvează fiecare poză și adună unghiul total cu `Angle.normalizeSigned`.
- La final oprește șasiul (`drivetrain.stop()` în `finally`).
- `center(points, totalHeading)` potrivește un cerc prin puncte și dă centrul. Aruncă excepție dacă: unghiul total e sub 360°, sunt sub 50 de probe, offset-ul depășește 24 inci sau eroarea potrivirii e peste 0.5.
- `turnOffset(Pose)` calculează offset-ul dintr-o rotire de ~180°.

## API public
- `AutoOffsets(Function<HardwareMap, Localizer>, Function<HardwareMap, Drivetrain>)`.
- `static double POWER`, `static double RUNTIME`.
- `static Vector2D center(List<Vector2D>, double)`.
- `static Vector2D turnOffset(Pose)`.
Clasa și membrii sunt package-private (fără `public`).

## Dependențe
`Localizer`, `Drivetrain`, `Pose`, `Vector2D`, `Angle`, `ElapsedTime`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Robotul are nevoie de spațiu liber: se rotește cel puțin 5 secunde.
- Dacă apare eroarea „Robot turned less than one rotation”, urcă `POWER`.
- Dacă apare „Robot didn't spin in place”, coboară `POWER`.
- `center()` întoarce centrul în coordonatele localizatorului; semnele offset-urilor se aplică în fiecare tuner părinte.
- Semnul din `turnOffset()` este folosit de `PinpointOffsets`, `OTOSOffsets`, `TwoWheelOffsets` și `ThreeWheelIMUOffsets`.
