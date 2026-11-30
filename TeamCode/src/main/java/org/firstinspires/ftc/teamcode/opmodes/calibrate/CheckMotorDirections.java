package org.firstinspires.ftc.teamcode.opmodes.calibrate;

import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.drive.MotorCheck;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.opmodes.RobotFactory;

/*
 * Runs each drive motor on its own and checks two things:
 *   - the robot can tell: does the encoder count up when the motor is told to go forward?
 *   - only a person can tell: did that wheel actually roll forward?
 *
 * It reports what it finds and changes nothing by itself.
 */
public final class CheckMotorDirections extends CalibrationOpMode {
    private static final double PULSE_SECONDS = 0.8;
    private static final double PAUSE_SECONDS = 0.7;
    private static final double PULSE_POWER = 0.3;
    private static final int MIN_TICKS = 20;

    private Drive drive;
    private MotorCheck motors;
    private int[] moved;
    private int index;
    private double phaseStart;
    private boolean pulsing;
    private int startPosition;

    @Override
    protected void setUp() {
        drive = RobotFactory.drive(hardwareMap, settings, calibration);
        if (!(drive instanceof MotorCheck)) {
            throw new ConfigError("This drivetrain does not support the motor check.");
        }
        motors = (MotorCheck) drive;
    }

    @Override
    protected void showInstructions() {
        telemetry.addLine("Each drive wheel will spin FORWARD by itself, one at a time.");
        telemetry.addLine("1. Put the robot ON BLOCKS so the wheels are off the ground.");
        telemetry.addLine("2. Watch each wheel as its name comes up.");
        telemetry.addLine("3. Press START.");
    }

    @Override
    protected void begin() {
        moved = new int[motors.motorCount()];
        index = 0;
        startPulse();
    }

    private void startPulse() {
        pulsing = true;
        phaseStart = getRuntime();
        startPosition = motors.motorPosition(index);
        motors.setMotorPower(index, PULSE_POWER);
    }

    @Override
    protected void run() {
        if (index < motors.motorCount()) {
            double elapsed = getRuntime() - phaseStart;
            if (pulsing) {
                telemetry.addLine("NOW SPINNING: " + motors.motorName(index) + "  (should roll FORWARD)");
                if (elapsed > PULSE_SECONDS) {
                    drive.stop();
                    moved[index] = motors.motorPosition(index) - startPosition;
                    pulsing = false;
                    phaseStart = getRuntime();
                }
            } else if (elapsed > PAUSE_SECONDS) {
                index++;
                if (index < motors.motorCount()) {
                    startPulse();
                }
            }
        }

        for (int i = 0; i < Math.min(index + (pulsing ? 0 : 1), motors.motorCount()); i++) {
            telemetry.addData(motors.motorName(i), verdict(i));
        }
        if (index >= motors.motorCount()) {
            telemetry.addLine("If a wheel rolled BACKWARD, flip that motor's ...Reversed setting in "
                    + "TeamSettings (true becomes false, false becomes true) and reinstall.");
        }
    }

    private String verdict(int i) {
        if (moved[i] >= MIN_TICKS) {
            return "encoder OK (+" + moved[i] + ")";
        }
        if (moved[i] <= -MIN_TICKS) {
            return "PROBLEM: encoder counted backward (" + moved[i] + "). The motor's power wires are "
                    + "swapped, or its encoder cable is in the wrong port.";
        }
        return "PROBLEM: encoder did not move (" + moved[i] + "). Check the encoder cable and that "
                + "the wheel can spin. Setting: " + motors.reversedSettingName(i);
    }

    @Override
    protected void halt() {
        drive.stop();
    }
}
