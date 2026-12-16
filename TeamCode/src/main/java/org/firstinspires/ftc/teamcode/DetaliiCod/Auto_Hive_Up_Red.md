# Auto_Hive_Up_Red.java

**Fișier:** `org/firstinspires/ftc/teamcode/opmodes/auto/Auto_Hive_Up_Red.java`
**Actualizat:** 16.12.2026

## Rol
Autonomie RED, varianta „Up”. Trage preloadul, colectează flori din colț și din lateral, trage din 3 poziții (`ShootHiveBack`, colț, `ShootHiveFront`) și parchează. Turela stă pe `AUTO_AIM` tot timpul, adică țintește coșul RED al alianței.

## Date/Stare
- `START_POSE` — (58, 8, 180°).
- `COLLECT_CORNER_CONTROL_POSE` — (30.84, 9.38, 180°); punct de control, nu e atins.
- `COLLECT_CORNER_POSE` — (7.46, 6.91, 180°).
- `SHOOT_HIVE_BACK_CONTROL_POSE` — (31.88, 103.96, 180°); punct de control.
- `SHOOT_HIVE_BACK_POSE` — (46, 118.63, 180°).
- `FLOWER_HIVE_POSE` — (47.11, 129.26, 90°).
- `FLOWER_SIDE_CONTROL_POSE` — (34.76, 108.76, 180°); punct de control.
- `FLOWER_SIDE_POSE` — (12.7, 46.74, 180°).
- `SHOOT_HIVE_FRONT_POSE` — (38.27, 31.77, 90°).
- `PARK_POSE` — (8.34, 94.99, 90°).
- `AIM_TOLERANCE_DEG` = 2.0, `AIM_WAIT_MS` = 1500 — cât de aproape trebuie să fie turela și cât se așteaptă maxim.
- `robot` — instanța `Robot(hardwareMap)`, fără telemetrie.

## Comportament
- În INIT: `Scheduler.reset()`, `new Robot(hardwareMap)`, `setAlliance(RED)`, turela pe `AUTO_AIM` cu `setOpModeActive(true)`, apoi se programează cele șase `periodic()`.
- `follower.setPose(START_POSE)`.
- Rute:
  - `toPreload`: `line(START, SHOOT_HIVE_FRONT)` cu heading 180°.
  - `toCollectCorner`: `curve(SHOOT_HIVE_FRONT, COLLECT_CORNER_CONTROL, COLLECT_CORNER)` cu heading 180°.
  - `toShootHiveBack`: `curve(COLLECT_CORNER, SHOOT_HIVE_BACK_CONTROL, SHOOT_HIVE_BACK)` cu heading 180°.
  - `toFlowerHive`: `line(SHOOT_HIVE_BACK, FLOWER_HIVE)` cu heading 180°.
  - `toFlowerSide`: `curve(SHOOT_HIVE_BACK, FLOWER_SIDE_CONTROL, FLOWER_SIDE)` cu heading 180°.
  - `toShootHiveFront`: `line(FLOWER_SIDE, SHOOT_HIVE_FRONT)` cu heading 180°.
  - `toPark`: `line(SHOOT_HIVE_FRONT, PARK)` cu heading 180°.
- După `waitForStart()`: `isAutoShooterAdjustmentEnabled = true`, apoi secvența:
  1. `toPreload` în paralel cu așteptarea turelei (`isAimed(2°)`) sau maxim 1500 ms, apoi salva (preload);
  2. `toCollectCorner` în paralel cu `intake.on()`;
  3. `toShootHiveBack` în paralel cu așteptarea turelei și `intake.stop()`, apoi salva;
  4. `toFlowerHive` în paralel cu `intake.collectFlowerON()` (bara jos), apoi pauză de 2000 ms;
  5. `toShootHiveBack` în paralel cu așteptarea turelei și `intake.collectFlowerOFF()` (bara sus), apoi salva;
  6. `toFlowerSide` în paralel cu `intake.collectFlowerON()`, apoi pauză de 2000 ms;
  7. `toShootHiveFront` în paralel cu așteptarea turelei și `intake.collectFlowerOFF()`, apoi salva (`ShootSalvoCommand.getSalvoCommand(robot)` direct în șir), apoi `waitMs(500)`;
  8. `toPark`.
- Bucla finală doar apelează `Scheduler.execute()`.

## API public
Niciunul. Doar `runOpMode()`.

## Dependențe
`Robot`, `Alliance`, `TurretSubsystem.Mode`, `ShootSalvoCommand`, Pedro: `Paths.curve`, `Paths.line`, `Path.constant`, `Follower`, `follow`, `Scheduler`, grupuri Ivy.

## Ce trebuie verificat la modificare
- `@Autonomous(name = "Hive Up Red")` — nu folosi „Robot Auto Command-Based”, e deja luat de `AutoOpMode`.
- Alianța e fixă RED. Nu adăuga selectare din gamepad.
- Heading-ul fiecărei rute vine din `.constant(...)`; `.constant(...)` cere radiani.
- `curve(start, control, end)` cere cel puțin 3 `Pose`; mijlocul e punct de control, nu punct de trecere.
- Nu împacheta `waitMs(...)` sau `ShootSalvoCommand.getSalvoCommand(robot)` în `instant(() -> ...)`. `instant` doar rulează un `Runnable`, deci nu așteaptă și nu pornește salva. Pune-le direct în secvență.
- Nu are `finally` de oprire. La sfârșitul OpMode-ului FTC taie motoarele.
