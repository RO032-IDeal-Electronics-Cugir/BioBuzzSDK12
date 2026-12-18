package org.firstinspires.ftc.teamcode.opmodes;

import android.content.Context;
import android.content.SharedPreferences;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.commands.ShootSalvoCommand;
import org.firstinspires.ftc.teamcode.commands.VisionAlignCommand;
import org.firstinspires.ftc.teamcode.configurables.FindingBallConfig;
import org.firstinspires.ftc.teamcode.configurables.TurretConfig;
import org.firstinspires.ftc.teamcode.robot.Alliance;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.util.PDController;

@TeleOp(name = "Vision Align TeleOp (Command-Based)", group = "Competition")
public class VisionAlignTeleOp extends RobotOpMode {

    // Pozitia salvata de Hive Up Red
    private static final String PREFS = "biobuzz_pose";
    private static final String KEY_X = "x";
    private static final String KEY_Y = "y";
    private static final String KEY_H = "h";

    private PDController pdController;
    private VisionAlignCommand visionAlignCommand;
    private boolean gateTriggerPrevPressed = false;

    @Override
    public void init() {
        super.init();
        Alliance.isAllianceSelected = false;

        pdController = new PDController(
                FindingBallConfig.P_GAIN,
                FindingBallConfig.D_GAIN,
                FindingBallConfig.F_GAIN,
                FindingBallConfig.TOLERANCE_DEGREES
        );
        visionAlignCommand = new VisionAlignCommand(robot, pdController);

        robot.intake.raiseBar();

        // Retine pozitia din autonomie daca exista; altfel aplica pozitia implicita conform alianței curente
        robot.drivetrain.usePreviousStartingPose();
        SharedPreferences sp = hardwareMap.appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Follower follower = robot.drivetrain.getFollower();
        if (follower != null && sp.contains(KEY_X) && sp.contains(KEY_Y) && sp.contains(KEY_H)) {
            follower.setPose(new Pose(
                    sp.getFloat(KEY_X, 0.0f),
                    sp.getFloat(KEY_Y, 0.0f),
                    sp.getFloat(KEY_H, 0.0f)
            ));
        }
        com.pedropathing.math.Pose currentPose = robot.drivetrain.getPose();
        if (Math.abs(currentPose.x()) < 1e-3 && Math.abs(currentPose.y()) < 1e-3 && Math.abs(currentPose.heading()) < 1e-3) {
            double startX = (robot.getAlliance() == Alliance.BLUE) ? TurretConfig.BLUE_START_X : TurretConfig.RED_START_X;
            double startY = (robot.getAlliance() == Alliance.BLUE) ? TurretConfig.BLUE_START_Y : TurretConfig.RED_START_Y;
            double startHeadingDeg = (robot.getAlliance() == Alliance.BLUE) ? TurretConfig.BLUE_START_HEADING_DEG : TurretConfig.RED_START_HEADING_DEG;

            robot.drivetrain.setStartingPose(new com.pedropathing.math.Pose(
                    startX,
                    startY,
                    Math.toRadians(startHeadingDeg)
            ));
        }
    }

    @Override
    public void init_loop() {
        super.init_loop();

        if (gamepad2.leftBumperWasPressed()) {
            robot.setAlliance(Alliance.RED);
            if (robot.drivetrain.getFollower() != null) {
                robot.drivetrain.setStartingPose(new Pose(
                        TurretConfig.RED_START_X,
                        TurretConfig.RED_START_Y,
                        Math.toRadians(TurretConfig.RED_START_HEADING_DEG)
                ));
            }
        } else if (gamepad2.rightBumperWasPressed()) {
            robot.setAlliance(Alliance.BLUE);
            if (robot.drivetrain.getFollower() != null) {
                robot.drivetrain.setStartingPose(new Pose(
                        TurretConfig.BLUE_START_X,
                        TurretConfig.BLUE_START_Y,
                        Math.toRadians(TurretConfig.BLUE_START_HEADING_DEG)
                ));
            }
        }

        robot.updateTelemetry(Robot.RobotTelemetryMode.INIT);
    }

    @Override
    public void start() {
        super.start();
        robot.isAutoShooterAdjustmentEnabled = true;

        if (!Alliance.isAllianceSelected) {
            robot.turret.setMode(TurretSubsystem.Mode.LOCK_FORWARD);
        }
    }
    @Override
    public void loop() {
        super.loop();

        pdController.setKp(FindingBallConfig.P_GAIN);
        pdController.setKd(FindingBallConfig.D_GAIN);
        pdController.setKf(FindingBallConfig.F_GAIN);
        pdController.setTolerance(FindingBallConfig.TOLERANCE_DEGREES);

        // Gamepad 1 - Control Drivetrain
        double forward = -gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double turn = gamepad1.right_trigger - gamepad1.left_trigger;
        double manualIntake = gamepad1.right_stick_y;

        if (gamepad1.shareWasPressed()) {
            robot.drivetrain.toggleDriveMode();
        }

        robot.drivetrain.drive(forward, strafe, turn);

        // Gamepad 1 - Bara la intake
        if (gamepad1.dpadUpWasPressed()) {
            robot.intake.raiseBar();
        } else if (gamepad1.dpadDownWasPressed()) {
            robot.intake.lowerBar();
        }

        // Gamepad 1 - Stick dreapta: intake manual (sus = trage înăuntru, jos = scoate)
        // Merge doar dacă intake-ul nu e pornit din butoane și nu rulează o salvă.
        if (!ShootSalvoCommand.isSalvoRunning() && robot.intake.getMode() == IntakeSubsystem.Mode.OFF) {
            double power = (Math.abs(manualIntake) > 0.05) ? -manualIntake : 0.0;
            robot.intake.setManualPower(power);
        } else {
            robot.intake.setManualPower(0.0);
        }

        // Gamepad 2 - R1: Shooting cu salvă (pornire/oprire salva completă)
        if (gamepad2.rightBumperWasPressed()) {
            ShootSalvoCommand.toggleSalvo(robot);
        }

        // Gamepad 2 - L2: Deschidere/închidere opritor salvă
        boolean gateTriggerPressed = gamepad2.left_trigger > 0.5;
        if (gateTriggerPressed && !gateTriggerPrevPressed
                && !ShootSalvoCommand.isSalvoRunning()) {
            if (robot.intake.isStopperBlocked()) {
                robot.intake.openStopper();
            } else {
                robot.intake.blockStopper();
            }
        }
        gateTriggerPrevPressed = gateTriggerPressed;

        // Gamepad 1 - Cross: pornire/oprire intake; Triunghi: colectare flori (bara jos + intake pornit / oprit)
        if (!ShootSalvoCommand.isSalvoRunning()) {
            if (gamepad1.crossWasPressed()) {
                if (robot.intake.getMode() == IntakeSubsystem.Mode.ON) {
                    robot.intake.stop();
                } else {
                    robot.intake.on();
                    robot.intake.blockStopper();
                }
            }
            if (gamepad1.triangleWasPressed()) {
                if (robot.intake.getMode() == IntakeSubsystem.Mode.ON) {
                    robot.intake.collectFlowerOFF();
                } else {
                    robot.intake.collectFlowerON();
                    robot.intake.blockStopper();
                }
            }
        }

        // Gamepad 2 - Control Moduri Turelă
        if (gamepad2.triangleWasPressed()) {
            robot.turret.setMode(TurretSubsystem.Mode.AUTO_AIM);
        } else if (gamepad2.squareWasPressed()) {
            robot.turret.setMode(TurretSubsystem.Mode.MANUAL);
        } else if (gamepad2.circleWasPressed()) {
            // Resetare turelă la 0 grade
            robot.turret.resetEncoder();
            robot.turret.setManualTargetAngleDeg(0.0);
        } else if (gamepad2.crossWasPressed()) {
            robot.turret.setMode(TurretSubsystem.Mode.LOCK_FORWARD);
        }

        // Gamepad 2 - Mișcare manuală turelă cu stick dreapta sau RPM shooter cu DPad
        if (robot.turret.getMode() == TurretSubsystem.Mode.MANUAL) {
            double stick = gamepad2.right_stick_x;
            if (Math.abs(stick) > 0.1) {
                robot.turret.adjustManualAngle(-stick * 1.0);
            }
        } else {
            if (gamepad2.dpadUpWasPressed()) {
                robot.shooter.increaseRPM(100);
            }
            if (gamepad2.dpadDownWasPressed()) {
                robot.shooter.decreaseRPM(100);
            }
        }

        // Gamepad 2 - L1: Reset Heading Field-Centric
        if (gamepad2.leftBumperWasPressed()) {
            robot.drivetrain.resetHeading();
        }

        telemetry.addData("Sloth Status", "HOT RELOAD WORKS PROPERLY!");

        // Telemetrie Live Target & Pitch Calculat din Funcție
        double distanceInches = robot.turret.getCurrentDistanceInches();
        telemetry.addData("📏 Distanță Turelă -> HIVE", String.format(java.util.Locale.US, "%.2f in (%.2f m)", distanceInches, distanceInches * 0.0254));
        telemetry.addData("🌸 Pollen Target RPM", String.format(java.util.Locale.US, "%.0f RPM (Măsurat: %.0f RPM)", robot.shooter.getPollenRPM(), robot.shooter.getPollenCurrentRPM()));
        telemetry.addData("🌸 Pollen Target Pitch", String.format(java.util.Locale.US, "%.3f", robot.shooter.getPollenPitchPosition()));
        telemetry.addData("🍯 Nectar Target RPM", String.format(java.util.Locale.US, "%.0f RPM (Măsurat: %.0f RPM)", robot.shooter.getNectarRPM(), robot.shooter.getNectarCurrentRPM()));
        telemetry.addData("🍯 Nectar Target Pitch", String.format(java.util.Locale.US, "%.3f", robot.shooter.getNectarPitchPosition()));

        robot.updateTelemetry(Robot.RobotTelemetryMode.MATCH);
    }
}
