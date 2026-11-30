package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.settings.TankDefaults;

/*
 * ============================ YOUR TEAM'S SETTINGS ============================
 *
 * This is the ONLY file your team needs to edit. See docs/TUNING.md for a walkthrough.
 *
 * WHICH KIT: the word after "extends" picks your robot.
 *   2-motor kit:  extends TankDefaults
 *   mecanum kit:  extends MecanumDefaults
 *
 * NUMBERS: to change a setting, write its name, an equals sign, and the new value, as in the
 * examples below. Any setting you do not write here keeps the kit's default.
 *
 * AUTOS: each routine("Name", ...) is one autonomous program on the Driver Station. The steps
 * run from top to bottom. You can reorder them, delete them, or add more.
 *
 *   drive(inches)         forward is positive, backward is negative
 *   turn(degrees)         left (counter-clockwise) is positive, right is negative
 *   strafe(inches)        left is positive; mecanum kit only
 *   launch(seconds)       spin up the launcher and feed it
 *   intakeOn() / intakeOff()
 *   launcherOn() / launcherOff()    spin up early, while driving
 *   waitSeconds(seconds)
 *   Add .speed(0.3) after a move to run just that move slower or faster (0 to 1).
 *
 * After any change: reinstall the app on the robot.
 */
public class TeamSettings extends TankDefaults {
    {
        // ---- Launcher ----
        launcherTargetVelocity = 1250;   // encoder ticks per second
        launcherMinVelocity = 1200;      // only feed above this speed

        // ---- Driving ----
        driveSpeed = 0.5;                // 0 to 1

        // ---- Autos ----
        // Start: intake against the wall, in front of your Hive (Red: tile C1, Blue: tile D6).
        routine("Cycle",
                launch(5),               // launch the 4 preloaded Pollen
                drive(-12),              // back off the wall
                turn(-90),               // face the Garden corner
                drive(50),               // drive along the wall
                intakeOn(),
                turn(90),                // face the wall again
                drive(12).speed(0.3),    // push into the Pollen slowly
                drive(-12),
                intakeOff(),
                turn(-90),
                launcherOn(),            // spin up on the way back
                drive(-50),
                turn(90),
                drive(12),               // back against the wall, in front of the Hive
                launch(5),
                drive(-12));
    }
}
