# FindingBallConfig.java

**Fișier:** `org/firstinspires/ftc/teamcode/configurables/FindingBallConfig.java`

## Rol
Constante pentru alinierea pe bilă și pentru distanța calculată din cameră. Se pot modifica live din FTC Dashboard și Panels.

## Valori
| Câmp | Implicit | Rol |
|---|---|---|
| `P_GAIN` | 0.015 | Câștig proporțional pentru `turn`. |
| `D_GAIN` | 0.0 | Câștig derivativ. |
| `F_GAIN` | 0.0 | Feedforward static. |
| `TOLERANCE_DEGREES` | 3.0 | Deadband pentru `tx`. |
| `VISION_ALPHA` | 0.15 | Coeficientul filtrului EMA. |
| `CAMERA_HEIGHT_CM` | 12.0 | Înălțimea camerei. |
| `BALL_CENTER_HEIGHT_CM` | 4.0 | Înălțimea centrului bilei. |
| `CAMERA_PITCH_DEGREES` | 15.5 | Unghiul de înclinare al camerei. |

## Dependențe
Folosit de `VisionSubsystem`, `VisionAlignCommand`, `VisionAlignTeleOp`.

## Ce trebuie verificat la modificare
- Modificarea geometriei camerei schimbă `getDistanceToTargetCm()`.
- Câștigurile se citesc la fiecare `loop()` în `VisionAlignTeleOp`.
