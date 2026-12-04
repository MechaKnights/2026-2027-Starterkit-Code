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

        // ---- Windmill ----
        windmillFeedPower = -0.5;        // half speed: this robot's windmill is a super speed servo

        // ---- Driving ----
        driveSpeed = 0.5;                // 0 to 1

        // ---- Autos ----
        // The 2-motor robot cannot slide sideways, so where the mecanum robot strafes, this one
        // turns, drives, and turns back.

        // "Hive Up" start: intake against the wall, one tile toward the Garden from the Hive tile,
        // touching the line next to the Hive tile (tile B1 at the B1/C1 line).
        routine("Hive Up",
                drive(-4),               // back off the wall just enough to turn
                turn(-30),               // turn right to point at the Hive
                launch(5),               // launch the preloaded Pollen
                turn(-45),               // keep turning right, angled in toward the starting wall
                intakeOn(),
                drive(16),               // head for the Garden, closing in on the wall
                turn(-15),               // line up along the wall, about 2 in closer than before
                drive(14),               // run along the wall into the Garden corner, sweeping up Pollen
                waitSeconds(3),          // keep collecting
                drive(-4),               // back out the way it came in
                turn(15),
                drive(-16),
                turn(84),                // point the back of the robot at parking
                drive(-84).speed(0.8),   // reverse to the near edge of parking (A5), clear of the Flower
                intakeOff());

        // "Hive Down" start: intake against the far wall in tile C6, touching the C6/D6 line.
        routine("Hive Down",
                waitSeconds(8.5),        // let the other robot finish first
                launcherOn(),            // spin up for the last 1.5 seconds of the wait
                waitSeconds(1.5),
                launch(5),               // launch the 4 preloaded Pollen
                launcherOff(),
                drive(-12),              // back off the wall, clear of the Flower on the B6/C6 line
                turn(90),                // turn left to face the side wall
                drive(52));              // drive to the side wall, onto the far edge of parking (A5),
                                         // opposite the Hive Up robot
    }
}
