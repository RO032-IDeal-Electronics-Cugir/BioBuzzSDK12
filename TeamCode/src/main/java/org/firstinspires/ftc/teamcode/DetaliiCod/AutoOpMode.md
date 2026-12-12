# AutoOpMode.java

**Fișier:** `org/firstinspires/ftc/teamcode/opmodes/AutoOpMode.java`

## Rol
Autonomie minimală, bazată pe comenzi Ivy. Selectează alianța în INIT, urmează o linie dreaptă cu Pedro Pathing și lansează o salvă.

## Comportament
- `@Autonomous(name = "Robot Auto Command-Based")`.
- În INIT: `Scheduler.reset()`, creează `Robot(hardwareMap)`, programează toate `periodic()`.
- Poziția de start vine din `TurretConfig` (`RED_START_*` sau `BLUE_START_*`).
- Selectare alianță: `gamepad1.b` / `gamepad2.left_bumper` → RED; `gamepad1.x` / `gamepad2.right_bumper` → BLUE. Schimbă și poziția follower-ului.
- După start: activează auto-aim pentru shooter, pornește intake-ul și urmează `path1` (linie de 24 inchi), apoi `ShootSalvoCommand.getSalvoCommand(robot)`.

## Dependențe
`Robot`, `TurretConfig`, `Alliance`, `ShootSalvoCommand`, Pedro `Follower`, `line`, `follow`, grupuri Ivy.

## Ce trebuie verificat la modificare
- Folosește constructorul `Robot(HardwareMap)` — fără telemetrie.
- Ruta e hardcodată: `line(startPose, x + 24, y, heading).constant(heading)`.
- Bucla finală doar apelează `Scheduler.execute()`; nu bloca firul cu `sleep`.
- Nu are `finally` de oprire: dacă adaugi mecanisme, oprește-le la sfârșit.
