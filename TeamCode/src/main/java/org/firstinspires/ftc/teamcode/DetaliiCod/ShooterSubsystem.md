# ShooterSubsystem.java

**Fișier:** `org/firstinspires/ftc/teamcode/subsystems/ShooterSubsystem.java`

## Rol
Flywheel-uri controlate pe viteză țintă în RPM, cu pitch reglat de servouri. Grupul pollen are două motoare: `pollenMotor` și `pollenMotor1`. Al doilea are roată de diametru diferit, deci ținta lui este `POLLEN1_RATIO × pollenRPM` (viteze egale la suprafață). Grupul nectar are un singur motor. RPM-ul și pitch-ul pot veni din regresie pătratică în funcție de distanță, cu coeficienți încărcați dintr-un JSON pe telefon.

## Date/Stare
- `pollenRPM`, `nectarRPM` — țintele de viteză; limitate între `MIN_RPM` și `MAX_RPM`.
- `pollenPitchPosition`, `nectarPitchPosition` — poziții servo, limitate între `MIN_PITCH_POSITION` și `MAX_PITCH_POSITION`.
- `isPollenRunning`, `isNectarRunning` — starea de pornire a fiecărui flywheel.
- `coefficientsSource`, `defaultPollenPidf`, `defaultPollen1Pidf`, `defaultNectarPidf` — text pentru telemetrie (static).
- `pollenMotor1` — al doilea motor pollen, citit din hardware cu numele `"pollenMotor1"`. Dacă lipsește sau `POLLEN1_ENABLED` este `false`, rămâne `null` și codul merge mai departe.

## API public
- Conversii: `rpmToTicksPerSec`, `ticksPerSecToRpm`, `pollen1RpmToTicksPerSec`, `pollen1TicksPerSecToRpm`.
- Citire: `getPollenCurrentRPM`, `getPollen1TargetRPM`, `getPollen1CurrentRPM`, `getNectarCurrentRPM`, `getPollenRPM`, `getNectarRPM`, pozițiile de pitch.
- Reglaj: `setRPM`, `setPollenRPM`, `setNectarRPM`, `adjust*`, `increaseRPM`, `decreaseRPM`, `set*PitchPosition`, `adjust*PitchPosition`.
- Pornire: `turnOn/turnOff/toggle` pe fiecare motor sau pe amândouă, plus `isPollenRunning`, `isNectarRunning`, `isRunning`.
- Prag: `isAtTargetRPM(tolerance)` — ignoră un motor care e pornit în cod dar raportează 0 RPM cât timp celălalt se învârte.
- Distanță: `updateSpeedForDistance(inches)` / `updatePowerForDistance(inches)` — aplică regresia pătratică.
- PIDF: `fetchDefaultPIDF()`, `updatePIDFCoefficients()` (aplică valorile custom doar dacă `ENABLE_CUSTOM_PIDF`).
- Fișier: `loadCoefficientsFromJson()`, `saveCoefficientsToJson(...)` — scriere atomică `.tmp` → `.json`, cu `.bak`.
- `periodic()` — scrie PIDF-ul, apoi dă direcția și viteza la toate cele trei motoare; `pollenMotor1` primește ținta calculată cu raportul de diametru (`POLLEN1_RATIO`).
- `printTelemetry(telemetry, level)` — include RPM țintă și măsurat pentru `pollenMotor1`, plus `REV Default Pollen1 PIDF` și `Active Pollen1 PIDF`.

## Dependențe
`ShooterConfig`, `TurretConfig` (limite de distanță), `DcMotorEx` `pollenMotor` / `pollenMotor1` / `nectarMotor`, servo `pitchServoPollen` / `pitchServoNectar`, `AppUtil` pentru calea fișierului.

## Ce trebuie verificat la modificare
- Metodele cu putere (`setPower`, `set*Power`, `adjust*Power`, `get*Power`) sunt **deprecated** — se folosesc cele pe RPM.
- Numele cheilor JSON (`pollen_rpm_a`, `pollen_pitch_a`, etc.) trebuie păstrate; `loadCoefficientsFromJson` are și fallback pe cheile vechi `*_power_*`.
- Fișierele stau în `FIRST/shooter_coefficients.json` pe storage-ul telefonului.
- Motoarele sunt `RUN_USING_ENCODER` cu `FLOAT`; `setVelocity` primește ticks/secundă, nu RPM.
- `periodic()` apelează `updatePIDFCoefficients()` la fiecare ciclu (50 Hz). Coeficienții ar trebui scriși o singură dată, în constructor. Scrierea repetată poate reseta integrala și adaugă zgomot.
- Formula regulatorului intern: `putere ≈ (P · eroare + F · v_țintă) / 32767`, cu viteza în ticks/s. Pentru viteza maximă reală V (ticks/s), F ≈ 32767 / V.
- La 12.12.2026 bucla ține 2500 RPM cu P=100, F=21. Valorile din cod acum (14.12.2026) sunt P=100, F=14 pe pollen, F=15 pe pollen1 și nectar. Nu urca ținta peste ~3000 RPM până nu se repară frecarea mecanică.
- `isAtTargetRPM` verifică și `pollenMotor1`, cu ținta lui. Regresia întoarce RPM doar pentru roata mare; roata mică îl urmează prin `POLLEN1_RATIO`. Nu ai nevoie de al doilea set de coeficienți a, b, c.
- După ce schimbi motorul sau diametrul roții, coeficienții vechi din JSON nu mai sunt valizi. Șterge CSV-ul și calibrează din nou (min. 3 distanțe separate de 8 in).
