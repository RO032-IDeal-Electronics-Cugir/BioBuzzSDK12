# Auto_Hive_Up_Red.java

**Fișier:** `org/firstinspires/ftc/teamcode/opmodes/auto/Auto_Hive_Up_Red.java`
**Actualizat:** 14.12.2026

## Rol
Autonomie RED, varianta „Up”. Trage preloadul de la poziția de start, apoi merge pe o curbă la `ShootHiveBack`. Robotul ține heading 180 tot timpul, iar turela stă pe `AUTO_AIM`, adică țintește coșul RED (direcția de câmp ≈ 90°).

## Date/Stare
- `START_POSE` — (58, 8, 180°).
- `HIVE_BACK_CONTROL_POSE` — (30.84, 9.38, 180°); punct de control al curbei, nu e atins de robot.
- `SHOOT_HIVE_BACK_POSE` — (7.46, 6.91, 180°).
- `robot` — instanța `Robot(hardwareMap)`, fără telemetrie.

## Comportament
- Inițial: `Scheduler.reset()`, `new Robot(hardwareMap)`, `setAlliance(RED)`.
- Turela: `setMode(AUTO_AIM)` și `setOpModeActive(true)` înainte de start.
- Se programează cele șase `periodic()` (drivetrain, intake, shooter, vision, turret, robot).
- `follower.setPose(START_POSE)`.
- Ruta: `curve(START_POSE, HIVE_BACK_CONTROL_POSE, SHOOT_HIVE_BACK_POSE).constant(START_POSE.heading())`.
- După `waitForStart()`: `isAutoShooterAdjustmentEnabled = true`, apoi secvență:
  1. `race(waitUntil(turret.isAimed(2°)), waitMs(1500))` — așteaptă turela, dar nu mai mult de 1,5 s.
  2. `ShootSalvoCommand.getSalvoCommand(robot)` — preloadul.
  3. `follow(follower, toShootHiveBack)`.
- Turela nu se mișcă în INIT: comenzile programate rulează doar când se apelează `Scheduler.execute()`, adică după PLAY.
- Bucla finală doar apelează `Scheduler.execute()`.

## API public
Niciunul. Doar `runOpMode()`.

## Dependențe
`Robot`, `Alliance`, `TurretSubsystem.Mode`, `ShootSalvoCommand`, Pedro: `Paths.curve`, `Path.constant`, `Follower`, `follow`, `sequential`, `Scheduler`.

## Ce trebuie verificat la modificare
- `@Autonomous(name = "Hive Up Red")` — nu folosi „Robot Auto Command-Based”, e deja luat de `AutoOpMode`.
- Alianța e fixă RED. Nu are selectare din gamepad, ca pozițiile din cod să rămână valide.
- Coordonatele sunt hardcodate aici. Dacă le muți în `TurretConfig`, actualizează și `START_POSE`.
- Heading-ul rutei vine din `START_POSE` (180°). `.constant(...)` cere radiani.
- `curve(start, control, end)` cere cel puțin 3 `Pose`; mijlocul e punct de control, nu punct de trecere. Pentru trecere exactă folosește `through(...)`.
- Nu are `finally` de oprire. La sfârșitul OpMode-ului FTC taie motoarele.
- Preloadul se trage cu RPM-ul din `ShooterConfig`; salva are propriul spin-up și timeout.
