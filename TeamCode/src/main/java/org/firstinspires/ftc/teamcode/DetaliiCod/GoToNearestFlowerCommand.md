# GoToNearestFlowerCommand.java

**Fișier:** `org/firstinspires/ftc/teamcode/commands/GoToNearestFlowerCommand.java`
**Actualizat:** 16.12.2026

## Rol
Clasă utilitară statică pentru florile din teren. Ține pozițiile florilor și alege floarea cea mai apropiată de robot. Se folosește din `VisionAlignTeleOp` (DPad stânga, gamepad 1), împreună cu `hold(follower, targetPose)` din Ivy.

## Date/Stare
- `FLOARE_JOS` = (94, 13, 270°).
- `FLOARE_DREAPTA` = (128, 94, 0°).
- `FLOARE_SUS` = (47, 129, 90°).
- `FLOARE_STANGA` = (13, 47, 180°).
- Coordonatele sunt în inchi, heading-ul e în radiani (`Math.toRadians`).
- `enum FlowerLocation { JOS, DREAPTA, SUS, STANGA }`.
- Clasa nu are stare; toate câmpurile și metodele sunt statice.

## API public
- `getClosestFlower(Pose currentPose)` — întoarce `FlowerLocation` pentru floarea cu distanța euclidiană minimă; dacă `currentPose == null`, întoarce `JOS`.

## Comportament
- Calculează distanța de la `currentPose` la fiecare din cele 4 flori cu `Math.hypot(dx, dy)`.
- Alege minimul; la egalitate câștigă prima verificare (JOS, apoi DREAPTA, SUS, STANGA).

## Dependențe
`com.pedropathing.math.Pose` (`x()`, `y()`).

## Ce trebuie verificat la modificare
- Coordonatele și heading-urile florilor trebuie să corespundă terenului și sistemului Pedro.
- Comanda de mers la floare (`hold(follower, targetPose)`) e programată în `VisionAlignTeleOp`, nu aici.
- Lista are 4 flori; dacă se adaugă altele, trebuie extins `enum`-ul și `getClosestFlower`.
- Nu se apelează `Scheduler.reset()` din teleop, pentru că ar anula `periodic()`-urile din `RobotOpMode`.
