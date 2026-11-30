package org.firstinspires.ftc.teamcode.mechanisms;

/** The decisions behind launching, kept free of hardware so they can be tested on a laptop. */
public final class FeedLogic {
    private FeedLogic() { }

    /** Feed only when asked to and the launcher wheel is fast enough for a full-power shot. */
    public static boolean shouldFeed(boolean feedRequested, double launcherVelocity, double minVelocity) {
        return feedRequested && launcherVelocity > minVelocity;
    }

    /**
     * Intake power for this loop. While feeding, the intake gets at least the assist power, which
     * helps shake loose elements stuck in the hopper.
     */
    public static double intakePower(boolean intakeOn, boolean feeding,
                                     double collectPower, double assistPower) {
        double power = intakeOn ? collectPower : 0;
        return feeding ? Math.max(power, assistPower) : power;
    }
}
