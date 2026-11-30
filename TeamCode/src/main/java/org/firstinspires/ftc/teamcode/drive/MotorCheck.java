package org.firstinspires.ftc.teamcode.drive;

/** Lets the motor direction check run each drive motor on its own and read its encoder. */
public interface MotorCheck {
    int motorCount();

    /** The motor's name in the robot configuration. */
    String motorName(int index);

    /** The TeamSettings field that flips this motor's direction. */
    String reversedSettingName(int index);

    /** Runs one motor and stops the others. */
    void setMotorPower(int index, double power);

    int motorPosition(int index);
}
