# DrivetrainSubsystem.java

**Fișier:** `org/firstinspires/ftc/teamcode/subsystems/DrivetrainSubsystem.java`

## Rol
Șasiul mecanum. Oferă conducere robot-centrică și field-centrică, plus acces la poziția robotului prin Pedro Follower (sau Pinpoint, ca rezervă).

## Date/Stare
- `follower` — Follower Pedro; poate fi `null` dacă `Constants.create` eșuează.
- `localizer` — `PinpointLocalizer` de rezervă când follower-ul lipsește.
- `poseTransfer` (static) — ultima poziție, folosită la `usePreviousStartingPose()`.
- `isFieldCentric` — modul de conducere; `headingOffset` — offset pentru `resetHeading()`.

## API public
- `update()` — actualizează follower/localizer și salvează poziția în `poseTransfer`.
- `drive(forward, strafe, turn[, alliance, applySquareTurn])` — alege modul de conducere.
- `driveRobotCentric` / `driveFieldCentric` — calculele de putere pe cele 4 roți, cu `signedSquare` și normalizare.
- `toggleDriveMode`, `setFieldCentric`, `isFieldCentric`, `resetHeading`.
- `getPose`, `getHeading`, `setStartingPose`, `usePreviousStartingPose`.
- `periodic()` — comandă infinită care apelează `update()`.
- `printTelemetry(telemetry, level)`, `isBusy()`, `getFollower()`, `getLocalizer()`.

## Dependențe
`pedro.Constants`, `Alliance`, `Follower`, `PinpointLocalizer`, motoare `fl`, `bl`, `fr`, `br`.

## Ce trebuie verificat la modificare
- Numele motoarelor și direcțiile trebuie să rămână identice cu `Constants.drivetrainConfig`.
- În field-centric, alianța `BLUE` adaugă `PI` la heading; `y *= 1.1` compensează frecarea.
- `TurretSubsystem` și OpMode-urile depind de `getPose()` — nu schimba semnul/unitatea (inchi, radiani).
- Motoarele au `BRAKE`; schimbarea la `FLOAT` schimbă comportamentul la oprire.
