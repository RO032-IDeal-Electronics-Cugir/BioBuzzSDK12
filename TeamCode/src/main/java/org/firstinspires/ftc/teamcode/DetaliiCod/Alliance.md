# Alliance.java

**Fișier:** `org/firstinspires/ftc/teamcode/robot/Alliance.java`

## Rol
Enum simplu pentru alianța de meci, cu stare statică partajată între OpMode-uri.

## Date/Stare
- `RED`, `BLUE` — valorile posibile.
- `current` — alianța activă (implicit `RED`).
- `isAllianceSelected` — `true` după ce operatorul a ales alianța; folosit în telemetria de INIT.

## API public
Nu are metode. Se folosește direct: `Alliance.current`, `Alliance.isAllianceSelected`.

## Dependențe
Niciuna.

## Ce trebuie verificat la modificare
- `isAllianceSelected` se setează `false` în `VisionAlignTeleOp.init()` și `true` în `ShooterTuningTeleOp.init()` — ai grijă la ordinea în care rulează OpMode-urile.
- Starea e statică: se păstrează între OpMode-uri în același proces.
