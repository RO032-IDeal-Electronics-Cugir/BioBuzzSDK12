# PDController.java

**Fișier:** `org/firstinspires/ftc/teamcode/util/PDController.java`

## Rol
Controller PD cu feedforward static și deadband. Ieșirea e limitată la [-1, 1], deci se poate da direct la puterea unui motor sau la `turn`.

## Date/Stare
- `kP`, `kD`, `kF` — câștigurile.
- `tolerance` — deadband; sub el ieșirea e 0 și starea se resetează.
- `lastError`, `timer` (`ElapsedTime`) — derivata se calculează pe `dt` real.

## API public
- `calculate(error, tolerance)` — setează toleranța, calculează `kP*error + kD*derivative`, adaugă `kF` cu semnul ieșirii, limitează la ±1.
- `isWithinTolerance(error)`.
- `reset()` — șterge eroarea anterioară și timer-ul.
- `setKp`, `setKd`, `setKf`, `setTolerance`, `getTolerance`.

## Dependențe
`ElapsedTime` din FTC SDK.

## Ce trebuie verificat la modificare
- Are P, D și F — nu are integrare (I).
- `dt` e limitat la 0.02 s când timer-ul raportează 0.
- `VisionAlignCommand` și `VisionAlignTeleOp` îl folosesc; semnul erorii vine din `tx`.
