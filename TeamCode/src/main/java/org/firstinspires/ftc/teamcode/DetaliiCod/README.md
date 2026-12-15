# DetaliiCod — descrierea codului scris

Acest folder ține câte un fișier `.md` pentru fiecare clasă din `teamcode`.
Regula echipei: după fiecare schimbare importantă în cod, se actualizează și fișierul de aici.

## Convenție de nume
- Un fișier `.md` per clasă, cu numele clasei: `TurretSubsystem.java` → `TurretSubsystem.md`.
- Fiecare fișier are aceleași secțiuni: **Rol**, **Date/Stare**, **API public**, **Dependențe**, **Ce trebuie verificat la modificare**.
- Clasele din `pedro/` sunt descrise în `Constants.md` și `Tuning.md`.
- Clasele din `opmodes/auto/` și-au primit descrierile la 13.12.2026. `Auto_Hive_Up_Red` și `Auto_Hive_Down_Red` au autonomii complete. `Auto_Hive_Up_Blue` și `Auto_Hive_Down_Blue` sunt goale (schelet).

## Index
| Fișier | Rol scurt |
|---|---|
| `Robot.md` | Containerul central: creează subsistemele, ține telemetria, `periodic()`. |
| `Alliance.md` | Enum RED/BLUE + starea alianței selectate. |
| `RobotOpMode.md` | Clasa de bază pentru TeleOp: creează `Robot` și rulează scheduler-ul Ivy. |
| `DrivetrainSubsystem.md` | Mecanum, field/robot centric, Pedro Follower + Pinpoint. |
| `IntakeSubsystem.md` | Intake + transfer + bara + opritor (gate). |
| `ShooterSubsystem.md` | Două flywheel-uri (pollen/nectar) pe RPM + pitch servo + regresie din JSON. Pollen are două motoare: `pollenMotor` și `pollenMotor1` (raport 2.25). |
| `TurretSubsystem.md` | Turelă cu CRServo, PD, auto-aim pe coș, alegere coș cu histerezis. |
| `VisionSubsystem.md` | Limelight 3A, două pipeline-uri, filtru EMA. |
| `ShootSalvoCommand.md` | Secvența de lansare în salvă (spin-up → gate → salvare). |
| `VisionAlignCommand.md` | Aliniere pe bilă cu PD pe `tx`. |
| `AutoOpMode.md` | Autonomie simplă: selectare alianță, o linie Pedro, o salvă. |
| `Auto_Hive_Up_Red.md` | Autonomie RED: preload, colectare flori, 3 salvări, parcare. |
| `Auto_Hive_Up_Blue.md` | Schelet gol: autonomie BLUE, varianta „Up”. |
| `Auto_Hive_Down_Red.md` | Autonomie RED: colectare flori, 4 salvări, parcare. |
| `Auto_Hive_Down_Blue.md` | Schelet gol: autonomie BLUE, varianta „Down”. |
| `ShooterTuningTeleOp.md` | OpMode de calibrare: puncte CSV, regresie pătratică, salvare JSON. |
| `VisionAlignTeleOp.md` | OpMode principal de meci: drive, intake, salvă, turelă, aliniere. |
| `PDController.md` | PD + feedforward, cu deadband. |
| `PolynomialRegression.md` | Fit pătratic (Cramer) + R², cerință de minim 3 grupuri de distanțe. |
| `FindingBallConfig.md` | Constante PD/vision și geometria camerei. |
| `IntakeConfig.md` | Puteri, timpi și poziții servo intake. |
| `ShooterConfig.md` | PIDF hardware (inclusiv `POLLEN1_*`), limite RPM/pitch, coeficienți regresie, timpi salvă. |
| `TurretConfig.md` | Coordonate coșuri, poziții de start, limite turelă, câștiguri PD. |
| `Constants.md` | Configurația Pedro: Mecanum, Pinpoint, Foresight. |
| `Tuning.md` | Tunere Pedro expuse în dashboard. |
