# ShooterConfig.java

**Fișier:** `org/firstinspires/ftc/teamcode/configurables/ShooterConfig.java`
**Actualizat:** 16.12.2026

## Rol
Toate constantele shooter-ului: hardware, PIDF intern al motoarelor, limite, coeficienți de regresie și timpi pentru salvă.

## Grupe de valori
- **Hardware:** `MOTOR_TICKS_PER_REV` (28.0), `POLLEN_MOTOR_DIRECTION`, `NECTAR_MOTOR_DIRECTION`.
- **Al doilea motor pollen** (nume hardware `pollenMotor1`): `POLLEN1_ENABLED`, `POLLEN1_RATIO` (2.25), `POLLEN1_MOTOR_DIRECTION`, `POLLEN1_MOTOR_TICKS_PER_REV` (28.0), `POLLEN1_MIN_RPM`, `POLLEN1_MAX_RPM` (6000).
- **PIDF REV Hub:** `ENABLE_CUSTOM_PIDF`, `POLLEN_PIDF_*` (P = 100, I = 0, D = 0, F = 14), `POLLEN1_PIDF_*` (P = 100, I = 0, D = 0, F = 15), `NECTAR_PIDF_*` (P = 50, I = 0, D = 0, F = 15).
- **Regresie:** `POLLEN_RPM_A/B/C`, `POLLEN_PITCH_A/B/C`, `NECTAR_RPM_*`, `NECTAR_PITCH_*`. Se suprascriu din JSON la inițializare.
- **Limite:** `MIN_RPM` (0), `MAX_RPM` (6000), `MIN_PITCH_POSITION` (0.740), `MAX_PITCH_POSITION` (0.945).
- **Implicite:** `DEFAULT_POLLEN_RPM`, `DEFAULT_NECTAR_RPM` (2500), `DEFAULT_POLLEN_PITCH` (0.946), `DEFAULT_NECTAR_PITCH` (0.85), `TARGET_RPM` (2500).
- **Salvă:** `RPM_TOLERANCE_RPM` (250), `MAX_SPINUP_WAIT_MS` (4000), `SALVO_DURATION_MS` (5000).
- **Stare:** `COEFFICIENTS_SOURCE` — text despre sursa coeficienților.

## Dependențe
Folosit de `ShooterSubsystem`, `ShootSalvoCommand`, `ShooterTuningTeleOp`.

## Ce trebuie verificat la modificare
- `MOTOR_TICKS_PER_REV` depinde de motor (28 = 1:1); o valoare greșită strică toate RPM-urile.
- Motorul actual este goBILDA 5000-0002-4008 (MATRIX 1:1, 5800 RPM liber, encoder 28 pulsații/rotație pe axul motorului). Deci 28.0 este corect.
- **Valori în cod acum (14.12.2026):** pollen P = 100, F = 14; pollen1 P = 100, F = 15; nectar P = 50, F = 15; I = 0, D = 0 pe toate.
- **Valori din testele reale (12.12.2026):** ținta de 2500 RPM s-a ținut cel mai bine cu P = 100 și F = 21 pe ambele roți. Valorile din cod acum sunt 14 pe pollen, 15 pe pollen1 și 15 pe nectar. Dacă apare din nou eroare staționară de ~100 RPM sub țintă, urcă F spre 21.
- `POLLEN1_RATIO` este „câte RPM face motorul mic pentru un RPM de grup". Formula: `RATIO = (D_mare / D_mic) × (dinți_pinion_roată / dinți_pinion_motor)`. Roata mare 72 mm, roata mică 32 mm, ambele pinioane de lanț cu 10 dinți: `(72 / 32) × (10 / 10) = 2.25`. Raportul este în cod 2.25 (era 2.0). Pune 1.0 dacă roțile au același diametru.
- Cu raport 2.25 și motor 1:1 (~5800 RPM liber), ținta de grup ajunge la maximum ~2570 RPM. Peste asta roata mică stă la 100% putere și nu mai urmărește ținta. Pentru grup mai mare trebuie pinion mai mare pe motor și mai mic pe roata mică (raport de lanț sub 1.0).
- Roțile sunt pe părțile opuse ale bilei, deci suprafețele lor se mișcă în sensuri opuse în spațiu. `POLLEN1_MOTOR_DIRECTION` trebuie verificat pe robot la 500 RPM. Dacă roata mică merge invers, pune `REVERSE`.
- `POLLEN1_PIDF_F` este acum 15, aproape egal cu `POLLEN_PIDF_F` (14). Regula `F ≈ 32767 / V_max_ticks` folosește turația maximă a motorului, iar ambele motoare au același plafon (~5800 RPM liber) și encoder pe motor. Raportul 2.25 schimbă doar ținta, nu câștigul F. Valoarea 15 este o estimare — măsoară pe robot.
- Ținta motorului mic este limitată de `POLLEN1_MAX_RPM` (6000). La RPM de grup 3000, motorul mic ar cere 6000 — la limită.
- Cu P = 13 bucla nu atinge deloc ținta (se oprește la ~1500 RPM).
- Plafonul real măsurat este ~3000–3200 RPM la 11–12 V. Peste asta regulatorul stă la 100% putere, iar `isAtTargetRPM()` nu devine true. Cauza este mecanică (frecare), nu PID.
- Coeficienții din JSON se încarcă la construirea `ShooterSubsystem`, deci un OpMode nou e nevoie după salvare.
- Nu pune valori dinamice în câmpuri marcate `final` — dashboard-ul nu le poate schimba.
