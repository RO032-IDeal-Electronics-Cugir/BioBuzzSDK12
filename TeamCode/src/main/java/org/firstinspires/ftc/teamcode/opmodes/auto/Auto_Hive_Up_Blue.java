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

import android.content.Context;
import android.content.SharedPreferences;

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
    private static final Pose START_POSE = new Pose(83.6, 133.6, Math.toRadians(270.0));
    private static final Pose COLLECT_CORNER_CONTROL_POSE = new Pose(109.82, 111.93, Math.toRadians(80.0));
    private static final Pose COLLECT_CORNER_POSE = new Pose(134.04, 134.06, Math.toRadians(80.0));
    private static final Pose SHOOT_HIVE_BACK_CONTROL_POSE = new Pose(109.72, 37.64, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_BACK_POSE = new Pose(84.79, 22.58, Math.toRadians(0));
    private static final Pose FLOWER_HIVE_POSE = new Pose(94.49, 12.34, Math.toRadians(270.0));
    private static final Pose FLOWER_SIDE_CONTROL_POSE = new Pose(106.84, 32.84, Math.toRadians(0));
    private static final Pose FLOWER_SIDE_POSE = new Pose(128.9, 94.86, Math.toRadians(0));
    private static final Pose SHOOT_HIVE_FRONT_POSE = new Pose(83.7, 117.5, Math.toRadians(267.0));
    private static final Pose PARK_CONTROL_POSE = new Pose(122.21, 89.33, Math.toRadians(270.0));
    private static final Pose PARK_POSE = new Pose(133.5, 44.64, Math.toRadians(270.0));

    // Cat de aproape trebuie sa fie turela de coș inainte de a trage
    private static final double AIM_TOLERANCE_DEG = 2.0;
    private static final long AIM_WAIT_MS = 1500;

    // Ultima pozitie a robotului (folosita ca start in Vision Align TeleOp)
    private static final String PREFS = "biobuzz_pose";
    private static final String KEY_X = "x";
    private static final String KEY_Y = "y";
    private static final String KEY_H = "h";
    private static final long POSE_SAVE_INTERVAL_MS = 500;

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
                .linear(START_POSE.heading(), SHOOT_HIVE_FRONT_POSE.heading());

        Path toCollectCorner = curve(SHOOT_HIVE_FRONT_POSE, COLLECT_CORNER_CONTROL_POSE, COLLECT_CORNER_POSE)
                .linear(SHOOT_HIVE_FRONT_POSE.heading(), COLLECT_CORNER_POSE.heading());

        Path toShootHiveFront = curve(COLLECT_CORNER_POSE, COLLECT_CORNER_POSE, SHOOT_HIVE_FRONT_POSE)
                .linear(COLLECT_CORNER_POSE.heading(), SHOOT_HIVE_FRONT_POSE.heading());

        Path toShootHiveBack2 = line(FLOWER_HIVE_POSE, SHOOT_HIVE_BACK_POSE)
                .linear(FLOWER_HIVE_POSE.heading(), SHOOT_HIVE_BACK_POSE.heading());

        Path toFlowerHive = line(SHOOT_HIVE_BACK_POSE, FLOWER_HIVE_POSE)
                .linear(SHOOT_HIVE_BACK_POSE.heading(), FLOWER_HIVE_POSE.heading());

        Path toFlowerSide = curve(SHOOT_HIVE_BACK_POSE, FLOWER_SIDE_CONTROL_POSE, FLOWER_SIDE_POSE)
                .linear(SHOOT_HIVE_BACK_POSE.heading(), FLOWER_SIDE_POSE.heading());

        Path toShootHiveBack3 = curve(FLOWER_SIDE_POSE, FLOWER_SIDE_CONTROL_POSE, SHOOT_HIVE_BACK_POSE)
                .linear(FLOWER_SIDE_POSE.heading(), SHOOT_HIVE_BACK_POSE.heading());

//        Path toShootHiveFront = line(FLOWER_SIDE_POSE, SHOOT_HIVE_FRONT_POSE)
//                .constant(FLOWER_SIDE_POSE.heading());

        Path toPark = curve(SHOOT_HIVE_FRONT_POSE, PARK_CONTROL_POSE, PARK_POSE)
                .linear(SHOOT_HIVE_FRONT_POSE.heading(), PARK_POSE.heading());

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
                ShootSalvoCommand.getSalvoCommand(robot),

                // Final auto: adu turela la 0 si reseteaza encoderul


                parallel(
                        follow(follower, toCollectCorner),
                        instant(() -> robot.intake.on())
                ),

                parallel(
                        race (
                                waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                                waitMs(AIM_WAIT_MS)
                        ),
//                        instant(() -> robot.intake.stop()),
                        follow(follower, toShootHiveFront)
                ),
                parallel(
                        instant(() -> robot.intake.stop()),
                        ShootSalvoCommand.getSalvoCommand(robot)
                ),
                follow(follower, toPark),

                instant(() -> robot.turret.setMode(TurretSubsystem.Mode.LOCK_FORWARD)),
                race(
                        waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                        waitMs(AIM_WAIT_MS)
                ),
                instant(() -> robot.turret.resetEncoder())

               /* parallel(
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

       */));

        SharedPreferences sp = hardwareMap.appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long lastPoseSaveMs = 0;
        while (opModeIsActive()) {
            Scheduler.execute();

            long nowMs = System.currentTimeMillis();
            if (nowMs - lastPoseSaveMs >= POSE_SAVE_INTERVAL_MS) {
                lastPoseSaveMs = nowMs;
                if (follower != null) {
                    Pose pose = robot.drivetrain.getPose();
                    sp.edit()
                            .putFloat(KEY_X, (float) pose.x())
                            .putFloat(KEY_Y, (float) pose.y())
                            .putFloat(KEY_H, (float) pose.heading())
                            .apply();
                }
            }
        }
    }
}