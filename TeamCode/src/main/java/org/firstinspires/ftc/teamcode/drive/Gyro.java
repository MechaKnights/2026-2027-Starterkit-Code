package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

/** The Control Hub's built-in gyro, which tells the robot which way it is pointing. */
public final class Gyro {
    private final IMU imu;

    /** Looks for the gyro in the robot configuration. A robot without one still works. */
    public Gyro(HardwareMap map, KitDefaults settings) {
        imu = map.tryGet(IMU.class, settings.imuName);
        if (imu == null) {
            return;
        }
        RevHubOrientationOnRobot orientation;
        try {
            orientation = new RevHubOrientationOnRobot(
                    RevHubOrientationOnRobot.LogoFacingDirection.valueOf(settings.hubLogoFacing.name()),
                    RevHubOrientationOnRobot.UsbFacingDirection.valueOf(settings.hubUsbFacing.name()));
        } catch (RuntimeException e) {
            throw new ConfigError("hubLogoFacing " + settings.hubLogoFacing + " with hubUsbFacing "
                    + settings.hubUsbFacing + " is not a possible way to mount a Control Hub. "
                    + "Check both settings in TeamSettings.");
        }
        imu.initialize(new IMU.Parameters(orientation));
        imu.resetYaw();
    }

    public boolean isPresent() {
        return imu != null;
    }

    /** Degrees turned since INIT; left is positive. Zero when there is no gyro. */
    public double heading() {
        return imu == null ? 0 : imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }
}
