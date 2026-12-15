# IntakeSubsystem.java

**Fișier:** `org/firstinspires/ftc/teamcode/subsystems/IntakeSubsystem.java`

## Rol
Colectarea și transportul bilelor: motor intake, motor transfer, bara de intake (servo de poziție) și opritorul/gate (servo).

## Date/Stare
- `mode` — `ON`, `OFF`, `REVERSE` (mașină de stări simplă).
- `slowMode` — alege `SLOW_POWER` în loc de `FAST_POWER`.
- `manualPower` — putere din joystick, aplicată doar cât timp `mode` e `OFF`. `on()`, `stop()`, `reverse()`, `collectFlowerON()`, `collectFlowerOFF()` o pun la 0.
- `intakeMotor`, `transferMotor`, `intakeBarServo`, `stopperServo`.

## API public
- `setMode/getMode`, `on()`, `stop()`, `reverse()`, `toggle()`.
- `collectFlowerON()` — pune `mode = ON` și coboară bara (`lowerBar()`). `collectFlowerOFF()` — pune `mode = OFF` și ridică bara (`raiseBar()`).
- `slowDown()` / `speedUp()`.
- `setPower(p)` — aplică puterea și pe transfer (inversat dacă `REVERSE_TRANSFER_MOTOR`).
- `setManualPower(p)` — putere manuală între -1 și 1, folosită în `periodic()` doar în `OFF`.
- `shortReverse()` — comandă Ivy: reverse scurt, apoi `on()`.
- `periodic()` — comandă infinită care aplică puterea după `mode`.
- Bare: `raiseBar()`, `lowerBar()`, `setBarPosition()`, `getBarPosition()`.
- Gate: `blockStopper()`, `openStopper()`, `isStopperBlocked()`, `getStopperPosition()`.
- `printTelemetry(telemetry, level)`.

## Dependențe
`IntakeConfig` (puteri, timpi, poziții), motoare `intakeMotor` și `transferMotor`, servo `intakeBar` și `stopperServo`.

## Ce trebuie verificat la modificare
- În constructor bara se ridică și opritorul se blochează — starea de start trebuie păstrată.
- `ShootSalvoCommand` și OpMode-urile apelează direct `stop()`, `on()`, `blockStopper()`, `openStopper()`; păstrează aceste nume.
- Timpii și puterile stau în `IntakeConfig`, nu în cod.
