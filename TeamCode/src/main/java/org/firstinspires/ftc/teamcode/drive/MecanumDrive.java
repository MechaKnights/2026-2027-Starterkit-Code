package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.auto.Step;
import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.mechanisms.Hardware;
import org.firstinspires.ftc.teamcode.settings.MecanumDefaults;

import java.util.Locale;

/*
 * Driving for the mecanum kit using wheel encoders and the Control Hub gyro. No odometry.
 *
 * drive() and strafe() measure distance from the wheel encoders and use the gyro to keep the
 * robot pointing the same way while it moves. turn() steers by the gyro.
 *
 * Wheel order everywhere: front left, front right, back left, back right.
 */
public final class MecanumDrive implements Drive, MotorCheck {
    private enum Mode { IDLE, DRIVE, STRAFE, TURN }

    private final MecanumDefaults settings;
    private final Calibration calibration;
    private final DcMotor[] motors = new DcMotor[4];
    private final String[] names;
    private final Gyro gyro;
    private final Settle settle = new Settle();

    private Mode mode = Mode.IDLE;
    private final int[] startTicks = new int[4];
    private double targetInches;
    private double maxPower;
    private double targetHeading = 0;
    private double lastErrorInches;
    private boolean manualMode = false;

    public MecanumDrive(HardwareMap map, MecanumDefaults settings, Calibration calibration) {
        this.settings = settings;
        this.calibration = calibration;
        names = new String[] {settings.frontLeftDriveName, settings.frontRightDriveName,
                settings.backLeftDriveName, settings.backRightDriveName};
        String[] what = {"front left", "front right", "back left", "back right"};
        String[] settingNames = {"frontLeftDriveName", "frontRightDriveName",
                "backLeftDriveName", "backRightDriveName"};
        boolean[] reversed = {settings.frontLeftDriveReversed, settings.frontRightDriveReversed,
                settings.backLeftDriveReversed, settings.backRightDriveReversed};

        for (int i = 0; i < 4; i++) {
            motors[i] = Hardware.get(map, DcMotor.class, names[i], what[i] + " drive motor", settingNames[i]);
            motors[i].setDirection(reversed[i] ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
            motors[i].setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motors[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motors[i].setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        gyro = new Gyro(map, settings);
        if (!gyro.isPresent()) {
            throw new ConfigError("The mecanum kit needs the Control Hub gyro to drive straight and to "
                    + "turn. Add the IMU to the robot configuration with the name \""
                    + settings.imuName + "\".");
        }
    }

    public double heading() {
        return gyro.heading();
    }

    @Override
    public void begin(Step move, double nowSeconds) {
        settle.reset();
        manualMode = false;
        setModes(DcMotor.RunMode.RUN_USING_ENCODER);
        for (int i = 0; i < 4; i++) {
            startTicks[i] = motors[i].getCurrentPosition();
        }
        switch (move.type) {
            case DRIVE:
                mode = Mode.DRIVE;
                targetInches = move.amount;
                maxPower = move.speedOr(settings.driveSpeed);
                break;
            case STRAFE:
                mode = Mode.STRAFE;
                targetInches = move.amount;
                maxPower = move.speedOr(settings.driveSpeed);
                break;
            default:
                mode = Mode.TURN;
                targetHeading = Heading.wrap(targetHeading + move.amount);
                maxPower = move.speedOr(settings.turnSpeed);
                break;
        }
        lastErrorInches = targetInches;
    }

    @Override
    public boolean update(double nowSeconds) {
        if (mode == Mode.IDLE) {
            return true;
        }
        double headingError = Heading.error(targetHeading, gyro.heading());

        if (mode == Mode.TURN) {
            double turn = Heading.turnPower(headingError, settings.turnGain, settings.turnMinPower,
                    maxPower, settings.turnToleranceDegrees);
            setPowers(MecanumMath.wheelPowers(0, 0, turn));
            return settle.update(turn == 0, nowSeconds, settings.moveSettleSeconds);
        }

        double[] moved = new double[4];
        for (int i = 0; i < 4; i++) {
            moved[i] = motors[i].getCurrentPosition() - startTicks[i];
        }
        boolean strafing = mode == Mode.STRAFE;
        double travelledInches = strafing
                ? ticksToInches(MecanumMath.leftTicks(moved)) / strafeFactor()
                : ticksToInches(MecanumMath.forwardTicks(moved)) / calibration.get(Calibration.DRIVE_SCALE);
        lastErrorInches = targetInches - travelledInches;

        double along = MecanumMath.approachPower(lastErrorInches, settings.driveGain,
                strafing ? settings.strafeMinPower : settings.driveMinPower,
                maxPower, settings.moveToleranceInches);
        // Keep pointing the same way while moving, so the robot does not curve off course.
        double steer = DriveMath.clamp(headingError * settings.headingHoldGain,
                -settings.headingHoldMaxPower, settings.headingHoldMaxPower);
        boolean onTarget = along == 0;
        setPowers(onTarget
                ? new double[4]
                : MecanumMath.wheelPowers(strafing ? 0 : along, strafing ? along : 0, steer));
        return settle.update(onTarget, nowSeconds, settings.moveSettleSeconds);
    }

    /** Wheel ticks needed per inch of sideways travel, relative to forward travel. */
    private double strafeFactor() {
        return settings.strafeTicksPerDriveTick * calibration.get(Calibration.STRAFE_SCALE);
    }

    private double ticksToInches(double ticks) {
        return DriveMath.ticksToInches(ticks, settings.wheelDiameterMm, settings.driveTicksPerRev);
    }

    private void setPowers(double[] powers) {
        for (int i = 0; i < 4; i++) {
            motors[i].setPower(powers[i]);
        }
    }

    private void setModes(DcMotor.RunMode runMode) {
        for (DcMotor motor : motors) {
            motor.setMode(runMode);
        }
    }

    /** Driver control. Each input is from -1 to 1; forward, left, and turning left are positive. */
    public void manual(double forward, double left, double turnLeft) {
        if (!manualMode) {
            manualMode = true;
            mode = Mode.IDLE;
            setModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        setPowers(MecanumMath.wheelPowers(forward, left, turnLeft));
    }

    @Override
    public void stop() {
        mode = Mode.IDLE;
        setPowers(new double[4]);
        if (manualMode) {
            manualMode = false;
            setModes(DcMotor.RunMode.RUN_USING_ENCODER);
        }
    }

    // ---- MotorCheck: used by the motor direction check ----

    @Override
    public int motorCount() {
        return 4;
    }

    @Override
    public String motorName(int index) {
        return names[index];
    }

    @Override
    public String reversedSettingName(int index) {
        return new String[] {"frontLeftDriveReversed", "frontRightDriveReversed",
                "backLeftDriveReversed", "backRightDriveReversed"}[index];
    }

    @Override
    public void setMotorPower(int index, double power) {
        if (!manualMode) {
            manualMode = true;
            mode = Mode.IDLE;
            setModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        for (int i = 0; i < 4; i++) {
            motors[i].setPower(i == index ? power : 0);
        }
    }

    @Override
    public int motorPosition(int index) {
        return motors[index].getCurrentPosition();
    }

    @Override
    public String status() {
        return String.format(Locale.US,
                "heading %.1f, target %.1f | %s, %.1f in to go | wheels FL %d FR %d BL %d BR %d",
                gyro.heading(), targetHeading, mode, mode == Mode.DRIVE || mode == Mode.STRAFE
                        ? lastErrorInches : 0.0,
                motors[0].getCurrentPosition(), motors[1].getCurrentPosition(),
                motors[2].getCurrentPosition(), motors[3].getCurrentPosition());
    }
}
