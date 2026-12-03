package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.calibration.CalibrationStore;
import org.firstinspires.ftc.teamcode.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.mechanisms.ConfigError;
import org.firstinspires.ftc.teamcode.mechanisms.Mechanisms;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;
import org.firstinspires.ftc.teamcode.settings.MecanumDefaults;

/*
 * Driver control for the mecanum kit.
 *
 *   Left stick             drive forward and backward, slide left and right
 *   Right stick left/right turn
 *   Right trigger          intake in (squeeze harder for more)
 *   Left trigger           intake out
 *   Right bumper (hold)    spin the launcher
 *   Left bumper (hold)     feed the launcher; only feeds once the launcher is at speed
 */
public final class MecanumTeleop extends OpMode {
    private MecanumDrive drive;
    private Mechanisms mechanisms;
    private String problem;

    @Override
    public void init() {
        problem = null;
        drive = null;
        mechanisms = null;
        try {
            KitDefaults settings = new TeamSettings();
            if (!(settings instanceof MecanumDefaults)) {
                throw new ConfigError("This program is only for the mecanum kit.");
            }
            CalibrationStore.Loaded calibration = RobotFactory.loadCalibration();
            mechanisms = new Mechanisms(hardwareMap, settings, calibration.calibration);
            // Driver control always uses the wheels directly, whatever the autonomous drive mode is.
            drive = new MecanumDrive(hardwareMap, (MecanumDefaults) settings, calibration.calibration);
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
        // Sticks read positive to the right and downward, so flip them to forward, left, turn-left.
        drive.manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);

        double intakePower = gamepad1.right_trigger - gamepad1.left_trigger;
        mechanisms.applyManual(gamepad1.right_bumper, gamepad1.left_bumper, intakePower);

        telemetry.addData("Heading", "%.1f degrees (left is positive)", drive.heading());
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
