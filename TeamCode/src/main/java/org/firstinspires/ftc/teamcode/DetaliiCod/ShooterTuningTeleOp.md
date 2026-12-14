# ShooterTuningTeleOp.java

**Fișier:** `org/firstinspires/ftc/teamcode/opmodes/ShooterTuningTeleOp.java`

## Rol
OpMode de calibrare a shooter-ului. Colectează puncte (distanță, RPM, pitch) în CSV, calculează regresia pătratică și salvează coeficienții în JSON.

## Date/Stare
- `TuningTarget` — `POLLEN_ONLY`, `NECTAR_ONLY`, `BOTH`.
- Liste în memorie pentru pollen și nectar: distanță, RPM („pwr”), pitch.
- `pollenCsvFile`, `nectarCsvFile` — `FIRST/pollen_tuning.csv`, `FIRST/nectar_tuning.csv`.
- `lastPollenEntry`, `lastNectarEntry`, `lastRegressionSummary` — text pentru telemetrie.

## Controale
- **Gamepad 1**: drive (stick stânga + triggere), `share` = comută field/robot centric, **Pătrat = `ShootSalvoCommand.toggleSalvo(robot)`** (pornește sau oprește salva completă).
- **Gamepad 2**:
  - L1 / Share — comută ținta de tuning;
  - DPad sus/jos — ±RPM (50, sau 250 cu R1 ținut);
  - DPad stânga/dreapta — ±pitch (0.005, sau 0.02 cu R1);
  - Pătrat — pornește/oprește shooter-ul (+ intake). Linia cu `ShootSalvoCommand.toggleSalvo(robot)` de aici este comentată; salva se pornește de pe pătratul gamepadului 1. Butonul nu deschide opritorul singur.
  - L2 / Touchpad — testează opritorul (blocat ↔ deschis);
  - Triunghi — salvează punctul curent în CSV;
  - R1 + Triunghi — calculează regresia și salvează JSON;
  - Touchpad + Triunghi — șterge CSV-urile;
  - R3 — reset encoder turelă; Cross/Circle — mod AUTO_AIM/MANUAL.

## Metode interne
- `loadExistingCsvData`, `readCsvIntoLists`, `writeCsvRow`, `clearCsvFiles`, `saveCurrentTuningPoint`, `calculateAndSaveRegressions`, `printTuningTelemetry`.
- `printTuningTelemetry` afișează RPM țintă și măsurat pentru ambele roți pollen (linia `robot.shooter.printTelemetry`), apoi PIDF-ul hardware: `Pollen`, `Pollen1` și `Nectar`, fiecare cu valoarea implicită REV și cu valoarea activă din `ShooterConfig`.

## Dependențe
`RobotOpMode`, `ShooterSubsystem`, `TurretSubsystem`, `PolynomialRegression`, `ShooterConfig`, `TurretConfig`, `Alliance`.

## Ce trebuie verificat la modificare
- Regresia cere minim 3 distanțe separate de cel puțin 8 inchi (`PolynomialRegression`).
- În INIT se setează `Alliance.isAllianceSelected = true` și se aplică poziția de start dacă Pedro e la (0,0,0).
- Salvează doar pentru ținta selectată; restul coeficienților rămân neschimbați.
- `saveCurrentTuningPoint` salvează RPM-ul **țintă**, nu RPM-ul măsurat. Dacă roata nu ajunge la țintă, punctul din CSV este tot cel cerut.
- Regresia întoarce RPM doar pentru roata mare. Roata mică (`pollenMotor1`) urmează automat prin `POLLEN1_RATIO`; nu se salvează coeficienți separați pentru ea.
