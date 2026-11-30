package org.firstinspires.ftc.teamcode.auto;

import static org.firstinspires.ftc.teamcode.auto.Steps.drive;
import static org.firstinspires.ftc.teamcode.auto.Steps.intakeOff;
import static org.firstinspires.ftc.teamcode.auto.Steps.intakeOn;
import static org.firstinspires.ftc.teamcode.auto.Steps.launch;
import static org.firstinspires.ftc.teamcode.auto.Steps.launcherOn;
import static org.firstinspires.ftc.teamcode.auto.Steps.turn;
import static org.firstinspires.ftc.teamcode.auto.Steps.waitSeconds;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.drive.Drive;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class StepRunnerTest {

    /** A drivetrain that arrives when the test says so. */
    private static class FakeDrive implements Drive {
        final List<String> begun = new ArrayList<>();
        boolean arrived = false;
        int stops = 0;

        @Override public void begin(Step move, double nowSeconds) {
            begun.add(move.describe());
            arrived = false;
        }
        @Override public boolean update(double nowSeconds) { return arrived; }
        @Override public void stop() { stops++; }
        @Override public String status() { return ""; }
    }

    private static class FakeActions implements RobotActions {
        boolean launcherOn, feed, intakeOn;
        int applies = 0, stops = 0;

        @Override public void apply(boolean launcherOn, boolean feed, boolean intakeOn) {
            this.launcherOn = launcherOn;
            this.feed = feed;
            this.intakeOn = intakeOn;
            applies++;
        }
        @Override public void stop() {
            launcherOn = false;
            feed = false;
            intakeOn = false;
            stops++;
        }
    }

    private final FakeDrive drive = new FakeDrive();
    private final FakeActions actions = new FakeActions();

    private StepRunner runner(Step... steps) {
        return new StepRunner(new Routine("Test", steps), drive, actions, 5);
    }

    @Test
    public void movesRunInOrderAndWaitForArrival() {
        StepRunner runner = runner(drive(-12), turn(90));
        runner.update(0);
        runner.update(1);
        assertEquals(1, drive.begun.size());
        assertEquals("drive(-12)", runner.stepName());
        assertEquals(1, runner.stepNumber());

        drive.arrived = true;
        runner.update(2);
        runner.update(2.1);
        assertEquals(2, drive.begun.size());
        assertEquals("turn(90)", drive.begun.get(1));
        assertEquals(2, runner.stepNumber());
    }

    @Test
    public void aBlockedMoveIsAbandonedAfterTheTimeout() {
        StepRunner runner = runner(drive(50), turn(90));
        runner.update(0);
        runner.update(4.9);
        assertEquals(1, drive.begun.size());
        runner.update(5.0);
        assertEquals(1, runner.timedOutMoves());
        runner.update(5.1);
        assertEquals(2, drive.begun.size());
    }

    @Test
    public void launchFeedsForItsDurationThenStops() {
        StepRunner runner = runner(launch(5), waitSeconds(1));
        runner.update(10);
        assertTrue(actions.launcherOn);
        assertTrue(actions.feed);
        runner.update(14.9);
        assertTrue(actions.feed);
        runner.update(15);
        assertFalse(actions.feed);
        assertFalse(actions.launcherOn);
        assertEquals("waitSeconds(1)", runner.stepName());
    }

    @Test
    public void intakeAndLauncherSwitchesPersistAcrossSteps() {
        StepRunner runner = runner(intakeOn(), launcherOn(), drive(10), intakeOff(), waitSeconds(1));
        runner.update(0);
        assertTrue(actions.intakeOn);
        assertTrue(actions.launcherOn);
        assertFalse(actions.feed);
        assertEquals("drive(10)", runner.stepName());

        drive.arrived = true;
        runner.update(1);
        runner.update(1.1);
        assertFalse(actions.intakeOn);
        assertTrue(actions.launcherOn);
    }

    @Test
    public void mechanismsAreWrittenOncePerLoop() {
        StepRunner runner = runner(intakeOn(), launch(1), drive(5));
        runner.update(0);
        runner.update(0.5);
        runner.update(1.0);
        runner.update(1.1);
        assertEquals(4, actions.applies + actions.stops);
    }

    @Test
    public void everythingStopsAtTheEnd() {
        StepRunner runner = runner(intakeOn(), launcherOn(), waitSeconds(1));
        runner.update(0);
        assertFalse(runner.isFinished());
        runner.update(1);
        assertTrue(runner.isFinished());
        runner.update(1.1);
        runner.update(1.2);
        assertFalse(actions.intakeOn);
        assertFalse(actions.launcherOn);
        assertEquals(1, drive.stops);
        assertEquals("done", runner.stepName());
        assertEquals(4, runner.stepNumber());
    }

    @Test
    public void aRoutineOfOnlySwitchesFinishesImmediately() {
        StepRunner runner = runner(intakeOn(), intakeOff());
        runner.update(0);
        assertTrue(runner.isFinished());
        assertEquals(1, actions.stops);
    }
}
