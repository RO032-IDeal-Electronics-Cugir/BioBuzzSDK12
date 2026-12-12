# ShooterConfig.java

**Fișier:** `org/firstinspires/ftc/teamcode/configurables/ShooterConfig.java`

## Rol
Toate constantele shooter-ului: hardware, PIDF intern al motoarelor, limite, coeficienți de regresie și timpi pentru salvă.

## Grupe de valori
- **Hardware:** `MOTOR_TICKS_PER_REV` (28.0), `POLLEN_MOTOR_DIRECTION`, `NECTAR_MOTOR_DIRECTION`.
- **PIDF REV Hub:** `ENABLE_CUSTOM_PIDF`, `POLLEN_PIDF_*` (P=100, F=17), `NECTAR_PIDF_*` (P=50, F=15).
- **Regresie:** `POLLEN_RPM_A/B/C`, `POLLEN_PITCH_A/B/C`, `NECTAR_RPM_*`, `NECTAR_PITCH_*`. Se suprascriu din JSON la inițializare.
- **Limite:** `MIN_RPM`, `MAX_RPM` (6000), `MIN_PITCH_POSITION` (0.535), `MAX_PITCH_POSITION` (0.865).
- **Implicite:** `DEFAULT_POLLEN_RPM`, `DEFAULT_NECTAR_RPM` (2500), `DEFAULT_*_PITCH` (0.85), `TARGET_RPM`.
- **Salvă:** `RPM_TOLERANCE_RPM` (250), `MAX_SPINUP_WAIT_MS` (4000), `SALVO_DURATION_MS` (3000).
- **Stare:** `COEFFICIENTS_SOURCE` — text despre sursa coeficienților.

## Dependențe
Folosit de `ShooterSubsystem`, `ShootSalvoCommand`, `ShooterTuningTeleOp`.

## Ce trebuie verificat la modificare
- `MOTOR_TICKS_PER_REV` depinde de motor (28 = 1:1); o valoare greșită strică toate RPM-urile.
- Motorul actual este goBILDA 5000-0002-4008 (MATRIX 1:1, 5800 RPM liber, encoder 28 pulsații/rotație pe axul motorului). Deci 28.0 este corect.
- **Valori verificate pe robot (12.12.2026):** `POLLEN_PIDF_P = 100`, `POLLEN_PIDF_F = 21`. Cu F = 17 rămâne o eroare staționară de ~100 RPM sub țintă. Cu P = 13 bucla nu atinge deloc ținta (se oprește la ~1500 RPM).
- Plafonul real măsurat este ~3000–3200 RPM la 11–12 V. Peste asta regulatorul stă la 100% putere, iar `isAtTargetRPM()` nu devine true. Cauza este mecanică (frecare), nu PID.
- Coeficienții din JSON se încarcă la construirea `ShooterSubsystem`, deci un OpMode nou e nevoie după salvare.
- Nu pune valori dinamice în câmpuri marcate `final` — dashboard-ul nu le poate schimba.
