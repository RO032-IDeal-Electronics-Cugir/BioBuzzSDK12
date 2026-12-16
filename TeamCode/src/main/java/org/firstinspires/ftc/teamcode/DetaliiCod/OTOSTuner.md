# pedro/procedures/OTOSTuner.java

**Fișier:** `org/firstinspires/ftc/teamcode/pedro/procedures/OTOSTuner.java`
**Actualizat:** 16.12.2026

## Rol
Tuner pentru localizatorul OTOS. Nu este înregistrat în `Tuning` (fișier generat pentru bibliotecă, nefolosit pe robotul actual).

## Date/Stare
- Subclase-proceduri: `OTOSLinearScalar`, `OTOSAngularScalar`, `OTOSOffsets`.
- Limita acceptată pentru scalari: 0.873 … 1.127 (`outOfRange`).

## Comportament
- Cere numele din HardwareMap (implicit `otos`), distanța de împins (implicit 48 in) și numărul de rotații complete (implicit 10). Respinge valori nepozitive.
- `OTOSAngularScalar` — robotul se rotește `turns` rotații complete; scalarul = `|2π·turns / unghi_total|`.
- `OTOSLinearScalar` — robotul este împins înainte `distance` inci; scalarul = `|distance / x|`.
- `OTOSOffsets` — robotul este rotit ~180° în jurul centrului; offset-ul vine din `AutoOffsets.turnOffset`.
- Se oprește cu mesaj dacă un pas nu măsoară mișcare sau dacă scalarul iese din interval.
- La final scrie rezultatele și codul Java pentru `OTOSConfig`.

## API public
- `OTOSTuner()`.

## Dependențe
`OTOSConfig`, `OTOSLocalizer`, `AutoOffsets`, `TuningOpMode`, `Pose`, `Vector2D`, `Angle`.

## Ce trebuie verificat la modificare
- Pentru a-l folosi, adaugă un `@Tuner` în `Tuning` cu `new OTOSTuner()`.
- Împinge robotul exact distanța cerută și fără rotire; rotește-l exact numărul de rotații cerut.
- Offset-urile și scalarii depind de montajul OTOS; verifică pe robot.
