package org.firstinspires.ftc.teamcode.drive;

import org.firstinspires.ftc.teamcode.auto.Step;

/*
 * What the autonomous step runner needs from a drivetrain. Each kit has its own implementation,
 * so the same routine can run on any of them.
 */
public interface Drive {

    /** Starts a drive(), turn() or strafe() step, measured from where the robot is now. */
    void begin(Step move, double nowSeconds);

    /**
     * Keeps the current move going. Call once per loop.
     *
     * @return true once the robot has arrived and stayed there long enough to count as settled.
     */
    boolean update(double nowSeconds);

    /** Stops the drive motors. */
    void stop();

    /** One line for telemetry describing what the drivetrain is doing. */
    String status();
}
