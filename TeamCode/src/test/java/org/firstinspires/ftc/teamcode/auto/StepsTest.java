package org.firstinspires.ftc.teamcode.auto;

import static org.firstinspires.ftc.teamcode.auto.Steps.drive;
import static org.firstinspires.ftc.teamcode.auto.Steps.intakeOn;
import static org.firstinspires.ftc.teamcode.auto.Steps.launch;
import static org.firstinspires.ftc.teamcode.auto.Steps.strafe;
import static org.firstinspires.ftc.teamcode.auto.Steps.turn;
import static org.firstinspires.ftc.teamcode.auto.Steps.waitSeconds;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.settings.Kit;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class StepsTest {

    @Test
    public void stepsCarryTheirTypeAndAmount() {
        assertEquals(Step.Type.DRIVE, drive(-12).type);
        assertEquals(-12, drive(-12).amount, 0);
        assertEquals(Step.Type.TURN, turn(90).type);
        assertTrue(drive(1).isMove());
        assertTrue(turn(1).isMove());
        assertTrue(strafe(1).isMove());
        assertFalse(launch(1).isMove());
        assertTrue(intakeOn().isInstant());
        assertFalse(waitSeconds(1).isInstant());
    }

    @Test
    public void speedFallsBackToTheDefault() {
        assertEquals(0.5, drive(10).speedOr(0.5), 0);
        assertEquals(0.3, drive(10).speed(0.3).speedOr(0.5), 0);
    }

    @Test
    public void describeReadsLikeTheTeamFile() {
        assertEquals("drive(-12)", drive(-12).describe());
        assertEquals("drive(12).speed(0.3)", drive(12).speed(0.3).describe());
        assertEquals("turn(22.5)", turn(22.5).describe());
        assertEquals("intakeOn()", intakeOn().describe());
    }

    @Test
    public void aGoodRoutineHasNoProblems() {
        Routine routine = new Routine("Cycle", launch(5), drive(-12), turn(-90), intakeOn());
        assertTrue(RoutineValidator.validate(Kit.TANK, routine).isEmpty());
    }

    @Test
    public void strafeIsRejectedOnTheTankKitOnly() {
        Routine routine = new Routine("Slide", drive(5), strafe(10));
        List<String> problems = RoutineValidator.validate(Kit.TANK, routine);
        assertEquals(1, problems.size());
        assertTrue(problems.get(0), problems.get(0).contains("Routine \"Slide\", step 2 strafe(10)"));
        assertTrue(problems.get(0), problems.get(0).contains("cannot strafe"));
        assertTrue(RoutineValidator.validate(Kit.MECANUM, routine).isEmpty());
    }

    @Test
    public void negativeTimesAreRejected() {
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("A", launch(-1))).size());
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("A", waitSeconds(-0.5))).size());
    }

    @Test
    public void speedMustBeBetweenZeroAndOne() {
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("A", drive(5).speed(0))).size());
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("A", drive(5).speed(1.5))).size());
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("A", launch(5).speed(0.5))).size());
        assertTrue(RoutineValidator.validate(Kit.TANK, new Routine("A", drive(5).speed(1))).isEmpty());
    }

    @Test
    public void emptyAndUnnamedRoutinesAreRejected() {
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("Empty")).size());
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("  ", drive(1))).size());
    }

    @Test
    public void invalidNumbersAreRejected() {
        assertEquals(1, RoutineValidator.validate(Kit.TANK, new Routine("A", drive(Double.NaN))).size());
    }

    @Test
    public void duplicateNamesAreRejected() {
        List<Routine> routines = Arrays.asList(
                new Routine("Cycle", drive(1)), new Routine("cycle ", drive(2)));
        List<String> problems = RoutineValidator.validateAll(Kit.TANK, routines);
        assertEquals(1, problems.size());
        assertTrue(problems.get(0), problems.get(0).contains("both named"));
    }
}
