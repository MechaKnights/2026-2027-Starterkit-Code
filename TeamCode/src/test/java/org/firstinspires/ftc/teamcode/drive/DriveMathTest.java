package org.firstinspires.ftc.teamcode.drive;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class DriveMathTest {

    @Test
    public void oneWheelRevolutionIsOneCircumference() {
        double circumferenceInches = 96 * Math.PI / 25.4;
        assertEquals(537.7, DriveMath.inchesToTicks(circumferenceInches, 96, 537.7), 1e-9);
        assertEquals(-537.7, DriveMath.inchesToTicks(-circumferenceInches, 96, 537.7), 1e-9);
    }

    @Test
    public void ticksAndInchesRoundTrip() {
        double ticks = DriveMath.inchesToTicks(48, 96, 537.7);
        assertEquals(48, DriveMath.ticksToInches(ticks, 96, 537.7), 1e-9);
        assertEquals(2173.7, ticks, 0.1);
    }

    @Test
    public void tankTurnUsesHalfTheTrackWidth() {
        // A quarter turn rolls each wheel a quarter of the circle whose diameter is the track width.
        double expectedInches = Math.PI * 402 / 4 / 25.4;
        assertEquals(expectedInches, DriveMath.tankTurnInches(90, 402), 1e-9);
        assertEquals(-expectedInches, DriveMath.tankTurnInches(-90, 402), 1e-9);
    }

    @Test
    public void headingsWrapIntoHalfTurns() {
        assertEquals(0, Heading.wrap(360), 1e-9);
        assertEquals(180, Heading.wrap(180), 1e-9);
        assertEquals(180, Heading.wrap(-180), 1e-9);
        assertEquals(-170, Heading.wrap(190), 1e-9);
        assertEquals(170, Heading.wrap(-190), 1e-9);
        assertEquals(10, Heading.wrap(730), 1e-9);
    }

    @Test
    public void errorTakesTheShortWayAround() {
        assertEquals(20, Heading.error(-170, 170), 1e-9);
        assertEquals(-20, Heading.error(170, -170), 1e-9);
        assertEquals(90, Heading.error(90, 0), 1e-9);
        assertEquals(-90, Heading.error(-270, -180), 1e-9);
    }

    @Test
    public void turnPowerIsProportionalAndBounded() {
        assertEquals(0, Heading.turnPower(1.5, 0.012, 0.08, 0.35, 2), 0);
        assertEquals(0.35, Heading.turnPower(90, 0.012, 0.08, 0.35, 2), 1e-9);
        assertEquals(-0.35, Heading.turnPower(-90, 0.012, 0.08, 0.35, 2), 1e-9);
        assertEquals(0.12, Heading.turnPower(10, 0.012, 0.08, 0.35, 2), 1e-9);
        assertEquals(0.08, Heading.turnPower(3, 0.012, 0.08, 0.35, 2), 1e-9);
    }
}
