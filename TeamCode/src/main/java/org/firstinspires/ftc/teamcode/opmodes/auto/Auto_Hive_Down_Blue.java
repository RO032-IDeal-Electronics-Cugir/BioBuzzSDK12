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

@Autonomous(name = "Hive Down Blue", group = "Autonomous")
public class Auto_Hive_Down_Blue extends LinearOpMode {

    // Start: langa peretele rosu, heading 180 (cu spatele spre spectatori)
    private static final Pose START_POSE = new Pose(79.43, 6.79, Math.toRadians(0));
    private static final Pose FLOWER_HIVE_CONTROL_POSE = new Pose(90.57, 24.53, Math.toRadians(270.0));
    private static final Pose FLOWER_HIVE_POSE = new Pose(94.48, 11.99, Math.toRadians(270.0));
    private static final Pose SHOOT_HIVE_BACK_POSE = new Pose(104.48, 29.88, Math.toRadians(90.0));
    private static final Pose FLOWER_SIDE_POSE = new Pose(128.46, 94.76, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_FRONT_POSE = new Pose(101.25, 134.65, Math.toRadians(0));
    private static final Pose COLLECT_CORNER_CONTROL_POSE = new Pose(110.76, 132.22, Math.toRadians(0));
    private static final Pose COLLECT_CORNER_POSE = new Pose(134.14, 134.96, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_FRONT_CONTROL_POSE = new Pose(120.13, 125.89, Math.toRadians(0));
    private static final Pose PARK_POSE = new Pose(131.92, 46.26, Math.toRadians(270.0));

    // Cat de aproape trebuie sa fie turela de coș inainte de a trage
    private static final double AIM_TOLERANCE_DEG = 2.0;
    private static final long AIM_WAIT_MS = 1500;

    private Robot robot;

    @Override
    public void runOpMode() throws InterruptedException {
        Scheduler.reset();
        robot = new Robot(hardwareMap);
        robot.setAlliance(Alliance.BLUE);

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
                .constant(START_POSE.heading());

        Path toFlowerHive = curve(SHOOT_HIVE_BACK_POSE, FLOWER_HIVE_CONTROL_POSE, FLOWER_HIVE_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        Path toShootHiveBack = line(FLOWER_HIVE_POSE, SHOOT_HIVE_BACK_POSE)
                .constant(FLOWER_HIVE_POSE.heading());

        Path toFlowerSide = line(SHOOT_HIVE_BACK_POSE, FLOWER_SIDE_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        Path toShootHiveFront = line(FLOWER_SIDE_POSE, SHOOT_HIVE_FRONT_POSE)
                .constant(FLOWER_SIDE_POSE.heading());

        Path toCollectCorner = curve(SHOOT_HIVE_FRONT_POSE, COLLECT_CORNER_CONTROL_POSE, COLLECT_CORNER_POSE)
                .constant(SHOOT_HIVE_FRONT_POSE.heading());

        Path toShootHiveFront1 = curve(COLLECT_CORNER_POSE, SHOOT_HIVE_FRONT_CONTROL_POSE, SHOOT_HIVE_FRONT_POSE)
                .constant(COLLECT_CORNER_POSE.heading());

        Path toPark = line(SHOOT_HIVE_FRONT_POSE, PARK_POSE)
                .constant(SHOOT_HIVE_FRONT_POSE.heading());

        // Start -> ShootHiveBack, prin punctul de control; heading-ul ramane 180 tot drumul

        telemetry.addData("Selected Alliance", robot.getAlliance());
        telemetry.addData("Start Pose", START_POSE);
        telemetry.addData("Turret Mode", robot.turret.getMode());
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        robot.isAutoShooterAdjustmentEnabled = true;

        schedule(sequential(
                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        follow(follower, toPreload)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),

                parallel(
                        instant(() -> robot.intake.collectFlowerON()),
                        follow(follower, toFlowerHive)
                ),
                instant(() -> waitMs(2000)),

                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.collectFlowerOFF()),
                        follow(follower, toShootHiveBack)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),

                parallel(
                        instant(() -> robot.intake.collectFlowerON()),
                        follow(follower, toFlowerSide)
                ),
                instant(() -> waitMs(2000)),

                parallel(
                        race(
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.collectFlowerOFF()),
                        follow(follower, toShootHiveFront)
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
                        follow(follower, toShootHiveFront1)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),
                instant(() -> waitMs(500)),
                follow(follower, toPark)
        ));

        while (opModeIsActive()) {
            Scheduler.execute();
        }
    }
}