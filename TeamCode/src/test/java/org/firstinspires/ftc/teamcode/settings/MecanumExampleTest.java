package org.firstinspires.ftc.teamcode.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.firstinspires.ftc.teamcode.auto.RoutineValidator;
import org.junit.Test;

import java.util.Collections;

/** Keeps the mecanum example in docs/examples honest: the same routine must be valid. */
public class MecanumExampleTest {

    private static class Example extends MecanumDefaults {
        {
            routine("Cycle",
                    launch(5),
                    drive(-12),
                    strafe(-50),
                    intakeOn(),
                    drive(12).speed(0.3),
                    drive(-12),
                    intakeOff(),
                    launcherOn(),
                    strafe(50),
                    drive(12),
                    launch(5),
                    drive(-12));
        }
    }

    @Test
    public void theMecanumExampleIsValidOnTheMecanumKit() {
        Example example = new Example();
        assertEquals(Kit.MECANUM, example.kit);
        assertEquals(MecanumDriveMode.ENCODER_GYRO, example.mecanumDriveMode);
        assertEquals(Collections.emptyList(),
                RoutineValidator.validateAll(example.kit, example.routines()));
    }

    @Test
    public void theSameRoutineIsRejectedOnTheTankKit() {
        Example example = new Example();
        assertFalse(RoutineValidator.validateAll(Kit.TANK, example.routines()).isEmpty());
    }
}
