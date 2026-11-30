package org.firstinspires.ftc.teamcode.opmodes.calibrate;

import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.CalibrationMath;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;

/*
 * Measures this robot's real launcher top speed, with no student input.
 *
 * Two launchers built from the same kit top out at different speeds. The speed control needs to
 * know the real number to hold the target speed steadily between shots.
 */
public final class CalibrateLauncher extends CalibrationOpMode {
    private static final double SPIN_UP_SECONDS = 2.5;
    private static final double SAMPLE_SECONDS = 1.5;

    private enum State { MEASURING, REVIEW, DONE }

    private Launcher launcher;
    private State state;
    private double total;
    private int samples;
    private double measured;
    private String note;

    @Override
    protected void setUp() {
        launcher = new Launcher(hardwareMap, settings, calibration);
    }

    @Override
    protected void showInstructions() {
        telemetry.addLine("The launcher will spin at FULL power for about 4 seconds.");
        telemetry.addLine("1. EMPTY the hopper. Nothing may be in the launcher.");
        telemetry.addLine("2. Keep hands clear.");
        telemetry.addLine("3. Use a fully charged battery.");
        telemetry.addLine("4. Press START.");
    }

    @Override
    protected void begin() {
        state = State.MEASURING;
        total = 0;
        samples = 0;
        note = null;
    }

    @Override
    protected void run() {
        switch (state) {
            case MEASURING:
                launcher.setRawPower(1);
                telemetry.addData("Launcher", "%.0f ticks/s", launcher.velocity());
                if (getRuntime() > SPIN_UP_SECONDS) {
                    total += launcher.velocity();
                    samples++;
                }
                if (getRuntime() > SPIN_UP_SECONDS + SAMPLE_SECONDS) {
                    launcher.setRawPower(0);
                    measured = samples == 0 ? 0 : total / samples;
                    state = State.REVIEW;
                }
                break;
            case REVIEW:
                review();
                break;
            default:
                telemetry.addLine(note);
                break;
        }
    }

    private void review() {
        telemetry.addData("Top speed", "%.0f ticks/s", measured);
        telemetry.addData("Launch speed in TeamSettings", "%.0f ticks/s", settings.launcherTargetVelocity);
        if (!CalibrationMath.isPlausibleMaxVelocity(measured, settings.launcherTargetVelocity)) {
            telemetry.addLine("That top speed is not believable for a healthy launcher. Check the "
                    + "encoder cable on the launcher motor, the battery, and that nothing is rubbing.");
            telemetry.addLine("B: close without saving.");
        } else {
            telemetry.addData("Speed control gain (F)", "%.2f (was %.2f)",
                    CalibrationMath.launcherF(measured, settings.launcherF),
                    CalibrationMath.launcherF(
                            calibration.get(Calibration.LAUNCHER_MAX_VELOCITY), settings.launcherF));
            telemetry.addLine("A: save.   B: cancel.");
            if (buttons.pressed("a", gamepad1.a)) {
                calibration.set(Calibration.LAUNCHER_MAX_VELOCITY, Math.rint(measured));
                note = save() ? "Launcher top speed saved." : "The value was NOT saved.";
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
        launcher.setRawPower(0);
    }
}
