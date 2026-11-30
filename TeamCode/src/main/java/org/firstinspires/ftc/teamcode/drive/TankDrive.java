package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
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
    private final IMU imu;

    private Mode mode = Mode.IDLE;
    private int leftTarget;
    private int rightTarget;
    private double targetHeading = 0;
    private double turnMaxPower;
    private double settledSince = Double.NaN;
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

        imu = map.tryGet(IMU.class, settings.imuName);
        if (imu != null) {
            RevHubOrientationOnRobot orientation;
            try {
                orientation = new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.valueOf(settings.hubLogoFacing.name()),
                        RevHubOrientationOnRobot.UsbFacingDirection.valueOf(settings.hubUsbFacing.name()));
            } catch (RuntimeException e) {
                throw new ConfigError("hubLogoFacing " + settings.hubLogoFacing + " with hubUsbFacing "
                        + settings.hubUsbFacing + " is not a possible way to mount a Control Hub. "
                        + "Check both settings in TeamSettings.");
            }
            imu.initialize(new IMU.Parameters(orientation));
            imu.resetYaw();
        }
    }

    /** True when turns are steered by the gyro, false when they count wheel rotations. */
    public boolean hasGyro() {
        return imu != null;
    }

    /** Degrees turned since INIT; left is positive. Zero when there is no gyro. */
    public double heading() {
        return imu == null ? 0 : imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }

    @Override
    public void begin(Step move, double nowSeconds) {
        settledSince = Double.NaN;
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
                if (imu != null) {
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
        settledSince = Double.NaN;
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

        if (!arrived) {
            settledSince = Double.NaN;
            return false;
        }
        if (Double.isNaN(settledSince)) {
            settledSince = nowSeconds;
        }
        return nowSeconds - settledSince >= settings.moveSettleSeconds;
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
        String gyro = imu == null
                ? "NO GYRO, turns use wheel encoders"
                : String.format(Locale.US, "heading %.1f, target %.1f", heading(), targetHeading);
        return String.format(Locale.US, "%s | wheels L %d R %d",
                gyro, left.getCurrentPosition(), right.getCurrentPosition());
    }
}
