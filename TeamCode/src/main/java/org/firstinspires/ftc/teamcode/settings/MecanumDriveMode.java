package org.firstinspires.ftc.teamcode.settings;

/** How the mecanum kit drives in autonomous. */
public enum MecanumDriveMode {
    /** Wheel encoders for distance and the Control Hub gyro for heading. Needs no odometry. */
    ENCODER_GYRO,
    /** Pedro Pathing with the odometry pods. Only after Pedro has been tuned on this robot. */
    PEDRO
}
