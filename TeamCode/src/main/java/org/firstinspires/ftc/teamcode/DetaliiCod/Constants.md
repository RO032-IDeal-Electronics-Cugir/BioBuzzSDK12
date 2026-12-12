# pedro/Constants.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/Constants.java`

## Rol
Configurația Pedro Pathing pentru robot: șasiu mecanum, localizator Pinpoint și algoritm de frânare Foresight.

## Conținut
- `drivetrainConfig` (`MecanumConfig`) — numele motoarelor `fl`, `fr`, `bl`, `br` și direcțiile (stânga REVERSE, dreapta FORWARD).
- `localizerConfig` (`PinpointConfig`) — nume „pinpoint”, tip pod 4 bare, offset-uri X/Y, direcții encodere, unitate inci.
- `foresightConfig` (`ForesightConfig`) — controllere de translație, coast/brake, feedback de heading, coeficienți de frânare, viteze și decelerații maxime.
- `create(HardwareMap)` — construiește `Follower` cu Pinpoint, Mecanum și Foresight.

## Dependențe
`DrivetrainSubsystem` (prin `Constants.create`), `Tuning`, `pedro.procedures.*`.

## Ce trebuie verificat la modificare
- Offset-urile podurilor (`xPodOffset`, `yPodOffset`) sunt măsurate pe robot; nu le rotunzi.
- Numele motoarelor trebuie să fie identice cu cele din `DrivetrainSubsystem` și din `hardwareMap.md`.
- Valorile Foresight se obțin cu tunerele din `Tuning`; nu le edita manual fără măsurătoare.
