# Auto_Hive_Down_Red.java

**Fișier:** `org/firstinspires/ftc/teamcode/opmodes/auto/Auto_Hive_Down_Red.java`
**Actualizat:** 16.12.2026

## Rol
Autonomie RED, varianta „Down”. Pornește din partea de sus a terenului, colectează flori, trage de 4 ori (preload, `ShootHiveBack`, `ShootHiveFront`, colț) și parchează. Turela stă pe `AUTO_AIM` tot timpul, pe coșul RED.

## Date/Stare
- `START_POSE` — (62.2, 134.8, 180°).
- `FLOWER_HIVE_CONTROL_POSE` — (51.03, 117.07, 90°); punct de control.
- `FLOWER_HIVE_POSE` — (47.11, 129.61, 90°).
- `SHOOT_HIVE_BACK_POSE` — (37.11, 111.71, 270°).
- `FLOWER_SIDE_POSE` — (13.14, 46.84, 180°).
- `SHOOT_HIVE_FRONT_POSE` — (40.34, 6.95, 180°).
- `COLLECT_CORNER_CONTROL_POSE` — (30.84, 9.38, 180°); punct de control.
- `COLLECT_CORNER_POSE` — (7.46, 6.91, 180°).
- `SHOOT_HIVE_FRONT_CONTROL_POSE` — (21.47, 15.7, 90°); punct de control.
- `PARK_POSE` — (9.68, 95.34, 90°).
- `AIM_TOLERANCE_DEG` = 2.0, `AIM_WAIT_MS` = 1500.
- `robot` — instanța `Robot(hardwareMap)`, fără telemetrie.

## Comportament
- În INIT: `Scheduler.reset()`, `new Robot(hardwareMap)`, `setAlliance(RED)`, turela pe `AUTO_AIM` cu `setOpModeActive(true)`, apoi cele șase `periodic()`.
- `follower.setPose(START_POSE)`.
- Rute:
  - `toPreload`: `line(START, SHOOT_HIVE_BACK)` cu heading 180°.
  - `toFlowerHive`: `curve(START, FLOWER_HIVE_CONTROL, FLOWER_HIVE)` cu heading 180°.
  - `toShootHiveBack`: `line(FLOWER_HIVE, SHOOT_HIVE_BACK)` cu heading 180°.
  - `toFlowerSide`: `line(SHOOT_HIVE_BACK, FLOWER_SIDE)` cu heading 180°.
  - `toShootHiveFront`: `line(FLOWER_SIDE, SHOOT_HIVE_FRONT)` cu heading 180°.
  - `toCollectCorner`: `curve(SHOOT_HIVE_FRONT, COLLECT_CORNER_CONTROL, COLLECT_CORNER)` cu heading 180°.
  - `toShootHiveFront1`: `curve(COLLECT_CORNER, SHOOT_HIVE_FRONT_CONTROL, SHOOT_HIVE_FRONT)` cu heading 180°.
  - `toPark`: `line(SHOOT_HIVE_FRONT, PARK)` cu heading 180°.
- După `waitForStart()`: `isAutoShooterAdjustmentEnabled = true`, apoi secvența:
  1. `toPreload` în paralel cu așteptarea turelei (`isAimed(2°)`) sau maxim 1500 ms, apoi salva (preload);
  2. `toFlowerHive` în paralel cu `intake.collectFlowerON()`, apoi pauză de 2000 ms;
  3. `toShootHiveBack` în paralel cu așteptarea turelei și `intake.collectFlowerOFF()`, apoi salva;
  4. `toFlowerSide` în paralel cu `intake.collectFlowerON()`, apoi pauză de 2000 ms;
  5. `toShootHiveFront` în paralel cu așteptarea turelei și `intake.collectFlowerOFF()`, apoi salva;
  6. `toCollectCorner` în paralel cu `intake.on()`;
  7. `toShootHiveFront1` în paralel cu așteptarea turelei și `intake.stop()`, apoi salva și `waitMs(500)`;
  8. `toPark`.
- Bucla finală doar apelează `Scheduler.execute()`.

## API public
Niciunul. Doar `runOpMode()`.

## Dependențe
`Robot`, `Alliance`, `TurretSubsystem.Mode`, `ShootSalvoCommand`, Pedro: `Paths.curve`, `Paths.line`, `Path.constant`, `Follower`, `follow`, `Scheduler`, grupuri Ivy.

## Ce trebuie verificat la modificare
- `@Autonomous(name = "Hive Down Red")`.
- Alianța e fixă RED.
- Heading-ul rutei vine din `.constant(...)` (radiani). `.constant(...)` ține heading-ul, nu îl schimbă la capătul rutei.
- Nu împacheta `waitMs(...)` sau `ShootSalvoCommand.getSalvoCommand(robot)` în `instant(() -> ...)`. `instant` doar rulează un `Runnable`, deci nu așteaptă și nu pornește salva. Pune-le direct în secvență.
- Nu are `finally` de oprire. La sfârșitul OpMode-ului FTC taie motoarele.
