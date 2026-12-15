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

@Autonomous(name = "Hive Up Red", group = "Autonomous")
public class Auto_Hive_Up_Red extends LinearOpMode {

    // Start: langa peretele rosu, heading 180 (cu spatele spre spectatori)
    private static final Pose START_POSE = new Pose(58.0, 8.0, Math.toRadians(180.0));
    private static final Pose SHOOT_PRELOAD_POSE = new Pose(58, 25, Math.toRadians(180.0));
    private static final Pose COLLECT_CORNER_CONTROL_POSE = new Pose(30.84, 9.38, Math.toRadians(180.0));
    private static final Pose COLLECT_CORNER_POSE = new Pose(7.46, 6.91, Math.toRadians(180.0));
    private static final Pose SHOOT_HIVE_BACK_CONTROL_POSE = new Pose(31.88, 103.96, Math.toRadians(180.0));
    private static final Pose SHOOT_HIVE_BACK_POSE = new Pose(46, 118.63, Math.toRadians(180.0));
    private static final Pose FLOWER_HIVE_POSE = new Pose(47.11, 129.26, Math.toRadians(90.0));
    private static final Pose FLOWER_SIDE_CONTROL_POSE = new Pose(34.76, 108.76, Math.toRadians(180.0));
    private static final Pose FLOWER_SIDE_POSE = new Pose(12.7, 46.74, Math.toRadians(180.0));
    private static final Pose SHOOT_HIVE_FRONT_POSE = new Pose(38.27, 31.77, Math.toRadians(90.0));
    private static final Pose PARK_POSE = new Pose(8.34, 94.99, Math.toRadians(90.0));

    // Cat de aproape trebuie sa fie turela de coș inainte de a trage
    private static final double AIM_TOLERANCE_DEG = 2.0;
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

        Path toPreload = line(START_POSE, SHOOT_PRELOAD_POSE)
                .constant(START_POSE.heading());
        // Start -> ShootHiveBack, prin punctul de control; heading-ul ramane 180 tot drumul
        Path toCollectCorner = curve(SHOOT_PRELOAD_POSE, COLLECT_CORNER_CONTROL_POSE, COLLECT_CORNER_POSE)
                .constant(SHOOT_PRELOAD_POSE.heading());

        Path toShootHiveBack = curve(COLLECT_CORNER_POSE, SHOOT_HIVE_BACK_CONTROL_POSE, SHOOT_HIVE_BACK_POSE)
                .constant(COLLECT_CORNER_POSE.heading());

        Path toFlowerHive = line(SHOOT_HIVE_BACK_POSE, FLOWER_HIVE_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        Path toFlowerSide = curve(SHOOT_HIVE_BACK_POSE, FLOWER_SIDE_CONTROL_POSE, FLOWER_SIDE_POSE)
                .constant(SHOOT_HIVE_BACK_POSE.heading());

        Path toShootHiveFront = line(FLOWER_SIDE_POSE, SHOOT_HIVE_FRONT_POSE)
                .constant(FLOWER_SIDE_POSE.heading());

        Path toPark = line(SHOOT_HIVE_FRONT_POSE, PARK_POSE)
                .constant(SHOOT_HIVE_FRONT_POSE.heading());

        telemetry.addData("Selected Alliance", robot.getAlliance());
        telemetry.addData("Start Pose", START_POSE);
        telemetry.addData("Turret Mode", robot.turret.getMode());
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        robot.isAutoShooterAdjustmentEnabled = true;

        schedule(sequential(
                follow(follower, toPreload),

                race(
                        waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                        waitMs(AIM_WAIT_MS)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),
                parallel(
                        follow(follower, toCollectCorner),
                        instant(() -> robot.intake.on())
                ),

                parallel(
                        race (
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
                        instant(() -> robot.intake.stop()),
                        follow(follower, toShootHiveBack)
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
                        follow(follower,toShootHiveFront)
                ),
                instant(() -> ShootSalvoCommand.getSalvoCommand(robot)),
                waitMs(500),
                follow(follower, toPark)

        ));

        while (opModeIsActive()) {
            Scheduler.execute();
        }
    }
}
