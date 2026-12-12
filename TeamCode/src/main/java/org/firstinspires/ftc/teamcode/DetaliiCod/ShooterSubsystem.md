# ShooterSubsystem.java

**Fișier:** `org/firstinspires/ftc/teamcode/subsystems/ShooterSubsystem.java`

## Rol
Două flywheel-uri independente (pollen și nectar), controlate pe viteză țintă în RPM, cu pitch reglat de servouri. RPM-ul și pitch-ul pot veni din regresie pătratică în funcție de distanță, cu coeficienți încărcați dintr-un JSON pe telefon.

## Date/Stare
- `pollenRPM`, `nectarRPM` — țintele de viteză; limitate între `MIN_RPM` și `MAX_RPM`.
- `pollenPitchPosition`, `nectarPitchPosition` — poziții servo, limitate între `MIN_PITCH_POSITION` și `MAX_PITCH_POSITION`.
- `isPollenRunning`, `isNectarRunning` — starea de pornire a fiecărui flywheel.
- `coefficientsSource`, `defaultPollenPidf`, `defaultNectarPidf` — text pentru telemetrie (static).

## API public
- Conversii: `rpmToTicksPerSec`, `ticksPerSecToRpm`.
- Citire: `getPollenCurrentRPM`, `getNectarCurrentRPM`, `getPollenRPM`, `getNectarRPM`, pozițiile de pitch.
- Reglaj: `setRPM`, `setPollenRPM`, `setNectarRPM`, `adjust*`, `increaseRPM`, `decreaseRPM`, `set*PitchPosition`, `adjust*PitchPosition`.
- Pornire: `turnOn/turnOff/toggle` pe fiecare motor sau pe amândouă, plus `isPollenRunning`, `isNectarRunning`, `isRunning`.
- Prag: `isAtTargetRPM(tolerance)` — ignoră un motor care e pornit în cod dar raportează 0 RPM cât timp celălalt se învârte.
- Distanță: `updateSpeedForDistance(inches)` / `updatePowerForDistance(inches)` — aplică regresia pătratică.
- PIDF: `fetchDefaultPIDF()`, `updatePIDFCoefficients()` (aplică valorile custom doar dacă `ENABLE_CUSTOM_PIDF`).
- Fișier: `loadCoefficientsFromJson()`, `saveCoefficientsToJson(...)` — scriere atomică `.tmp` → `.json`, cu `.bak`.
- `periodic()`, `printTelemetry(telemetry, level)`.

## Dependențe
`ShooterConfig`, `TurretConfig` (limite de distanță), `DcMotorEx` `pollenMotor` / `nectarMotor`, servo `pitchServoPollen` / `pitchServoNectar`, `AppUtil` pentru calea fișierului.

## Ce trebuie verificat la modificare
- Metodele cu putere (`setPower`, `set*Power`, `adjust*Power`, `get*Power`) sunt **deprecated** — se folosesc cele pe RPM.
- Numele cheilor JSON (`pollen_rpm_a`, `pollen_pitch_a`, etc.) trebuie păstrate; `loadCoefficientsFromJson` are și fallback pe cheile vechi `*_power_*`.
- Fișierele stau în `FIRST/shooter_coefficients.json` pe storage-ul telefonului.
- Motoarele sunt `RUN_USING_ENCODER` cu `FLOAT`; `setVelocity` primește ticks/secundă, nu RPM.
- `periodic()` apelează `updatePIDFCoefficients()` la fiecare ciclu (50 Hz). Coeficienții ar trebui scriși o singură dată, în constructor. Scrierea repetată poate reseta integrala și adaugă zgomot.
- Formula regulatorului intern: `putere ≈ (P · eroare + F · v_țintă) / 32767`, cu viteza în ticks/s. Pentru viteza maximă reală V (ticks/s), F ≈ 32767 / V.
- La 12.12.2026 bucla ține 2500 RPM cu P=100, F=21. Nu urca ținta peste ~3000 RPM până nu se repară frecarea mecanică.
