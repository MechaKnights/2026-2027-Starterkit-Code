package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.auto.Step;
import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.mechanisms.Hardware;
import org.firstinspires.ftc.teamcode.settings.TankDefaults;

import java.util.Locale;

/*
 * Driving for the 2-motor kit.
 *
 * drive() counts wheel encoder ticks. turn() steers by the Control Hub's gyro, which is far more
 * accurate than counting wheel rotations because it does not care about wheel slip. If no gyro
 * is in the robot configuration, turn() falls back to counting wheel rotations.
 */
public final class TankDrive implements Drive, MotorCheck {
    private enum Mode { IDLE, DRIVE, GYRO_TURN, ENCODER_TURN }

    private final TankDefaults settings;
    private final Calibration calibration;
    private final DcMotor left;
    private final DcMotor right;
    private final Gyro gyro;
    private final Settle settle = new Settle();

    private Mode mode = Mode.IDLE;
    private int leftTarget;
    private int rightTarget;
    private double targetHeading = 0;
    private double turnMaxPower;
    private boolean manualMode = false;

    public TankDrive(HardwareMap map, TankDefaults settings, Calibration calibration) {
        this.settings = settings;
        this.calibration = calibration;
        left = Hardware.get(map, DcMotor.class, settings.leftDriveName, "left drive motor", "leftDriveName");
        right = Hardware.get(map, DcMotor.class, settings.rightDriveName, "right drive motor", "rightDriveName");

        left.setDirection(settings.leftDriveReversed ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        right.setDirection(settings.rightDriveReversed ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        left.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        right.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        gyro = new Gyro(map, settings);
    }

    /** True when turns are steered by the gyro, false when they count wheel rotations. */
    public boolean hasGyro() {
        return gyro.isPresent();
    }

    /** Degrees turned since INIT; left is positive. Zero when there is no gyro. */
    public double heading() {
        return gyro.heading();
    }

    @Override
    public void begin(Step move, double nowSeconds) {
        settle.reset();
        switch (move.type) {
            case DRIVE: {
                int ticks = ticks(move.amount);
                beginPositionMove(Mode.DRIVE, ticks, ticks, move.speedOr(settings.driveSpeed));
                break;
            }
            case TURN:
                // Aim at where the robot SHOULD be pointing, not where it happens to be, so a
                // small error in one turn is corrected by the next instead of adding up.
                targetHeading = Heading.wrap(targetHeading + move.amount);
                if (gyro.isPresent()) {
                    manualMode = false;
                    mode = Mode.GYRO_TURN;
                    turnMaxPower = move.speedOr(settings.turnSpeed);
                    left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                } else {
                    beginEncoderTurn(move.amount, move.speedOr(settings.encoderTurnSpeed));
                }
                break;
            default:
                // Validation stops a routine with strafe() before it starts, so this is a safety net.
                throw new ConfigError("The 2-motor kit cannot run " + move.describe() + ".");
        }
    }

    /**
     * Turns by counting wheel rotations, ignoring the gyro. Used when there is no gyro, and by
     * the turn calibration program, which compares this against the gyro.
     */
    public void beginEncoderTurn(double degrees, double power) {
        settle.reset();
        int ticks = (int) Math.round(rawTicks(DriveMath.tankTurnInches(degrees, settings.trackWidthMm))
                * calibration.get(Calibration.ENCODER_TURN_SCALE));
        beginPositionMove(Mode.ENCODER_TURN, -ticks, ticks, power);
    }

    /** Encoder ticks for a straight distance, corrected by this robot's drive calibration. */
    private int ticks(double inches) {
        return (int) Math.round(rawTicks(inches) * calibration.get(Calibration.DRIVE_SCALE));
    }

    private double rawTicks(double inches) {
        return DriveMath.inchesToTicks(inches, settings.wheelDiameterMm, settings.driveTicksPerRev);
    }

    private void beginPositionMove(Mode newMode, int leftDelta, int rightDelta, double power) {
        manualMode = false;
        mode = newMode;
        leftTarget = left.getCurrentPosition() + leftDelta;
        rightTarget = right.getCurrentPosition() + rightDelta;
        left.setTargetPosition(leftTarget);
        right.setTargetPosition(rightTarget);
        left.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        right.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        left.setPower(power);
        right.setPower(power);
    }

    @Override
    public boolean update(double nowSeconds) {
        boolean arrived;
        switch (mode) {
            case GYRO_TURN: {
                double error = Heading.error(targetHeading, heading());
                double power = Heading.turnPower(error, settings.turnGain, settings.turnMinPower,
                        turnMaxPower, settings.turnToleranceDegrees);
                left.setPower(-power);
                right.setPower(power);
                arrived = power == 0;
                break;
            }
            case DRIVE:
            case ENCODER_TURN: {
                double toleranceTicks = Math.abs(DriveMath.inchesToTicks(settings.moveToleranceInches,
                        settings.wheelDiameterMm, settings.driveTicksPerRev));
                arrived = Math.abs(leftTarget - left.getCurrentPosition()) <= toleranceTicks
                        && Math.abs(rightTarget - right.getCurrentPosition()) <= toleranceTicks;
                break;
            }
            default:
                return true;
        }

        return settle.update(arrived, nowSeconds, settings.moveSettleSeconds);
    }

    @Override
    public void stop() {
        manualMode = false;
        mode = Mode.IDLE;
        left.setPower(0);
        right.setPower(0);
        left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    /** Driver control: power for each side, from -1 to 1. */
    public void manual(double leftPower, double rightPower) {
        if (!manualMode) {
            manualMode = true;
            mode = Mode.IDLE;
            left.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            right.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        left.setPower(DriveMath.clamp(leftPower, -1, 1));
        right.setPower(DriveMath.clamp(rightPower, -1, 1));
    }

    // ---- MotorCheck: used by the motor direction check ----

    @Override
    public int motorCount() {
        return 2;
    }

    @Override
    public String motorName(int index) {
        return index == 0 ? settings.leftDriveName : settings.rightDriveName;
    }

    @Override
    public String reversedSettingName(int index) {
        return index == 0 ? "leftDriveReversed" : "rightDriveReversed";
    }

    @Override
    public void setMotorPower(int index, double power) {
        manual(index == 0 ? power : 0, index == 1 ? power : 0);
    }

    @Override
    public int motorPosition(int index) {
        return (index == 0 ? left : right).getCurrentPosition();
    }

    @Override
    public String status() {
        String gyroText = !gyro.isPresent()
                ? "NO GYRO, turns use wheel encoders"
                : String.format(Locale.US, "heading %.1f, target %.1f", heading(), targetHeading);
        return String.format(Locale.US, "%s | wheels L %d R %d",
                gyroText, left.getCurrentPosition(), right.getCurrentPosition());
    }
}
