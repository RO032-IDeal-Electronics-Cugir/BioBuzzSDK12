# pedro/Tuning.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/Tuning.java`

## Rol
Punctul unde sunt declarate tunerele Pedro Pathing. Fiecare metodă `@Tuner` apare în dashboard-ul Pedro și rulează o procedură din `pedro.procedures`.

## Conținut
- `mecanumTuner()` — `MecanumTuner`.
- `tests()` — `Tests` cu Mecanum, Pinpoint și Foresight din `Constants`.
- `pinpointTuner()` — `PinpointTuner`.
- `foresightTuner()` — `ForesightTuner`.

## Dependențe
`Constants`, `pedro.procedures` (`MecanumTuner`, `Tests`, `PinpointTuner`, `ForesightTuner`).

## Ce trebuie verificat la modificare
- Un tuner nou trebuie să aibă `@Tuner` și `public static`, altfel nu apare în dashboard.
- Probele primesc configurația din `Constants`; nu hardcoda valori aici.
- Fișierele `procedures/*` sunt generate de bibliotecă — nu le edita manual.
