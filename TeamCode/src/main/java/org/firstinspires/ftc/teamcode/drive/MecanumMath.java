package org.firstinspires.ftc.teamcode.drive;

/*
 * Mecanum wheel math, kept free of hardware so it can be tested on a laptop.
 *
 * Wheel order everywhere: front left, front right, back left, back right.
 * Directions: forward is positive, left is positive, turning left is positive.
 */
public final class MecanumMath {
    private MecanumMath() { }

    /**
     * Power for each wheel to move forward, slide left, and turn left by the given amounts.
     * If any wheel would need more than full power, all four are scaled down together so the
     * robot keeps moving in the direction asked for.
     */
    public static double[] wheelPowers(double forward, double left, double turnLeft) {
        double[] powers = {
                forward - left - turnLeft,
                forward + left + turnLeft,
                forward + left - turnLeft,
                forward - left + turnLeft,
        };
        double largest = 1;
        for (double power : powers) {
            largest = Math.max(largest, Math.abs(power));
        }
        for (int i = 0; i < powers.length; i++) {
            powers[i] /= largest;
        }
        return powers;
    }

    /** How far forward the robot has gone, in wheel ticks, from how far each wheel has turned. */
    public static double forwardTicks(double[] wheelTicks) {
        return (wheelTicks[0] + wheelTicks[1] + wheelTicks[2] + wheelTicks[3]) / 4;
    }

    /** How far left the robot has slid, in wheel ticks, from how far each wheel has turned. */
    public static double leftTicks(double[] wheelTicks) {
        return (-wheelTicks[0] + wheelTicks[1] + wheelTicks[2] - wheelTicks[3]) / 4;
    }

    /**
     * Power along the direction of travel: proportional to the distance left, never more than
     * maxPower, never so little that the robot stalls short. Zero inside the tolerance.
     */
    public static double approachPower(double errorInches, double gain, double minPower,
                                       double maxPower, double toleranceInches) {
        if (Math.abs(errorInches) <= toleranceInches) {
            return 0;
        }
        double magnitude = DriveMath.clamp(Math.abs(errorInches) * gain, minPower, maxPower);
        return Math.signum(errorInches) * magnitude;
    }
}
