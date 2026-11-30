package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.drive.TankDrive;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;
import org.firstinspires.ftc.teamcode.settings.TankDefaults;

/** Builds the right drivetrain for the kit named in TeamSettings. */
final class RobotFactory {
    private RobotFactory() { }

    static Drive drive(HardwareMap map, KitDefaults settings) {
        if (settings instanceof TankDefaults) {
            return new TankDrive(map, (TankDefaults) settings);
        }
        throw new ConfigError("The " + settings.kit + " kit is not supported by this version of the code yet.");
    }
}
