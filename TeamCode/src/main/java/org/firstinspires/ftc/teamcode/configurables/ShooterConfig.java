package org.firstinspires.ftc.teamcode.configurables;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Config
@Configurable
public class ShooterConfig {
    public static String COEFFICIENTS_SOURCE = "DEFAULTS (Fișier negăsit)";

    // Specificații Hardware Motor (Encoder Ticks per Revoluție)
    // Implicit: 28.0 ticks/rev pentru motoare 1:1 (ex. GoBILDA 6000 RPM / REV HD Hex bare motor)
    public static double MOTOR_TICKS_PER_REV = 28.0;

    // Direcție Hardware Motoare (Motoare montate în oglindă pe robot)
    public static DcMotorSimple.Direction POLLEN_MOTOR_DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static DcMotorSimple.Direction NECTAR_MOTOR_DIRECTION = DcMotorSimple.Direction.FORWARD;

    // Al doilea motor Pollen (nume hardware "pollenMotor1"), cu roată de diametru diferit.
    // Roata mare (pollenMotor) are 72 mm, roata mică (pollenMotor1) are 32 mm -> 72 / 32 = 2.25.
    // Cele două roți au ținte separate: roata mare primește RPM-ul din JSON/regresie,
    // roata mică are ținta ei proprie, fixă (POLLEN1_TARGET_RPM).
    public static boolean POLLEN1_ENABLED = true;
    public static double POLLEN1_RATIO = 2.25; // Păstrat doar ca referință (diametre); nu se mai folosește la calculul țintei.
    public static DcMotorSimple.Direction POLLEN1_MOTOR_DIRECTION = DcMotorSimple.Direction.REVERSE;
    public static double POLLEN1_MOTOR_TICKS_PER_REV = 28.0;
    public static double POLLEN1_MAX_RPM = 6000.0;
    public static double POLLEN1_MIN_RPM = 0.0;
    // Ținta proprie a roții mici: sub maximul fizic (6000), cu ~1000 RPM rezervă pentru sarcină.
    public static double POLLEN1_TARGET_RPM = 5000.0;
    public static double POLLEN1_RPM_TOLERANCE_RPM = 250.0;

    // Coeficienți Hardware PIDF pentru Control Loop pe REV Hub
    public static boolean ENABLE_CUSTOM_PIDF = true;

    // Coeficienți PIDF Pollen Motor (P, I, D, F)
    public static double POLLEN_PIDF_P = 100.0;
    public static double POLLEN_PIDF_I = 0.0;
    public static double POLLEN_PIDF_D = 0.0;
    public static double POLLEN_PIDF_F = 14.0;

    // Coeficienți PIDF Al Doilea Motor Pollen (P, I, D, F)
    // F ≈ 32767 / V_max_ticks. La țintă dublă, F scade la jumătate față de POLLEN_PIDF_F.
    public static double POLLEN1_PIDF_P = 100.0;
    public static double POLLEN1_PIDF_I = 0.0;
    public static double POLLEN1_PIDF_D = 0.0;
    public static double POLLEN1_PIDF_F = 12.0;

    // Coeficienți PIDF Nectar Motor (P, I, D, F)
    public static double NECTAR_PIDF_P = 50.0;
    public static double NECTAR_PIDF_I = 0.0;
    public static double NECTAR_PIDF_D = 0.0;
    public static double NECTAR_PIDF_F = 15.0;

    // Coeficienți Regresie Polinomială pentru Shooter POLLEN (Distanță in inchi -> RPM)
    public static double POLLEN_RPM_A = 0.0;
    public static double POLLEN_RPM_B = 20.0;
    public static double POLLEN_RPM_C = 1500.0;

    public static double POLLEN_PITCH_A = 0.0;
    public static double POLLEN_PITCH_B = 0.002;
    public static double POLLEN_PITCH_C = 0.40;

    // Coeficienți Regresie Polinomială pentru Shooter NECTAR (Distanță in inchi -> RPM)
    public static double NECTAR_RPM_A = 0.0;
    public static double NECTAR_RPM_B = 20.0;
    public static double NECTAR_RPM_C = 1500.0;

    public static double NECTAR_PITCH_A = 0.0;
    public static double NECTAR_PITCH_B = 0.002;
    public static double NECTAR_PITCH_C = 0.40;

    public static double TARGET_RPM = 2500.0;

    // Valori implicite Shooter & Limite Mecanice (Configurabile în FTCDashboard / Panels)
    public static double DEFAULT_POLLEN_RPM = 2500.0;
    public static double DEFAULT_NECTAR_RPM = 2500.0;
    public static double DEFAULT_POLLEN_PITCH = 0.946;
    public static double DEFAULT_NECTAR_PITCH = 0.85;

    public static double MAX_RPM = 6000.0;
    public static double MIN_RPM = 0.0;

    public static double MAX_PITCH_POSITION = 0.945;
    public static double MIN_PITCH_POSITION = 0.740;

    // Secvență Lansare Salvă Automată (Configurabilă în Panels UI)
    public static double RPM_TOLERANCE_RPM = 250.0;
    public static long MAX_SPINUP_WAIT_MS = 3000;
    public static long SALVO_DURATION_MS = 1500;
}

