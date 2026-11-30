package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.calibration.CalibrationStore;
import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.drive.TankDrive;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.mechanisms.Mechanisms;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

/*
 * Driver control for the 2-motor kit.
 *
 *   Left stick up/down     drive forward and backward
 *   Right stick left/right turn
 *   Right trigger          intake in (squeeze harder for more)
 *   Left trigger           intake out
 *   Right bumper (hold)    spin the launcher
 *   Left bumper (hold)     feed the launcher; only feeds once the launcher is at speed
 */
public final class TankTeleop extends OpMode {
    private TankDrive drive;
    private Mechanisms mechanisms;
    private String problem;

    @Override
    public void init() {
        problem = null;
        drive = null;
        mechanisms = null;
        try {
            KitDefaults settings = new TeamSettings();
            CalibrationStore.Loaded calibration = RobotFactory.loadCalibration();
            mechanisms = new Mechanisms(hardwareMap, settings, calibration.calibration);
            Drive built = RobotFactory.drive(hardwareMap, settings, calibration.calibration);
            if (!(built instanceof TankDrive)) {
                throw new ConfigError("This program is only for the 2-motor kit.");
            }
            drive = (TankDrive) built;
            telemetry.addData("Calibration", calibration.summary());
            telemetry.addLine("Ready.");
        } catch (RuntimeException e) {
            problem = e.getMessage() == null ? e.toString() : e.getMessage();
            showProblem();
        }
    }

    private void showProblem() {
        telemetry.addLine("CANNOT RUN. Fix this and reinstall:");
        telemetry.addLine(problem);
    }

    @Override
    public void loop() {
        if (problem != null) {
            showProblem();
            return;
        }
        double forward = -gamepad1.left_stick_y;
        double rotate = gamepad1.right_stick_x;
        drive.manual(forward + rotate, forward - rotate);

        double intakePower = gamepad1.right_trigger - gamepad1.left_trigger;
        mechanisms.applyManual(gamepad1.right_bumper, gamepad1.left_bumper, intakePower);

        telemetry.addData("Launcher", "%.0f ticks/s%s",
                mechanisms.launcherVelocity(), mechanisms.isFeeding() ? " (feeding)" : "");
    }

    @Override
    public void stop() {
        if (drive != null) {
            drive.stop();
        }
        if (mechanisms != null) {
            mechanisms.stop();
        }
    }
}
