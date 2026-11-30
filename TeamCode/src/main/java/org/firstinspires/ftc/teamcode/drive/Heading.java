package org.firstinspires.ftc.teamcode.drive;

/** Angle math for gyro turns, kept free of hardware so it can be tested on a laptop. */
public final class Heading {
    private Heading() { }

    /** Wraps any angle into the range from -180 (exclusive) to 180 (inclusive) degrees. */
    public static double wrap(double degrees) {
        double wrapped = degrees % 360;
        if (wrapped > 180) {
            wrapped -= 360;
        } else if (wrapped <= -180) {
            wrapped += 360;
        }
        return wrapped;
    }

    /** The shortest turn from the current heading to the target. Positive means turn left. */
    public static double error(double targetDegrees, double currentDegrees) {
        return wrap(targetDegrees - currentDegrees);
    }

    /**
     * Turning power for a heading error: proportional to the error, never more than maxPower, and
     * never so little that the robot stalls short of the target. Zero inside the tolerance.
     * Positive power turns left.
     */
    public static double turnPower(double errorDegrees, double gain, double minPower,
                                   double maxPower, double toleranceDegrees) {
        if (Math.abs(errorDegrees) <= toleranceDegrees) {
            return 0;
        }
        double magnitude = DriveMath.clamp(Math.abs(errorDegrees) * gain, minPower, maxPower);
        return Math.signum(errorDegrees) * magnitude;
    }
}
