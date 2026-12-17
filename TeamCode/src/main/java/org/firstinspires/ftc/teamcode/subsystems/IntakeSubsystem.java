package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.configurables.IntakeConfig;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

public class IntakeSubsystem {

    public enum TelemetryLevel {
        NONE,
        MATCH,
        DEBUG
    }

    private DcMotor intakeMotor;
    private DcMotor transferMotor;
    private Servo intakeBarServo;
    private Servo stopperServo;
    private Telemetry telemetry;

    private Mode mode = Mode.OFF;
    private boolean slowMode = false;
    private double manualPower = 0.0;

    public IntakeSubsystem(HardwareMap hardwareMap) {
        this(hardwareMap, null);
    }

    public IntakeSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        transferMotor = hardwareMap.get(DcMotor.class, "transferMotor");
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intakeBarServo = hardwareMap.get(Servo.class, "intakeBar");
        raiseBar();

        stopperServo = hardwareMap.get(Servo.class, "stopperServo");
        blockStopper();
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public Mode getMode() {
        return mode;
    }

    public void setPower(double power) {
        intakeMotor.setPower(power);
        transferMotor.setPower(IntakeConfig.REVERSE_TRANSFER_MOTOR ? -power : power);
    }

    public void on() {
        mode = Mode.ON;
        manualPower = 0.0;
    }

    public void stop() {
        mode = Mode.OFF;
        manualPower = 0.0;
    }


    public void collectFlowerON() {
        mode = Mode.ON;
        manualPower = 0.0;
        lowerBar();
    }

    public void collectFlowerOFF() {
        mode = Mode.OFF;
        manualPower = 0.0;
        raiseBar();
    }

    public void reverse() {
        mode = Mode.REVERSE;
        manualPower = 0.0;
    }

    /**
     * Putere manuală din joystick. Se aplică doar cât timp mode e OFF.
     * Valoare între -1 și 1; 0 oprește motorul.
     */
    public void setManualPower(double power) {
        manualPower = Math.max(-1.0, Math.min(1.0, power));
    }

    public void toggle() {
        if (mode == Mode.ON) {
            stop();
        } else {
            on();
        }
    }

    public void slowDown() {
        slowMode = true;
    }

    public void speedUp() {
        slowMode = false;
    }

    public void startTransferOnly() {
        mode = Mode.TRANSFER_ONLY;
        manualPower = 0.0;
    }

    public void startIntakeOnly() {
        mode = Mode.INTAKE_ONLY;
        manualPower = 0.0;
    }

    public Command shortReverse() {
        return sequential(
                instant(this::reverse),
                waitMs(IntakeConfig.SHORT_REVERSE_TIME_MS),
                instant(this::stop),
                waitMs(40),
                instant(this::on)
        );
    }

    public Command periodic() {
        return infinite(() -> {
            double power = 0.0;
            switch (mode) {
                case ON:
                    power = slowMode ? IntakeConfig.SLOW_POWER : IntakeConfig.FAST_POWER;
                    setPower(power);
                    break;
                case TRANSFER_ONLY:
                    power = slowMode ? IntakeConfig.SLOW_POWER : IntakeConfig.FAST_POWER;
                    intakeMotor.setPower(0.0);
                    transferMotor.setPower(IntakeConfig.REVERSE_TRANSFER_MOTOR ? -power : power);
                    break;
                case INTAKE_ONLY:
                    power = slowMode ? IntakeConfig.SLOW_POWER : IntakeConfig.FAST_POWER;
                    intakeMotor.setPower(power);
                    transferMotor.setPower(0.0);
                    break;
                case REVERSE:
                    power = IntakeConfig.REVERSE_POWER;
                    setPower(power);
                    break;
                case OFF:
                default:
                    power = manualPower;
                    setPower(power);
                    break;
            }
        });
    }

    public void raiseBar() {
        intakeBarServo.setPosition(IntakeConfig.BAR_ZERO_POSITION);
    }

    public void lowerBar() {
        intakeBarServo.setPosition(IntakeConfig.BAR_COLLECT_POSITION);
    }

    public void setBarPosition(double position) {
        intakeBarServo.setPosition(position);
    }

    public double getBarPosition() {
        return intakeBarServo.getPosition();
    }

    public void blockStopper() {
        if (stopperServo != null) {
            stopperServo.setPosition(IntakeConfig.STOPPER_BLOCKED_POSITION);
        }
    }

    public void openStopper() {
        if (stopperServo != null) {
            stopperServo.setPosition(IntakeConfig.STOPPER_OPEN_POSITION);
        }
    }

    public boolean isStopperBlocked() {
        if (stopperServo == null) return true;
        return Math.abs(stopperServo.getPosition() - IntakeConfig.STOPPER_BLOCKED_POSITION) < 1e-3;
    }

    public double getStopperPosition() {
        return stopperServo != null ? stopperServo.getPosition() : IntakeConfig.STOPPER_BLOCKED_POSITION;
    }

    public void printTelemetry(Telemetry telemetry, TelemetryLevel level) {
        if (telemetry == null || level == TelemetryLevel.NONE) return;

        telemetry.addData("Intake Mode", mode + (slowMode ? " (SLOW)" : ""));
        telemetry.addData("Intake Bar Pos", intakeBarServo.getPosition());
        telemetry.addData("Stopper Gate", isStopperBlocked() ? "🔴 BLOCAT" : "🟢 DESCHIS");
    }

    public enum Mode {
        ON,
        OFF,
        REVERSE,
        TRANSFER_ONLY,
        INTAKE_ONLY
    }
}
