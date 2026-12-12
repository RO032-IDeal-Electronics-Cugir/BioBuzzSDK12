# RobotOpMode.java

**Fișier:** `org/firstinspires/ftc/teamcode/robot/RobotOpMode.java`

## Rol
Clasa de bază pentru OpMode-urile de tip `OpMode` (iterativ). Creează `Robot`, înregistrează comenzile `periodic()` în scheduler-ul Ivy și le execută în `init_loop` și `loop`.

## Date/Stare
- `robot` — instanța `Robot`, protejată (`protected`), disponibilă subclaselor.

## API public (comportament)
- `init()` — `Scheduler.reset()`, `new Robot(this)`, apoi `schedule(...)` pentru drivetrain, intake, shooter, vision, turret și `robot.periodic()`.
- `init_loop()` — `Scheduler.execute()`.
- `start()` — activează turela (`setOpModeActive(true)`).
- `loop()` — `Scheduler.execute()`.

## Dependențe
`Robot`, `Scheduler` și comenzile Ivy.

## Ce trebuie verificat la modificare
- Subclasele trebuie să apeleze `super.init()`, `super.init_loop()`, `super.start()`, `super.loop()`.
- Dacă adaugi un subsistem în `Robot`, adaugă-i `periodic()` aici.
- Când adaugi un OpMode linear, folosește modelul din `AutoOpMode`, nu această clasă.
