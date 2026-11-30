# Tuning your robot

This guide is for students.
You only ever edit one file: `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/TeamSettings.java`.
You never need to open any other code file.

## The loop

1. Change something in `TeamSettings.java`.
2. Reinstall the app on the robot (the green Run button in Android Studio).
3. Run it and watch what the robot does.
4. Repeat.

## 1. Pick your kit

The first line of the class picks your robot.

```java
public class TeamSettings extends TankDefaults {      // the 2-motor kit
public class TeamSettings extends MecanumDefaults {   // the mecanum kit
```

Android Studio will underline the word in red until you press Alt+Enter (Option+Enter on a Mac) to import it.
The Driver Station only shows programs for the kit you picked.

## 2. Change a number

Write the setting's name, an equals sign, and the new value.

```java
launcherTargetVelocity = 1100;   // was 1250: shots were going too far
driveSpeed = 0.4;                // was 0.5: slower and more accurate
```

Any setting you do not write keeps its default.
To see every setting and its default, read `settings/KitDefaults.java` and then `settings/TankDefaults.java` or `settings/MecanumDefaults.java`.
Read them, but do not edit them.

Settings teams change most often:

| Setting | What it does | Unit |
|---|---|---|
| `launcherTargetVelocity` | How fast the launcher spins. Higher shoots further. | encoder ticks per second |
| `launcherMinVelocity` | The launcher only feeds above this speed. Keep it about 50 below the target. | encoder ticks per second |
| `windmillFeedPower` | Feed direction and speed. Flip the sign if it feeds backward. | -1 to 1 |
| `driveSpeed` | Default power for `drive()` and `strafe()`. | 0 to 1 |
| `turnSpeed` | Highest power used during a `turn()`. | 0 to 1 |
| `moveTimeoutSeconds` | How long to push on a blocked move before giving up. | seconds |
| `hubLogoFacing`, `hubUsbFacing` | How your Control Hub is mounted. Turns will be wrong if these are wrong. | a direction |

## 3. Write an auto

Each `routine(...)` is one autonomous program.
It appears on the Driver Station as "Auto:" followed by its name.
The steps run from top to bottom.

```java
routine("Launch and leave",
        launch(5),
        drive(-24));
```

| Step | What it does |
|---|---|
| `drive(inches)` | Forward is positive. Backward is negative. |
| `turn(degrees)` | Left (counter-clockwise from above) is positive. Right is negative. |
| `strafe(inches)` | Slide sideways. Left is positive. Mecanum kit only. |
| `launch(seconds)` | Spin up the launcher and feed it for this long. |
| `intakeOn()` and `intakeOff()` | The intake stays on until you turn it off. |
| `launcherOn()` and `launcherOff()` | Spin the launcher up early, while driving, so `launch()` starts at speed. |
| `waitSeconds(seconds)` | Do nothing for this long. |

Add `.speed(0.3)` to one move to run just that move slower or faster.

```java
drive(12).speed(0.3),
```

Rules that trip people up:

- Every step ends with a comma, except the last one, which ends with `);`.
- You can have as many routines as you like. Each needs its own name.
- A field tile is 24 inches.
- Red and Blue use the same routine, because the field is the same layout turned half way around.
- Autonomous lasts 30 seconds. Watch the "Time" line on the Driver Station.

If you make a mistake, the Driver Station tells you when you press INIT, and the robot does not move.
The message names the routine and the step number.

## 4. Calibrate your robot

Two robots built from the same kit do not drive exactly the same.
Calibration measures your robot and saves the correction on the robot itself.
It is optional: a robot that skips it runs on kit defaults.
The calibration stays on the robot when you reinstall the app.

The programs are on the Driver Station under TeleOp, in the group "Team Calibration".
Each one shows its instructions on the screen before you press START.

| Program | When to run it | What you do |
|---|---|---|
| Check: Motor Directions | First, on a new robot, or after rewiring. | Put the robot on blocks. Watch each wheel roll forward. |
| Calibrate: Drive Distance | When `drive(48)` does not go 48 inches. | Mark the start. Measure how far it went. Dial that in with the D-pad. Press A. |
| Calibrate: Strafe Distance | Mecanum only. When `strafe(48)` does not go 48 inches. | Same as drive distance, sideways. |
| Calibrate: Launcher | Once per robot, and after changing the launcher wheel or motor. | Empty the hopper. Press START. Press A to save. |
| Calibrate: Turn (no-gyro backup) | 2-motor kit only. Only if you sometimes run without the gyro. | Press START. Press A to save. |
| Calibration: View and Edit | Any time. | See every saved value. Change one, reset one, or reset all. |

Run drive calibration on the same surface you will compete on, with a charged battery.
Run it twice: the second run should land on 48 inches.

Every program tells you on INIT whether it is using saved calibration or kit defaults.

## 5. Get updates without losing your settings

The maintainer never changes `TeamSettings.java`, so updating will not overwrite your work.

If you use git, open a terminal in your project folder and run:

```bash
git pull
```

If you downloaded a zip instead:

1. Copy your `TeamSettings.java` somewhere safe.
2. Unzip the new version.
3. Copy your `TeamSettings.java` back over the new one.

Your calibration is saved on the robot, not in the project, so it is not affected either way.

## When something goes wrong

| What you see | What to do |
|---|---|
| "CANNOT RUN" on the Driver Station | Read the message. It says which name or step to fix. |
| "NO GYRO" on the INIT screen | Add the Control Hub's IMU to the robot configuration with the name `imu`. |
| Turns go the wrong way or stop at the wrong angle | Check `hubLogoFacing` and `hubUsbFacing` match how your hub is mounted. |
| The robot drives backward when it should go forward | Run "Check: Motor Directions". |
| "Blocked moves skipped" during auto | The robot could not reach a target in time. Something was in the way, or the move needs more power. |
| The launcher never feeds | It is not reaching `launcherMinVelocity`. Charge the battery, or run "Calibrate: Launcher". |
| An "Auto:" program is missing | Its routine has a mistake that stopped the file from compiling, or you have not reinstalled. |
