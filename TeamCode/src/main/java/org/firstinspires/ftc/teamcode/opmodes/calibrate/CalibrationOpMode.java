package org.firstinspires.ftc.teamcode.opmodes.calibrate;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.calibration.Buttons;
import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.CalibrationStore;
import org.firstinspires.ftc.teamcode.opmodes.RobotFactory;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

import java.io.IOException;

/*
 * Shared plumbing for every calibration program: load the settings and the saved calibration,
 * report setup problems in plain words, and save on request.
 *
 * The Driver Station reuses these objects, so each run starts fresh in init().
 */
abstract class CalibrationOpMode extends OpMode {
    protected KitDefaults settings;
    protected Calibration calibration;
    protected final Buttons buttons = new Buttons();
    private String problem;
    private String saveMessage;

    /** Build the hardware this program needs. Throw ConfigError to report a setup problem. */
    protected abstract void setUp();

    /** Called every loop before START. */
    protected abstract void showInstructions();

    /** Called every loop after START. */
    protected abstract void run();

    /** Called once when START is pressed. */
    protected void begin() { }

    /** Stop anything that moves. */
    protected abstract void halt();

    @Override
    public final void init() {
        problem = null;
        saveMessage = null;
        try {
            settings = new TeamSettings();
            CalibrationStore.Loaded loaded = RobotFactory.loadCalibration();
            calibration = loaded.calibration;
            setUp();
        } catch (RuntimeException e) {
            problem = e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }

    @Override
    public final void init_loop() {
        if (!showProblem()) {
            showInstructions();
        }
    }

    @Override
    public final void start() {
        if (problem == null) {
            resetRuntime();
            begin();
        }
    }

    @Override
    public final void loop() {
        if (showProblem()) {
            return;
        }
        run();
        if (saveMessage != null) {
            telemetry.addLine(saveMessage);
        }
    }

    @Override
    public final void stop() {
        if (problem == null) {
            try {
                halt();
            } catch (RuntimeException ignored) {
                // Stopping must never crash the program.
            }
        }
    }

    private boolean showProblem() {
        if (problem == null) {
            return false;
        }
        telemetry.addLine("CANNOT RUN. Fix this first:");
        telemetry.addLine(problem);
        return true;
    }

    /** Writes the calibration to the Control Hub. Returns true if it worked. */
    protected boolean save() {
        try {
            CalibrationStore.save(RobotFactory.calibrationFile(), calibration);
            saveMessage = "SAVED on this robot.";
            return true;
        } catch (IOException e) {
            saveMessage = "COULD NOT SAVE: " + e.getMessage();
            return false;
        }
    }
}
