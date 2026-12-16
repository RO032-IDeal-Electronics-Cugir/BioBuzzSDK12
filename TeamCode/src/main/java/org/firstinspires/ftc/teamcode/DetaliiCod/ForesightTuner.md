# pedro/procedures/ForesightTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/ForesightTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tunerul pentru algoritmul Foresight. Rulează o serie de probe pe robot și generează `ForesightConfig`. Este înregistrat în `Tuning.foresightTuner()`. Fișierul este generat de bibliotecă și are modificări locale (verificări și mesaje de eroare).

## Date/Stare
- Constante: `MAX_HEADING_KP` = 5, `MAX_TRANSLATIONAL_KP` = 3.
- Subclase-proceduri: `HeadingBraking`, `HeadingTuner`, `ForwardVelocity`, `StrafeVelocity`, `ForwardDeceleration`, `StrafeDeceleration`, `HeadingBraking`, `ForwardBraking`, `StrafeBraking`, `ForwardTranslational`, `StrafeTranslational`, `MotionCheck`.
- `HeadingBraking`: `trials` = 12, `maxPower` = 1, `minPower` = 0.2, `bias` = 1.5, `brakingPower` = 0.001, `MAX_BRAKE_TIME` = 3 s.

## Comportament
- Ordinea pașilor: `HeadingBraking` → `HeadingTuner` → intrare `Distance` (implicit 48 in) → `ForwardVelocity` → `StrafeVelocity` → intrare `Velocity` (implicit 30 in/s) → `ForwardDeceleration` → `StrafeDeceleration` → intrare `Distance` pentru frânare (implicit 36, minim 15) → `ForwardBraking` → `StrafeBraking` → `ForwardTranslational` → `StrafeTranslational`.
- `step()` rulează un pas. Dacă pasul aruncă o eroare, tunerul se oprește cu mesajul „<Pas> failed: <motiv>”.
- `measured()` oprește tunerul dacă o valoare e NaN, infinită, negativă, zero unde trebuie pozitivă sau peste limita maximă.
- `HeadingBraking` rotește robotul de 12 ori cu puteri descrescătoare (1.0 → 0.2), apoi frânează și măsoară distanța unghiulară. Aruncă eroare dacă la începutul frânării `|omega| <= 0.05` (robotul nu se mai rotește) sau dacă frânarea durează peste 3 s.
- `MotionCheck` oprește robotul și aruncă eroare dacă localizatorul dă valori invalide, robotul merge pe altă axă, merge invers, nu avansează 1 inch în 2 s sau depășește timpul maxim.
- La final scrie rezultatele (`result(...)`) și codul Java pentru `foresightConfig` (`code(...)`).

## API public
- `ForesightTuner(Function<HardwareMap, Localizer>, Function<HardwareMap, Drivetrain>)`.
- `static double headingPower(Localizer, double, double, double)`.
- `static double[] brakeFit(List<double[]>)` — potrivește coeficienții liniar/patratic; dacă rezultatul e negativ, reface potrivirea cu un singur termen.

## Dependențe
`Tuning`, `Constants.localizerConfig`, `Constants.drivetrainConfig`, biblioteca Pedro (`Procedure`, `TuningOpMode`, `Localizer`, `Drivetrain`, `Utils`, `Control`, `Angle`).

## Ce trebuie verificat la modificare
- Fișierul generat nu se rescrie la compilare; păstrează modificările locale (`step`, `measured`, mesajele `abort`).
- Eroarea „Heading Braking failed: the robot was not turning...” apare din `HeadingBraking` când robotul nu se mai rotește la începutul frânării. Verifică spațiul liber, bateria, motoarele și actualizarea heading-ului de la Pinpoint (`Tests` → Localization Test).
- Valorile se scriu în `Constants.foresightConfig`; nu le copia manual fără să rulezi tunerul.
- Tunerul cere spațiu liber mare: probele de viteză și frânare merg până la 48 inci.
