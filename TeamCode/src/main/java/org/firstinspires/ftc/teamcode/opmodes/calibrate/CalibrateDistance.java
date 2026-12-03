package org.firstinspires.ftc.teamcode.opmodes.calibrate;

import org.firstinspires.ftc.teamcode.auto.Step;
import org.firstinspires.ftc.teamcode.auto.Steps;
import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.CalibrationMath;
import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.opmodes.RobotFactory;

/*
 * Corrects how far the robot really travels.
 *
 * The robot drives (or strafes) a set distance. A student measures how far it actually went with
 * a tape measure and dials that in with the gamepad. The robot works out the correction and
 * saves it.
 */
public final class CalibrateDistance extends CalibrationOpMode {
    private static final double TEST_INCHES = 48;
    private static final double GIVE_UP_SECONDS = 12;

    private enum State { MOVING, MEASURING, DONE }

    private final boolean strafe;
    private final String key;
    private Drive drive;
    private State state;
    private double measured;
    private String note;

    public CalibrateDistance(boolean strafe) {
        this.strafe = strafe;
        this.key = strafe ? Calibration.STRAFE_SCALE : Calibration.DRIVE_SCALE;
    }

    @Override
    protected void setUp() {
        drive = RobotFactory.drive(hardwareMap, settings, calibration);
    }

    @Override
    protected void showInstructions() {
        String direction = strafe ? "to its LEFT" : "FORWARD";
        telemetry.addLine("The robot will move " + (int) TEST_INCHES + " inches " + direction + ".");
        telemetry.addLine("1. Give it at least 6 feet of clear floor.");
        telemetry.addLine("2. Mark where the robot is now (tape on the floor).");
        telemetry.addLine("3. Press START.");
        telemetry.addData("Current scale", "%.3f", calibration.get(key));
        // Gyro check: turning the robot a quarter turn to the left by hand should read about +90.
        telemetry.addData("Robot", drive.status());
    }

    @Override
    protected void begin() {
        state = State.MOVING;
        measured = TEST_INCHES;
        note = null;
        Step move = strafe ? Steps.strafe(TEST_INCHES) : Steps.drive(TEST_INCHES);
        drive.begin(move, getRuntime());
    }

    @Override
    protected void run() {
        switch (state) {
            case MOVING:
                telemetry.addLine("Moving...");
                telemetry.addData("Robot", drive.status());
                if (drive.update(getRuntime()) || getRuntime() > GIVE_UP_SECONDS) {
                    drive.stop();
                    state = State.MEASURING;
                }
                break;
            case MEASURING:
                measure();
                break;
            default:
                telemetry.addLine(note);
                telemetry.addLine("Run this program again to check. It should now land on "
                        + (int) TEST_INCHES + " inches.");
                break;
        }
    }

    private void measure() {
        if (buttons.pressed("up", gamepad1.dpad_up)) measured += 0.25;
        if (buttons.pressed("down", gamepad1.dpad_down)) measured -= 0.25;
        if (buttons.pressed("right", gamepad1.dpad_right)) measured += 1;
        if (buttons.pressed("left", gamepad1.dpad_left)) measured -= 1;

        double newScale = CalibrationMath.correctedScale(calibration.get(key), TEST_INCHES, measured);

        telemetry.addLine("Measure how far the robot really moved from your mark.");
        telemetry.addData("Measured", "%.2f inches", measured);
        telemetry.addLine("D-pad up/down: quarter inch.  Left/right: one inch.");
        if (Double.isNaN(newScale) || !calibration.values().get(0).accepts(newScale)) {
            telemetry.addLine("That is too far from " + (int) TEST_INCHES + " inches to be a calibration "
                    + "problem. Check for a slipping wheel, a loose set screw, or the wrong wheel size "
                    + "in TeamSettings.");
        } else {
            telemetry.addData("New scale", "%.3f (was %.3f)", newScale, calibration.get(key));
            telemetry.addLine("A: save.   B: cancel.");
            if (buttons.pressed("a", gamepad1.a)) {
                calibration.set(key, newScale);
                note = save() ? "New scale saved." : "The scale was NOT saved.";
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
