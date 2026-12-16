# pedro/procedures/MecanumTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/MecanumTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru direcțiile motoarelor șasiului mecanum. Este înregistrat în `Tuning.mecanumTuner()` și generează `MecanumConfig` pentru `Constants.drivetrainConfig`.

## Date/Stare
- `Direction` — `FORWARD` sau `REVERSE` (cu nume afișate în dashboard).
- `SpinMotor` — OpMode ajutător care învârte un motor la putere 0.5 până la Stop.

## Comportament
- Cere numele din HardwareMap pentru cele patru motoare: față stânga, față dreapta, spate stânga, spate dreapta.
- Pentru fiecare roată: afișează diagrama cu roata respectivă, pornește motorul, apoi întreabă dacă s-a învârtit motorul corect și în ce direcție.
- Dacă motorul care s-a învârtit nu e cel așteptat, tunerul se oprește cu mesaj de eroare (porturi sau configurare greșită).
- La final scrie rezultatele și codul Java pentru `MecanumConfig`.

## API public
- `MecanumTuner()` — constructorul folosit de `Tuning`.

## Dependențe
`DcMotor`, `Display.fourWheelBot`, `Procedure`, `TuningOpMode`.

## Ce trebuie verificat la modificare
- Numele motoarelor din tuner trebuie să fie aceleași cu cele din `Constants.drivetrainConfig` (`fl`, `fr`, `bl`, `br`) și din `DrivetrainSubsystem`.
- Direcțiile standard ale robotului: stânga `REVERSE`, dreapta `FORWARD`.
- Tunerul învârte motoarele cu roțile ridicate sau cu robotul liber; nu ține robotul pe teren în timpul probei.
