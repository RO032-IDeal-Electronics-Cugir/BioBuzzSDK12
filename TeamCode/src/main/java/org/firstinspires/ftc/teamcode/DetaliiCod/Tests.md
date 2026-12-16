# pedro/procedures/Tests.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/Tests.java`
**Actualizat:** 16.12.2026

## Rol
Procedura de teste pentru Follower și localizator. Este înregistrată în `Tuning.tests()` și apare în dashboard ca „Tests”.

## Date/Stare
- `Test` — listă de teste: `HOLD`, `LINE`, `CURVED`, `INTERPOLATION_CURVED`, `LOCALIZATION`, `ODOMETRY`, `DRIVING`, `POSE` (cu nume afișate).
- Intrări: `Test` (implicit `LINE`) și `Distance` (implicit 48 in).
- Subclase-proceduri: `TestsHold`, `TestsLine`, `TestsCurve`, `TestsInterpolation`, `TestsLocalization`, `TestsOdometry`, `TestsDriving`, `TestsPose`.
- `TestsOdometry` are propriul `enum Test`: `FORWARD`, `LEFT`, `TURN`, `IDLE`, cu `POWER` = 0.5.

## Comportament
- `HOLD`, `LINE`, `CURVED`, `INTERPOLATION_CURVED` cer toate trei componentele: șasiu, localizator și algoritm (Foresight).
- `LOCALIZATION`, `ODOMETRY` cer șasiu + localizator; `POSE` cere doar localizator; `DRIVING` cere doar șasiu.
- `TestsLocalization` — conduce șasiul direct din gamepad1 (stick stânga: mișcare, stick dreapta: rotire), afișează poza localizatorului. Folosit pentru verificarea heading-ului Pinpoint.
- `TestsOdometry` — rulează automat 1 s înainte, 1 s la stânga, 1 s rotire, apoi stă și verifică podurile (întors, rezoluție, direcție heading).
- `TestsLine`, `TestsCurve`, `TestsInterpolation` merg înainte și înapoi între două poze.
- `TestsPose` — afișează poza localizatorului fără șasiu.
- La final dă `result("Completed", completed)`.

## API public
- `Tests(Function<HardwareMap, Drivetrain>, Function<HardwareMap, Localizer>, Supplier<Algorithm>)`.

## Dependențe
`Follower`, `Drivetrain`, `Localizer`, `Algorithm` (Foresight), `Paths.line`, `Paths.curve`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Un test care cere o componentă lipsă aruncă `IllegalArgumentException` cu mesaj clar.
- Testul `ODOMETRY` dă `abort` dacă măsurătorile podurilor nu trec.
- Tunerul folosește configurațiile din `Constants`; nu hardcoda motoare sau porturi aici.
- Testul `LOCALIZATION` folosește direct gamepad1; nu îl rula cu alt OpMode activ.
