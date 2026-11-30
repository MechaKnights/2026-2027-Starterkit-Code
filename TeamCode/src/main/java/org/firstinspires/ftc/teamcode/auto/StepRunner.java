package org.firstinspires.ftc.teamcode.auto;

import org.firstinspires.ftc.teamcode.drive.Drive;

import java.util.List;

/*
 * Runs a routine one step at a time without ever blocking. Call update() once per loop with the
 * current time; it works out what the drivetrain and mechanisms should be doing right now.
 */
public final class StepRunner {
    private final List<Step> steps;
    private final Drive drive;
    private final RobotActions actions;
    private final double moveTimeoutSeconds;

    private int index = 0;
    private boolean stepStarted = false;
    private double stepStartSeconds = 0;
    private boolean launcherOn = false;
    private boolean intakeOn = false;
    private boolean stopped = false;
    private int timedOutMoves = 0;

    public StepRunner(Routine routine, Drive drive, RobotActions actions, double moveTimeoutSeconds) {
        this.steps = routine.steps;
        this.drive = drive;
        this.actions = actions;
        this.moveTimeoutSeconds = moveTimeoutSeconds;
    }

    /** Advances the routine. Call once per loop. */
    public void update(double nowSeconds) {
        // Steps that only flip a switch take no time, so handle every one that is next in line.
        while (index < steps.size() && steps.get(index).isInstant()) {
            applyInstant(steps.get(index));
            index++;
        }

        if (isFinished()) {
            if (!stopped) {
                drive.stop();
                stopped = true;
            }
            actions.stop();
            return;
        }

        Step step = steps.get(index);
        if (!stepStarted) {
            stepStarted = true;
            stepStartSeconds = nowSeconds;
            if (step.isMove()) {
                drive.begin(step, nowSeconds);
            }
        }

        double elapsed = nowSeconds - stepStartSeconds;
        boolean launching = step.type == Step.Type.LAUNCH;
        boolean done;
        if (step.isMove()) {
            boolean arrived = drive.update(nowSeconds);
            boolean timedOut = !arrived && elapsed >= moveTimeoutSeconds;
            if (timedOut) {
                timedOutMoves++;
            }
            done = arrived || timedOut;
            if (done) {
                drive.stop();
            }
        } else {
            done = elapsed >= step.amount;
        }

        // A launch that has just finished must not feed for one extra loop.
        boolean feed = launching && !done;
        actions.apply(launcherOn || feed, feed, intakeOn);

        if (done) {
            index++;
            stepStarted = false;
        }
    }

    private void applyInstant(Step step) {
        switch (step.type) {
            case INTAKE_ON: intakeOn = true; break;
            case INTAKE_OFF: intakeOn = false; break;
            case LAUNCHER_ON: launcherOn = true; break;
            default: launcherOn = false; break;
        }
    }

    public boolean isFinished() {
        return index >= steps.size();
    }

    /** The step being run, counting from 1. Equals stepCount() + 1 once finished. */
    public int stepNumber() {
        return Math.min(index + 1, steps.size() + 1);
    }

    public int stepCount() {
        return steps.size();
    }

    /** The current step as written in the team file, or "done". */
    public String stepName() {
        return isFinished() ? "done" : steps.get(index).describe();
    }

    /** How many moves were abandoned because the robot never arrived. */
    public int timedOutMoves() {
        return timedOutMoves;
    }
}
