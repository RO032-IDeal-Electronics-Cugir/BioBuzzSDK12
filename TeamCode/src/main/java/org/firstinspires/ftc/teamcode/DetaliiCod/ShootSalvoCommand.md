# ShootSalvoCommand.java

**Fișier:** `org/firstinspires/ftc/teamcode/commands/ShootSalvoCommand.java`

## Rol
Secvența completă de lansare în salvă, construită din comenzi Ivy. Clasa e un utilitar static, nu o comandă instanțiată.

## Date/Stare
- `activeSalvoCommand` (static) — comanda curentă, ca să poată fi anulată și interogată.

## API public
- `getSalvoCommand(Robot)` — construiește secvența:
  1. spin-up: pornește shooter-ul, blochează opritorul, oprește intake-ul;
  2. așteaptă până la RPM țintă **sau** `MAX_SPINUP_WAIT_MS` (race);
  3. deschide opritorul și pornește intake-ul;
  4. alimentează `SALVO_DURATION_MS`;
  5. `stopSalvo(robot)`.
- `toggleSalvo(robot)` — pornește sau oprește salvă.
- `stopSalvo(robot)` — anulează comanda, oprește shooter-ul, intake-ul și blochează opritorul.
- `isSalvoRunning()` — `true` cât timp comanda e programată.

## Dependențe
`Robot`, `ShooterConfig` (`RPM_TOLERANCE_RPM`, `MAX_SPINUP_WAIT_MS`, `SALVO_DURATION_MS`), `IntakeSubsystem`, `ShooterSubsystem`.

## Ce trebuie verificat la modificare
- `AutoOpMode`, `VisionAlignTeleOp` și `ShooterTuningTeleOp` apelează aceste metode statice.
- `toggleSalvo` păstrează referința în câmp static: un singur salvă poate rula o dată.
- Timpii se schimbă în `ShooterConfig`, nu aici.
