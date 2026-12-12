# Robot.java

**Fișier:** `org/firstinspires/ftc/teamcode/Robot.java`

## Rol
Containerul central al robotului. Creează toate subsistemele, ține `HardwareMap`-ul, telemetria combinată (Driver Station + Panels) și expune o comandă `periodic()` care rulează logica globală.

## Date/Stare
- `drivetrain`, `intake`, `shooter`, `vision`, `turret` — subsistemele, create în constructor.
- `isAutoShooterAdjustmentEnabled` — când e `true` și turela e în `AUTO_AIM`, RPM/pitch-ul se recalculează după distanța curentă.
- `RobotTelemetryMode` — `INIT`, `MATCH`, `DEBUG_ALL`, `DEBUG_TURRET`, `DEBUG_VISION`, `DEBUG_DRIVETRAIN`, `OFF`.

## API public
- `Robot(OpMode)` — construiește cu telemetrie dublă (OpMode + Panels).
- `Robot(HardwareMap)` — construiește fără telemetrie (folosit în autonomie).
- `setAlliance` / `getAlliance` — scriu și citesc `Alliance.current`, marchează `isAllianceSelected`.
- `periodic()` — comandă infinită; reglează shooter-ul după distanță când e activat auto-aim.
- `updateTelemetry()` / `updateTelemetry(mode)` — afișează datele subsistemelor la nivelul cerut.

## Dependențe
Toate subsistemele, `Alliance`, `Pedro Follower` (prin drivetrain), `PanelsTelemetry`.

## Ce trebuie verificat la modificare
- Constructorul creează `TurretSubsystem` ultimul, cu `drivetrain.getFollower()`; apoi `setDrivetrain` și `setAlliance`.
- Dacă adaugi un subsistem nou, adaugă-l și în `periodic()` apelat de `RobotOpMode`/`AutoOpMode`.
- `updateTelemetry` trebuie să rămână fără efect când `telemetry == null`.
