# IntakeConfig.java

**Fișier:** `org/firstinspires/ftc/teamcode/configurables/IntakeConfig.java`
**Actualizat:** 16.12.2026

## Rol
Constante pentru intake: puteri, timpi și poziții servo. Se pot modifica live din Panels.

## Valori
| Câmp | Implicit | Rol |
|---|---|---|
| `FAST_POWER` | 1.0 | Puterea în modul normal. |
| `SLOW_POWER` | 0.5 | Puterea în modul slow. |
| `REVERSE_POWER` | -1.0 | Puterea la reverse. |
| `SHORT_REVERSE_TIME_MS` | 150 | Durata `shortReverse()`. |
| `REVERSE_TRANSFER_MOTOR` | false | Invertează motorul de transfer. |
| `BAR_ZERO_POSITION` | 0.0285 | Bara ridicată (557 µs). |
| `BAR_COLLECT_POSITION` | 0.367 | Bara coborâtă. |
| `STOPPER_BLOCKED_POSITION` | 1.0 | Opritor blocat. |
| `STOPPER_OPEN_POSITION` | 0.80 | Opritor deschis. |

## Dependențe
Folosit de `IntakeSubsystem`, `ShootSalvoCommand`.

## Ce trebuie verificat la modificare
- Pozițiile servo sunt calibrate pe robot; schimbarea lor afectează colectarea și salva.
- Nu e adnotat cu `@Config` (FTC Dashboard), doar cu `@Configurable` (Panels).
