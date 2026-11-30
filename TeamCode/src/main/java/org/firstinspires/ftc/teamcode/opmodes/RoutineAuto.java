package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.auto.Routine;
import org.firstinspires.ftc.teamcode.auto.RoutineValidator;
import org.firstinspires.ftc.teamcode.auto.StepRunner;
import org.firstinspires.ftc.teamcode.calibration.CalibrationStore;
import org.firstinspires.ftc.teamcode.drive.Drive;
import org.firstinspires.ftc.teamcode.mechanisms.Mechanisms;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

import java.util.ArrayList;
import java.util.List;

/*
 * Runs one routine from TeamSettings. There is one of these on the Driver Station for every
 * routine; see Registrar.
 *
 * The Driver Station reuses this object each time the program is selected, so everything is
 * rebuilt in init() and nothing is kept from a previous run.
 */
public final class RoutineAuto extends OpMode {
    private final int routineIndex;

    private final ElapsedTime timer = new ElapsedTime();
    private final List<String> problems = new ArrayList<>();
    private Routine routine;
    private CalibrationStore.Loaded calibration;
    private Drive drive;
    private Mechanisms mechanisms;
    private StepRunner runner;

    RoutineAuto(int routineIndex) {
        this.routineIndex = routineIndex;
    }

    @Override
    public void init() {
        problems.clear();
        routine = null;
        drive = null;
        mechanisms = null;
        runner = null;

        try {
            KitDefaults settings = new TeamSettings();
            routine = settings.routines().get(routineIndex);
            problems.addAll(RoutineValidator.validate(settings.kit, routine));
            if (problems.isEmpty()) {
                calibration = RobotFactory.loadCalibration();
                mechanisms = new Mechanisms(hardwareMap, settings, calibration.calibration);
                drive = RobotFactory.drive(hardwareMap, settings, calibration.calibration);
                runner = new StepRunner(routine, drive, mechanisms, settings.moveTimeoutSeconds);
            }
        } catch (RuntimeException e) {
            problems.add(e.getMessage() == null ? e.toString() : e.getMessage());
        }
        showStatus();
    }

    @Override
    public void init_loop() {
        showStatus();
    }

    private void showStatus() {
        if (!problems.isEmpty()) {
            telemetry.addLine("CANNOT RUN. Fix this and reinstall:");
            for (String problem : problems) {
                telemetry.addLine("- " + problem);
            }
            return;
        }
        telemetry.addData("Routine", "%s (%d steps)", routine.name, routine.steps.size());
        telemetry.addData("Calibration", calibration.summary());
        for (String notice : calibration.notices) {
            telemetry.addLine("! " + notice);
        }
        telemetry.addData("Drive", drive.status());
        telemetry.addLine("Ready.");
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        if (runner == null) {
            showStatus();
            return;
        }
        runner.update(timer.seconds());

        telemetry.addData("Step", "%d of %d: %s",
                Math.min(runner.stepNumber(), runner.stepCount()), runner.stepCount(), runner.stepName());
        telemetry.addData("Time", "%.1f s", timer.seconds());
        telemetry.addData("Launcher", "%.0f ticks/s%s",
                mechanisms.launcherVelocity(), mechanisms.isFeeding() ? " (feeding)" : "");
        telemetry.addData("Drive", drive.status());
        if (runner.timedOutMoves() > 0) {
            telemetry.addData("Blocked moves skipped", runner.timedOutMoves());
        }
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
