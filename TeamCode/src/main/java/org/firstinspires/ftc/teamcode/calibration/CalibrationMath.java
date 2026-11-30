package org.firstinspires.ftc.teamcode.calibration;

/** The arithmetic behind each calibration program, kept free of hardware so it can be tested. */
public final class CalibrationMath {
    private CalibrationMath() { }

    /**
     * The new distance (or turn) scale after a test move.
     *
     * If the robot was asked for 48 and really went 46, it needs to try 48/46 times harder. The
     * current scale was already applied during the test, so the correction multiplies it.
     *
     * @return the new scale, or NaN if the measurement cannot be right (zero, negative, or so far
     *         off that something other than calibration is wrong).
     */
    public static double correctedScale(double currentScale, double commanded, double measured) {
        if (!(measured > 0) || !(commanded > 0) || !(currentScale > 0)) {
            return Double.NaN;
        }
        double ratio = commanded / measured;
        if (ratio < 0.7 || ratio > 1.4) {
            return Double.NaN;
        }
        return currentScale * ratio;
    }

    /**
     * The launcher's feedforward gain (F). The motor controller's full output is 32767, so the
     * gain that asks for exactly full output at top speed is 32767 divided by that top speed.
     * Falls back to the TeamSettings value when the top speed has not been measured.
     */
    public static double launcherF(double measuredMaxVelocity, double settingsF) {
        return measuredMaxVelocity > 0 ? 32767.0 / measuredMaxVelocity : settingsF;
    }

    /** A measured top speed is believable only if it is comfortably above the launch speed. */
    public static boolean isPlausibleMaxVelocity(double measuredMaxVelocity, double targetVelocity) {
        return measuredMaxVelocity > targetVelocity && measuredMaxVelocity <= 6000;
    }
}
