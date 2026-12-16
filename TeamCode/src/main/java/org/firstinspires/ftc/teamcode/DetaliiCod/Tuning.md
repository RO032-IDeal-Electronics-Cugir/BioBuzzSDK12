# pedro/Tuning.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/Tuning.java`
**Actualizat:** 16.12.2026

## Rol
Punctul unde sunt declarate tunerele Pedro Pathing. Fiecare metodă `@Tuner` apare în dashboard-ul Pedro și rulează o procedură din `pedro.procedures`.

## Conținut
- `mecanumTuner()` — `MecanumTuner` (direcțiile motoarelor).
- `tests()` — `Tests` cu Mecanum, Pinpoint și Foresight create din `Constants`.
- `pinpointTuner()` — `PinpointTuner` fără șasiu, deci offset-urile se fac manual.
- `foresightTuner()` — `ForesightTuner` cu Pinpoint și Mecanum din `Constants`.

## Proceduri din `pedro.procedures`
- `MecanumTuner`, `Tests`, `PinpointTuner`, `ForesightTuner` — folosite în `Tuning`.
- `AutoOffsets` — ajutor pentru offset-uri automate, folosit de `PinpointTuner`, `OctoQuadTuner` și `TwoWheelTuner`.
- `OTOSTuner`, `OctoQuadTuner`, `ThreeWheelTuner`, `ThreeWheelIMUTuner`, `TwoWheelTuner` — tunere generate, neînregistrate acum în `Tuning`.

## Dependențe
`Constants`, `pedro.procedures` (`MecanumTuner`, `Tests`, `PinpointTuner`, `ForesightTuner`).

## Ce trebuie verificat la modificare
- Un tuner nou trebuie să aibă `@Tuner` și `public static`, altfel nu apare în dashboard.
- Probele primesc configurația din `Constants`; nu hardcoda valori aici.
- Fișierele `procedures/*` sunt generate de bibliotecă. Unele au modificări locale (de exemplu `ForesightTuner`, `Tests`); modificările sunt descrise în fișierele `.md` ale fiecărei proceduri.
