package org.firstinspires.ftc.teamcode.auto;

/** What the autonomous step runner needs from the launcher and intake. */
public interface RobotActions {

    /**
     * Sets what the mechanisms should be doing. Called exactly once per loop.
     *
     * @param launcherOn the launcher wheel should be spinning
     * @param feed       elements should be fed into the launcher as soon as it is at speed
     * @param intakeOn   the intake should be collecting
     */
    void apply(boolean launcherOn, boolean feed, boolean intakeOn);

    /** Stops everything. */
    void stop();
}
