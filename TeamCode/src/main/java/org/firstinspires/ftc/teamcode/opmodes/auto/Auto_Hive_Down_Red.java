package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.commands.ShootSalvoCommand;
import org.firstinspires.ftc.teamcode.robot.Alliance;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;

@Autonomous(name = "Hive Down Red", group = "Autonomous")
public class Auto_Hive_Down_Red extends LinearOpMode {

    // Start: langa peretele rosu, heading 180 (cu spatele spre spectatori)
    private static final Pose START_POSE = new Pose(62.2, 134.8, Math.toRadians(270.0));
    private static final Pose SHOOT_HIVE_BACK_POSE = new Pose(58.92, 118.59, Math.toRadians(270.0));
    private static final Pose FLOWER_HIVE_CONTROL_POSE = new Pose(51.03, 117.07, Math.toRadians(90.0));
    private static final Pose FLOWER_HIVE_POSE = new Pose(47.11, 129.61, Math.toRadians(90.0));
    private static final Pose FLOWER_SIDE_POSE = new Pose(13.14, 46.84, Math.toRadians(180.0));
//    private static final Pose SHOOT_HIVE_FRONT_POSE = new Pose(40.34, 6.95, Math.toRadians(180.0));
    private static final Pose COLLECT_CORNER_CONTROL_POSE = new Pose(30.84, 9.38, Math.toRadians(180.0));
    private static final Pose COLLECT_CORNER_POSE = new Pose(7.46, 6.91, Math.toRadians(180.0));
    private static final Pose PARK_CONTROL_POSE = new Pose(30.59, 47.59, Math.toRadians(180.0));
//    private static final Pose SHOOT_HIVE_FRONT_CONTROL_POSE = new Pose(21.47, 15.7, Math.toRadians(90.0));
    private static final Pose PARK_POSE = new Pose(9.48, 116.96, Math.toRadians(0));

    // Cat de aproape trebuie sa fie turela de coș inainte de a trage
    private static final double AIM_TOLERANCE_DEG = 1.0;
    private static final long AIM_WAIT_MS = 1500;

    private Robot robot;

    @Override
    public void runOpMode() throws InterruptedException {
        Scheduler.reset();
        robot = new Robot(hardwareMap);
        robot.setAlliance(Alliance.RED);

        // Turela pe AIM: catre cosul RED (directia de camp ~90 grade), in timp ce robotul sta la 180
        robot.turret.setMode(TurretSubsystem.Mode.AUTO_AIM);
        robot.turret.setOpModeActive(true);

        schedule(
                robot.drivetrain.periodic(),
                robot.intake.periodic(),
                robot.shooter.periodic(),
                robot.vision.periodic(),
                robot.turret.periodic(),
                robot.periodic()
        );

        Follower follower = robot.drivetrain.getFollower();
        if (follower != null) {
            follower.setPose(START_POSE);
        }

        Path toPreload = line(START_POSE, SHOOT_HIVE_BACK_POSE)
                .linear(START_POSE.heading(), SHOOT_HIVE_BACK_POSE.heading());

        Path toFlowerHive = curve(SHOOT_HIVE_BACK_POSE, FLOWER_HIVE_CONTROL_POSE, FLOWER_HIVE_POSE)
                .linear(SHOOT_HIVE_BACK_POSE.heading(), FLOWER_HIVE_POSE.heading());

        Path toShootHiveBack1 = line(FLOWER_HIVE_POSE, SHOOT_HIVE_BACK_POSE)
                .linear(FLOWER_HIVE_POSE.heading(), SHOOT_HIVE_BACK_POSE.heading());

        Path toFlowerSide = line(SHOOT_HIVE_BACK_POSE, FLOWER_SIDE_POSE)
                .linear(SHOOT_HIVE_BACK_POSE.heading(), FLOWER_SIDE_POSE.heading());

        Path toShootHiveBack2 = line(FLOWER_SIDE_POSE, SHOOT_HIVE_BACK_POSE)
                .linear(FLOWER_SIDE_POSE.heading(), SHOOT_HIVE_BACK_POSE.heading());

        Path toCollectCorner = curve(SHOOT_HIVE_BACK_POSE, COLLECT_CORNER_CONTROL_POSE, COLLECT_CORNER_POSE)
                .linear(SHOOT_HIVE_BACK_POSE.heading(), COLLECT_CORNER_POSE.heading());

//        Path toShootHiveFront1 = curve(COLLECT_CORNER_POSE, SHOOT_HIVE_FRONT_CONTROL_POSE, SHOOT_HIVE_FRONT_POSE)
//                .constant(COLLECT_CORNER_POSE.heading());

        Path toPark = line(SHOOT_HIVE_BACK_POSE, PARK_POSE)
                .linear(SHOOT_HIVE_BACK_POSE.heading(), PARK_POSE.heading());

        // Start -> ShootHiveBack, prin punctul de control; heading-ul ramane 180 tot drumul

        telemetry.addData("Selected Alliance", robot.getAlliance());
        telemetry.addData("Start Pose", START_POSE);
        telemetry.addData("Turret Mode", robot.turret.getMode());
        telemetry.addData("Folder / Fisier", TurretSubsystem.getLocationDiagnostics());
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        robot.isAutoShooterAdjustmentEnabled = true;

        // Salvare continua a pozitiei in lastLocation.json (thread de fundal, fara blocarea buclei)
        schedule(robot.turret.transferLocation("Auto_Hive_Down_Red"));

        schedule(sequential(
                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        follow(follower, toPreload)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),

                /*parallel(
                        instant(() -> robot.intake.collectFlowerON()),
                        follow(follower, toFlowerHive)
                ),
                waitMs(2000),

                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.collectFlowerOFF()),
                        follow(follower, toShootHiveBack1)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),

                parallel(
                        instant(() -> robot.intake.collectFlowerON()),
                        follow(follower, toFlowerSide)
                ),
                waitMs(2000),

                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.collectFlowerOFF()),
                        follow(follower, toShootHiveBack2)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),

                parallel(
                        instant(() -> robot.intake.on()),
                        follow(follower, toCollectCorner)
                ),

                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.stop()),
                        follow(follower, toPark)
                )*/
                parallel(
                        instant(() -> robot.turret.setMode(TurretSubsystem.Mode.LOCK_FORWARD)),
                        follow(follower, toPark)
                ),

                race(
                        waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                        waitMs(AIM_WAIT_MS)
                ),
                instant(() -> robot.turret.saveLastLocationNow())
                // SCOS INTENTIONAT: resetEncoder() nu se mai apeleaza la finalul auto-ului,
                // ca turela sa isi pastreze zero-ul pana in teleop.
                // instant(() -> robot.turret.resetEncoder())
        ));

        while (opModeIsActive()) {
            Scheduler.execute();
            telemetry.addData("Alianță / Auto", robot.getAlliance() + " / Auto_Hive_Down_Red");
            telemetry.addData("Puncte Salvate (X, Y, H, Turela)", String.format(java.util.Locale.US,
                    "%.2f in, %.2f in, %.2f°, %.2f°",
                    robot.turret.getSavedX(), robot.turret.getSavedY(),
                    robot.turret.getSavedHeadingDeg(), robot.turret.getSavedTurretAngleDeg()));
            telemetry.addData("Scrieri / Status fisier", robot.turret.getSavedWriteCount() + " / " + TurretSubsystem.lastLocationStatus);
            telemetry.addData("Cale fisier", TurretSubsystem.getLocationFilePath());
            telemetry.addData("Eroare fisier", TurretSubsystem.lastLocationError);
            telemetry.addData("Folder / Fisier", TurretSubsystem.getLocationDiagnostics());
            telemetry.update();
        }

        // Salvare fortata la sfarsitul auto-ului, inainte de oprirea programului
        robot.turret.saveLastLocationNow();
        telemetry.addData("Puncte Salvate (X, Y, H, Turela)", String.format(java.util.Locale.US,
                "%.2f in, %.2f in, %.2f°, %.2f°",
                robot.turret.getSavedX(), robot.turret.getSavedY(),
                robot.turret.getSavedHeadingDeg(), robot.turret.getSavedTurretAngleDeg()));
        telemetry.addData("Status lastLocation", TurretSubsystem.lastLocationStatus);
        telemetry.addData("Folder / Fisier", TurretSubsystem.getLocationDiagnostics());
        telemetry.update();
    }
}