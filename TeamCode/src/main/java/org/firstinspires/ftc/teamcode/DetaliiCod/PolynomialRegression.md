# PolynomialRegression.java

**Fișier:** `org/firstinspires/ftc/teamcode/util/PolynomialRegression.java`

## Rol
Fit pătratic `y = a·x² + b·x + c` prin metoda celor mai mici pătrate, folosit pentru a lega distanța de RPM și pitch-ul shooter-ului.

## Date/Stare
- `FitResult` — `a`, `b`, `c`, `rSquared`, `isValid`; `toString()` afișează ecuația.

## API public
- `fitQuadratic(List<Double> x, List<Double> y)`:
  - cere minim 3 puncte și minim 3 grupuri de distanțe separate de 8 inchi (`hasMinimumDistinctClusters`);
  - rezolvă sistemul 3×3 cu regula lui Cramer;
  - dacă determinantul e ~0, cade pe regresie liniară (`a = 0`);
  - calculează R².
- `hasMinimumDistinctClusters(xList, minClusters, minSeparationInches)` — sortare + numărare de grupuri.

## Dependențe
Doar `java.util`.

## Ce trebuie verificat la modificare
- `isValid = false` blochează salvarea în JSON (vezi `ShooterTuningTeleOp.calculateAndSaveRegressions`).
- Pragul de 8 inchi și minim 3 grupuri sunt hardcodate în `fitQuadratic`.
- Formula de fit trebuie să rămână aceeași ca în `ShooterSubsystem.updateSpeedForDistance` (`a*x² + b*x + c`).
