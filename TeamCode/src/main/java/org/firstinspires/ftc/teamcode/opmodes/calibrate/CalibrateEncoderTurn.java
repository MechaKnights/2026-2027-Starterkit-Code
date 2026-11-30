package org.firstinspires.ftc.teamcode.opmodes.calibrate;

import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.CalibrationMath;
import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.drive.Heading;
import org.firstinspires.ftc.teamcode.drive.TankDrive;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.opmodes.RobotFactory;
import org.firstinspires.ftc.teamcode.settings.TankDefaults;

/*
 * Corrects turns made by counting wheel rotations, with no student input.
 *
 * The robot spins one full turn by wheel encoders while the gyro measures how far it really
 * turned. This only matters on a robot that sometimes runs without its gyro; with the gyro
 * working, turns already steer by the gyro and need no correction.
 */
public final class CalibrateEncoderTurn extends CalibrationOpMode {
    private static final double TEST_DEGREES = 360;
    private static final double GIVE_UP_SECONDS = 15;

    private enum State { TURNING, REVIEW, DONE }

    private TankDrive drive;
    private State state;
    private double lastHeading;
    private double turned;
    private String note;

    @Override
    protected void setUp() {
        Drive built = RobotFactory.drive(hardwareMap, settings, calibration);
        if (!(built instanceof TankDrive)) {
            throw new ConfigError("This program is only for the 2-motor kit.");
        }
        drive = (TankDrive) built;
        if (!drive.hasGyro()) {
            throw new ConfigError("This program needs the Control Hub gyro to measure the turn. Add "
                    + "the IMU to the robot configuration with the name \"" + settings.imuName + "\".");
        }
    }

    @Override
    protected void showInstructions() {
        telemetry.addLine("The robot will spin one full turn to the left, on the spot.");
        telemetry.addLine("1. Put it on field tiles with clear space all around.");
        telemetry.addLine("2. Press START.");
        telemetry.addData("Current scale", "%.3f", calibration.get(Calibration.ENCODER_TURN_SCALE));
    }

    @Override
    protected void begin() {
        state = State.TURNING;
        turned = 0;
        note = null;
        lastHeading = drive.heading();
        drive.beginEncoderTurn(TEST_DEGREES, ((TankDefaults) settings).encoderTurnSpeed);
    }

    @Override
    protected void run() {
        switch (state) {
            case TURNING: {
                // The gyro reads -180 to 180, so add up the small changes to count past a half turn.
                double heading = drive.heading();
                turned += Heading.error(heading, lastHeading);
                lastHeading = heading;
                telemetry.addData("Turned", "%.1f degrees", turned);
                if (drive.update(getRuntime()) || getRuntime() > GIVE_UP_SECONDS) {
                    drive.stop();
                    state = State.REVIEW;
                }
                break;
            }
            case REVIEW:
                review();
                break;
            default:
                telemetry.addLine(note);
                break;
        }
    }

    private void review() {
        double current = calibration.get(Calibration.ENCODER_TURN_SCALE);
        double newScale = CalibrationMath.correctedScale(current, TEST_DEGREES, turned);
        telemetry.addData("Asked for", "%.0f degrees", TEST_DEGREES);
        telemetry.addData("Gyro measured", "%.1f degrees", turned);
        if (Double.isNaN(newScale)) {
            telemetry.addLine("That is too far off to be a calibration problem. Check trackWidthMm and "
                    + "the Control Hub mounting settings in TeamSettings, and look for a slipping wheel.");
            telemetry.addLine("B: close without saving.");
        } else {
            telemetry.addData("New scale", "%.3f (was %.3f)", newScale, current);
            telemetry.addLine("A: save.   B: cancel.");
            if (buttons.pressed("a", gamepad1.a)) {
                calibration.set(Calibration.ENCODER_TURN_SCALE, newScale);
                note = save() ? "Turn scale saved." : "The scale was NOT saved.";
                state = State.DONE;
            }
        }
        if (buttons.pressed("b", gamepad1.b)) {
            note = "Cancelled. Nothing was changed.";
            state = State.DONE;
        }
    }

    @Override
    protected void halt() {
        drive.stop();
    }
}
