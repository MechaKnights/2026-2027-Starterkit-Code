package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.CalibrationStore;
import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.drive.TankDrive;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;
import org.firstinspires.ftc.teamcode.settings.MecanumDefaults;
import org.firstinspires.ftc.teamcode.settings.MecanumDriveMode;
import org.firstinspires.ftc.teamcode.settings.TankDefaults;

import java.io.File;

/** Builds the right drivetrain for the kit named in TeamSettings, and finds the calibration file. */
public final class RobotFactory {
    private RobotFactory() { }

    /** Where this robot keeps its calibration. It is outside the app, so reinstalling keeps it. */
    public static File calibrationFile() {
        return new File(AppUtil.FIRST_FOLDER, "TeamCalibration.txt");
    }

    public static CalibrationStore.Loaded loadCalibration() {
        return CalibrationStore.load(calibrationFile());
    }

    public static Drive drive(HardwareMap map, KitDefaults settings, Calibration calibration) {
        if (settings instanceof TankDefaults) {
            return new TankDrive(map, (TankDefaults) settings, calibration);
        }
        if (settings instanceof MecanumDefaults) {
            MecanumDefaults mecanum = (MecanumDefaults) settings;
            if (mecanum.mecanumDriveMode == MecanumDriveMode.PEDRO) {
                throw new ConfigError("mecanumDriveMode is set to PEDRO, but Pedro Pathing is not in "
                        + "this version of the code yet. Set it to ENCODER_GYRO in TeamSettings.");
            }
            return new MecanumDrive(map, mecanum, calibration);
        }
        throw new ConfigError("TeamSettings must extend TankDefaults or MecanumDefaults.");
    }
}
