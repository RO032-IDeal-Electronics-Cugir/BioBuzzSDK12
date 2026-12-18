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

@Autonomous(name = "Hive Up Blue", group = "Autonomous")
public class Auto_Hive_Up_Blue extends LinearOpMode {

    // Start: langa peretele rosu, heading 180 (cu spatele spre spectatori)
    private static final Pose START_POSE = new Pose(83.6, 133.6, Math.toRadians(0));
    private static final Pose COLLECT_CORNER_CONTROL_POSE = new Pose(110.76, 132.22, Math.toRadians(0));
    private static final Pose COLLECT_CORNER_POSE = new Pose(134.14, 134.69, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_BACK_CONTROL_POSE = new Pose(109.72, 37.64, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_BACK_POSE = new Pose(84.79, 22.58, Math.toRadians(0));
    private static final Pose FLOWER_HIVE_POSE = new Pose(94.49, 12.34, Math.toRadians(270.0));
    private static final Pose FLOWER_SIDE_CONTROL_POSE = new Pose(106.84, 32.84, Math.toRadians(0));
    private static final Pose FLOWER_SIDE_POSE = new Pose(128.9, 94.86, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_FRONT_POSE = new Pose(103.33, 109.83, Math.toRadians(270.0));
    private static final Pose PARK_POSE = new Pose(129.72, 24.99, Math.toRadians(270.0));

    // Cat de aproape trebuie sa fie turela de coș inainte de a trage
    private static final double AIM_TOLERANCE_DEG = 1.0;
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

        Path toPreload = line(START_POSE, SHOOT_HIVE_FRONT_POSE)
                .constant(START_POSE.heading());

        Path toCollectCorner = curve(SHOOT_HIVE_FRONT_POSE, COLLECT_CORNER_CONTROL_POSE, COLLECT_CORNER_POSE)
                .constant(SHOOT_HIVE_FRONT_POSE.heading());

        Path toShootHiveBack1 = curve(COLLECT_CORNER_POSE, SHOOT_HIVE_BACK_CONTROL_POSE, SHOOT_HIVE_BACK_POSE)
                .constant(COLLECT_CORNER_POSE.heading());

        Path toShootHiveBack2 = line(FLOWER_HIVE_POSE, SHOOT_HIVE_BACK_POSE)
                .constant(FLOWER_HIVE_POSE.heading());

        Path toFlowerHive = line(SHOOT_HIVE_BACK_POSE, FLOWER_HIVE_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        Path toFlowerSide = curve(SHOOT_HIVE_BACK_POSE, FLOWER_SIDE_CONTROL_POSE, FLOWER_SIDE_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        Path toShootHiveBack3 = curve(FLOWER_SIDE_POSE, FLOWER_SIDE_CONTROL_POSE, SHOOT_HIVE_BACK_POSE)
                .constant(FLOWER_SIDE_POSE.heading());

//        Path toShootHiveFront = line(FLOWER_SIDE_POSE, SHOOT_HIVE_FRONT_POSE)
//                .constant(FLOWER_SIDE_POSE.heading());

        Path toPark = line(SHOOT_HIVE_BACK_POSE, PARK_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        telemetry.addData("Selected Alliance", robot.getAlliance());
        telemetry.addData("Start Pose", START_POSE);
        telemetry.addData("Turret Mode", robot.turret.getMode());
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        robot.isAutoShooterAdjustmentEnabled = true;

        schedule(sequential(
                parallel(
                        parallel(
                                race(
                                        waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                        waitMs(AIM_WAIT_MS)
                                )
                        ),
                        follow(follower, toPreload)
                ),
                ShootSalvoCommand.getSalvoCommand(robot)


                /*parallel(
                        follow(follower, toCollectCorner),
                        instant(() -> robot.intake.on())
                ),

                parallel(
                        race (
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.stop()),
                        follow(follower, toShootHiveBack1)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),

                parallel(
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
                        follow(follower, toShootHiveBack2)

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
                        follow(follower,toShootHiveBack3)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),
                waitMs(500),
                follow(follower, toPark)

       */ ));

        while (opModeIsActive()) {
            Scheduler.execute();
        }
    }
}