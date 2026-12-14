package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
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

    // Punct de control: trage curba spre stanga, ca sa nu taie coșul
    private static final Pose HIVE_BACK_CONTROL_POSE = new Pose(30.84, 9.38, Math.toRadians(180.0));

    // ShootHiveBack: pozitia de tragere din spatele stupului
    private static final Pose SHOOT_HIVE_BACK_POSE = new Pose(7.46, 6.91, Math.toRadians(180.0));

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

        // Start -> ShootHiveBack, prin punctul de control; heading-ul ramane 180 tot drumul
        Path toShootHiveBack = curve(START_POSE, HIVE_BACK_CONTROL_POSE, SHOOT_HIVE_BACK_POSE)
                .constant(START_POSE.heading());

        telemetry.addData("Selected Alliance", robot.getAlliance());
        telemetry.addData("Start Pose", START_POSE);
        telemetry.addData("Turret Mode", robot.turret.getMode());
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        robot.isAutoShooterAdjustmentEnabled = true;

        schedule(sequential(
                race(
                        waitUntil(() -> robot.turret.isAimed(AIM_TOLERANCE_DEG)),
                        waitMs(AIM_WAIT_MS)
                ),
                ShootSalvoCommand.getSalvoCommand(robot),
                follow(follower, toShootHiveBack)
        ));

        while (opModeIsActive()) {
            Scheduler.execute();
        }
    }
}
