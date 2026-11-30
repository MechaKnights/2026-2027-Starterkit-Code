package org.firstinspires.ftc.teamcode.drive;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MecanumMathTest {

    @Test
    public void forwardSpinsAllWheelsForward() {
        assertArrayEquals(new double[] {0.5, 0.5, 0.5, 0.5}, MecanumMath.wheelPowers(0.5, 0, 0), 1e-9);
    }

    @Test
    public void strafingLeftSpinsDiagonalPairsOppositeWays() {
        assertArrayEquals(new double[] {-0.5, 0.5, 0.5, -0.5}, MecanumMath.wheelPowers(0, 0.5, 0), 1e-9);
    }

    @Test
    public void turningLeftDrivesTheRightSideForward() {
        assertArrayEquals(new double[] {-0.5, 0.5, -0.5, 0.5}, MecanumMath.wheelPowers(0, 0, 0.5), 1e-9);
    }

    @Test
    public void powersAreScaledTogetherWhenOneWouldExceedFull() {
        double[] powers = MecanumMath.wheelPowers(1, 1, 0);
        assertArrayEquals(new double[] {0, 1, 1, 0}, powers, 1e-9);
        powers = MecanumMath.wheelPowers(1, 0, 0.5);
        assertArrayEquals(new double[] {0.5 / 1.5, 1, 0.5 / 1.5, 1}, powers, 1e-9);
    }

    @Test
    public void distanceIsRecoveredFromWheelTravel() {
        double[] forward = {100, 100, 100, 100};
        assertEquals(100, MecanumMath.forwardTicks(forward), 1e-9);
        assertEquals(0, MecanumMath.leftTicks(forward), 1e-9);

        double[] left = {-80, 80, 80, -80};
        assertEquals(0, MecanumMath.forwardTicks(left), 1e-9);
        assertEquals(80, MecanumMath.leftTicks(left), 1e-9);

        double[] turning = {-60, 60, -60, 60};
        assertEquals(0, MecanumMath.forwardTicks(turning), 1e-9);
        assertEquals(0, MecanumMath.leftTicks(turning), 1e-9);
    }

    @Test
    public void approachPowerSlowsNearTheTargetButNeverStalls() {
        assertEquals(0.5, MecanumMath.approachPower(40, 0.06, 0.1, 0.5, 0.4), 1e-9);
        assertEquals(-0.5, MecanumMath.approachPower(-40, 0.06, 0.1, 0.5, 0.4), 1e-9);
        assertEquals(0.3, MecanumMath.approachPower(5, 0.06, 0.1, 0.5, 0.4), 1e-9);
        assertEquals(0.1, MecanumMath.approachPower(1, 0.06, 0.1, 0.5, 0.4), 1e-9);
        assertEquals(0, MecanumMath.approachPower(0.3, 0.06, 0.1, 0.5, 0.4), 0);
    }

    @Test
    public void settleNeedsTheRobotToStayOnTarget() {
        Settle settle = new Settle();
        assertFalse(settle.update(true, 1.0, 0.25));
        assertFalse(settle.update(true, 1.2, 0.25));
        assertTrue(settle.update(true, 1.25, 0.25));
        assertFalse(settle.update(false, 1.3, 0.25));
        assertFalse(settle.update(true, 1.4, 0.25));
        assertTrue(settle.update(true, 1.7, 0.25));
        settle.reset();
        assertFalse(settle.update(true, 1.8, 0.25));
    }
}
