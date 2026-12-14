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
    // Viteza la suprafață: v = pi * D * n. Pentru roată de jumătate din diametru, n trebuie dublu.
    // Deci RPM_1 = POLLEN1_RATIO * RPM_pollen. Cu roată la jumătate, pune 2.0.
    public static boolean POLLEN1_ENABLED = true;
    public static double POLLEN1_RATIO = 2.0;
    public static DcMotorSimple.Direction POLLEN1_MOTOR_DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static double POLLEN1_MOTOR_TICKS_PER_REV = 28.0;
    public static double POLLEN1_MAX_RPM = 6000.0;
    public static double POLLEN1_MIN_RPM = 0.0;

    // Coeficienți Hardware PIDF pentru Control Loop pe REV Hub
    public static boolean ENABLE_CUSTOM_PIDF = true;

    // Coeficienți PIDF Pollen Motor (P, I, D, F)
    public static double POLLEN_PIDF_P = 100.0;
    public static double POLLEN_PIDF_I = 0.0;
    public static double POLLEN_PIDF_D = 0.0;
    public static double POLLEN_PIDF_F = 19.0;

    // Coeficienți PIDF Al Doilea Motor Pollen (P, I, D, F)
    // F ≈ 32767 / V_max_ticks. La țintă dublă, F scade la jumătate față de POLLEN_PIDF_F.
    public static double POLLEN1_PIDF_P = 100.0;
    public static double POLLEN1_PIDF_I = 0.0;
    public static double POLLEN1_PIDF_D = 0.0;
    public static double POLLEN1_PIDF_F = 9.5;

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
    public static double DEFAULT_POLLEN_PITCH = 0.85;
    public static double DEFAULT_NECTAR_PITCH = 0.85;

    public static double MAX_RPM = 6000.0;
    public static double MIN_RPM = 0.0;

    public static double MAX_PITCH_POSITION = 0.865;
    public static double MIN_PITCH_POSITION = 0.535;

    // Secvență Lansare Salvă Automată (Configurabilă în Panels UI)
    public static double RPM_TOLERANCE_RPM = 250.0;
    public static long MAX_SPINUP_WAIT_MS = 4000;
    public static long SALVO_DURATION_MS = 5000;
}

