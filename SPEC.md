# Spec: Multi-kit StarterBot framework (BIOBUZZ 2026-2027)

Status: APPROVED 2026-11-29.
Written: 2026-11-29.
Deadline: competition on Saturday 2026-12-05.

## Objective

One codebase, on one `main` branch, that runs both goBILDA starter kits used by MechaKnights teams.

- **Tank kit:** the stock 2-motor robot that is built and running today.
- **Mecanum kit:** the 4-motor mecanum robot with odometry.

Both kits share the launcher, intake, and windmill code and the same autonomous step engine.
Only the driving differs per kit.

### Users

- **Students** on several teams, each team with one robot, with little Java experience.
  They tune their robot by editing one settings file and reinstalling.
- **The maintainer** (mentor), who owns the shared code and pushes updates all season.

### User stories

1. As a student, I change launcher speed, drive speeds, and timings in one file, without opening any logic file.
2. As a student, I rewrite my auto as a list of raw moves that I can reorder, add to, or remove.
3. As a student, I run a calibration program from the Driver Station and my robot corrects for its own build differences, with nothing to retype.
4. As a student, I can see the saved calibration values, edit them, and reset them.
5. As a student, I only see my own kit's programs on the Driver Station.
6. As the maintainer, I ship a fix and every team gets it without losing their settings or their calibration.
7. As a mecanum team, I have a working auto on Saturday even if Pedro Pathing is not tuned in time.

### Out of scope for now

- Named field places ("go to Garden").
  The design below leaves room for them; they are not built.
- Live tuning from a browser or dashboard for team settings.
- A branch per kit.
- Position sensing on the tank kit.
  It uses wheel encoders for distance and the Control Hub gyro for heading only.
- Vision and AprilTags.

## Assumptions

Correct any of these before approval.

1. Both kits have the same launcher, intake motor, two intake servos, and windmill servo, with the same configuration names as today (`launcher`, `intake`, `left_intake_servo`, `right_intake_servo`, `windmill`).
2. Every robot uses a REV Control Hub whose built-in IMU is in the robot configuration as `imu`.
3. The mecanum odometry is believed to be a goBILDA Pinpoint with two pods.
   This is unconfirmed, so all odometry-dependent work is scheduled last.
4. Teams build in Android Studio and install over USB or Wi-Fi.
5. Red and Blue run the same auto because the field is rotationally symmetric, so one routine serves both alliances.

## Capability map

| Module id | Responsibility | Depends on |
|---|---|---|
| `settings` | Kit defaults, the team settings file, kit selection | none |
| `calibration` | Per-robot corrections saved on the Control Hub; load, save, view, edit, reset | `settings` |
| `mechanisms` | Launcher, intake, windmill; shared by both kits and by teleop | `settings`, `calibration` |
| `drive-tank` | 2-motor driving: encoder distance, gyro turns | `settings`, `calibration` |
| `drive-mecanum` | 4-motor driving: encoder distance, gyro heading hold, strafing | `settings`, `calibration` |
| `auto-engine` | Step list, step runner, routine registration | `mechanisms`, a drive module |
| `teleop` | One driver program per kit using the shared mechanisms | `mechanisms`, a drive module |
| `calibration-programs` | Driver Station programs that measure and save corrections | `calibration`, `mechanisms`, a drive module |
| `drive-pedro` | Mecanum driving through Pedro Pathing | `drive-mecanum` hardware, `auto-engine` |

Build order: `settings` → `mechanisms` → `drive-tank` → `auto-engine` → `teleop` → `calibration` → `calibration-programs` → `drive-mecanum` → `drive-pedro`.

`drive-pedro` is last on purpose, and it is the only module that touches the odometry.
Everything before it gives both kits a working auto using wheel encoders and the gyro only.

## Design decisions

### One team settings file

`TeamSettings.java` is the only file a student edits.
It extends kit defaults and overrides only what the team changes.
New settings added upstream arrive with a default, so an old team file keeps compiling.
After the first release the maintainer never edits `TeamSettings.java` upstream, so pulling an update cannot conflict with a team's tuning.

### The auto is a list of raw moves

A routine is an ordered list of steps.
Each named routine appears on the Driver Station as its own autonomous program.

Step vocabulary for this release:

| Step | Meaning | Kits |
|---|---|---|
| `drive(inches)` | Forward (positive) or backward | both |
| `turn(degrees)` | Positive is counter-clockwise | both |
| `strafe(inches)` | Positive is left | mecanum only |
| `launch(seconds)` | Spin up, feed while at speed | both |
| `intakeOn()` / `intakeOff()` | Intake motor and servos | both |
| `launcherOn()` / `launcherOff()` | Pre-spin the launcher during moves | both |
| `waitSeconds(seconds)` | Pause | both |

A move may take `.speed(0..1)` to override the default speed.
A routine that uses `strafe` on the tank kit fails at INIT with a plain message on the Driver Station, not mid-match.

Steps are data objects handed to a `Drive` interface.
A future `goTo(place)` step is a new step type plus a table of places; it needs no change to routines already written.

### Kit selection and Driver Station programs

`TeamSettings` names the kit once, by the defaults class it extends (`extends TankDefaults` or `extends MecanumDefaults`).
Programs are registered dynamically, so a team sees only its own kit's teleop, routines, and calibration programs.

### Turning uses the gyro on both kits

Turns close on the Control Hub IMU heading instead of counting wheel rotations.
This removes most turn error from wheel slip and makes turn calibration unnecessary on a healthy robot.
If the IMU is missing from the configuration, the tank kit falls back to encoder turns and says so on telemetry.

### Calibration is separate from settings

- **Settings** say what the team wants the robot to do. They live in `TeamSettings.java`.
- **Calibration** says how this physical robot differs from a perfect one. It lives in a file on that robot's Control Hub and survives reinstalling the app.

Calibration values for this release:

| Value | Default | How it is measured |
|---|---|---|
| Drive distance scale | 1.0 | Robot drives a set distance; student enters the tape-measured result with the gamepad |
| Strafe distance scale (mecanum) | 1.0 | Same, sideways |
| Turn scale (encoder fallback only) | 1.0 | Automatic: robot spins and compares encoders with the gyro |
| Launcher feedforward (F) | kit default | Automatic: robot measures top launcher speed |
| Motor direction check | pass | Automatic: each drive motor pulses and its encoder sign is checked; mismatches are reported, not silently fixed |

A robot with no calibration file runs on defaults.
A `Calibration: View and Edit` program shows every saved value, lets a student nudge any value with the gamepad, and can reset one or all to default.
Every OpMode shows on INIT whether calibration is loaded or default.

### Pedro Pathing

Pedro Pathing is added as a second `Drive` implementation for the mecanum kit.
The same routines run through it; `drive`, `turn`, and `strafe` become short Pedro paths from the current pose.
`TeamSettings` chooses `MecanumDriveMode.ENCODER_GYRO` (default) or `MecanumDriveMode.PEDRO`.
Pedro's own tuning uses Pedro's tuning programs and its constants file, done by a mentor with the robot in hand.
That tuning is the one place a dashboard is allowed.

**Go/no-go:** Friday 2026-12-04, end of practice.
Because odometry work is last, Pedro tuning cannot start before Thursday, so this is a stretch goal for Saturday.
Pedro ships as the default for Saturday only if the acceptance test below passes.
Otherwise the mecanum kit competes on `ENCODER_GYRO` and Pedro follows the next week.

## Tech stack

- FTC SDK 12.0.0 (`FtcRobotController` v12.0), Java 8 source level, Android Gradle build, Gradle 9.1.0.
- JUnit 4 for unit tests on the JVM (new `testImplementation` dependency).
- Pedro Pathing, latest stable release at implementation time, version pinned in `build.dependencies.gradle` (new dependency, plus its Maven repository).
- No other new libraries.

## Commands

All commands run from any directory.

```bash
# Build the app for the kit named in TeamSettings.java (2-motor in this repository)
cd /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code && ANDROID_HOME=~/Library/Android/sdk JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :TeamCode:assembleDebug

# Build the mecanum app from the mecanum starting file, without touching TeamSettings.java
cd /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code && ANDROID_HOME=~/Library/Android/sdk JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :TeamCode:assembleDebug -Pkit=mecanum

# Run unit tests
cd /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code && ANDROID_HOME=~/Library/Android/sdk JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :TeamCode:testDebugUnitTest

# Install on a connected Control Hub.
# Every build copies the app to dist/ (which git ignores), named for its kit.
~/Library/Android/sdk/platform-tools/adb install -r /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/dist/TeamCode-2motor-debug.apk
~/Library/Android/sdk/platform-tools/adb install -r /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/dist/TeamCode-mecanum-debug.apk
```

There is no lint task in this project.
The compile must finish with no new warnings from `TeamCode`.

## Project structure

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
  TeamSettings.java          → THE file students edit. Never changed upstream after first release.
  settings/                  → KitDefaults, TankDefaults, MecanumDefaults, Kit enum
  calibration/               → Calibration values, load/save on the Control Hub
  mechanisms/                → Launcher, Intake (shared by both kits)
  drive/                     → Drive interface, TankDrive, MecanumDrive, PedroDrive
  auto/                      → Step, Steps (the builder students call), StepRunner, Routine
  opmodes/                   → Registrar, RoutineAuto, TankTeleop, MecanumTeleop
  opmodes/calibrate/         → Calibration programs, View and Edit
  pedro/                     → Pedro constants and tuning programs
TeamCode/src/test/java/org/firstinspires/ftc/teamcode/   → JUnit tests, mirroring the packages above
docs/TUNING.md               → Student guide: settings, writing a routine, calibration
SPEC.md                      → This file
tasks/                       → plan.md and todo.md (next phase)
```

The four existing files (`BioBuzzCycleAuto*`, `BioBuzzStarterbotTeleop`, `StarterBotAuto`) are replaced by the structure above once the tank kit passes its acceptance tests.

## Code style

The team file is the style that matters most.
It must read like a list of facts, with no logic.

```java
public class TeamSettings extends TankDefaults {   // or MecanumDefaults
    {
        // Launcher
        launcherTargetVelocity = 1250;   // encoder ticks per second
        launcherMinVelocity = 1200;      // only feed above this speed

        // Driving
        driveSpeed = 0.5;
        turnSpeed = 0.2;

        // Autos. Each routine shows up on the Driver Station.
        routine("Cycle",
            launch(5),
            drive(-12),
            turn(-90),
            drive(50),
            intakeOn(),
            turn(90),
            drive(12).speed(0.3),
            drive(-12),
            intakeOff(),
            turn(-90),
            launcherOn(),
            drive(-50),
            turn(90),
            drive(12),
            launch(5),
            drive(-12));
    }
}
```

Conventions for shared code:

- Distances in inches and angles in degrees at every student-facing surface; kit dimensions stay in millimeters inside the defaults.
- Every setting has a unit in its comment.
- Hardware is written once per loop, never twice.
- No blocking waits; everything is a state machine driven from `loop()`.
- Any failure a student can cause (bad step for the kit, missing hardware name, negative time) is reported at INIT in plain words.
- No em dashes in comments or docs.

## Testing strategy

**Unit tests (JUnit, run on the laptop, no robot):**

- Step list construction and validation, including rejecting `strafe` on the tank kit.
- Step runner sequencing against a fake `Drive` and fake mechanisms, including timeouts.
- Settings inheritance: a team file that overrides nothing equals the kit defaults.
- Calibration math: scale from measured distance, launcher F from top speed, and save then load returns the same values.
- Inches and degrees to encoder ticks for both kits.

Logic is written test-first.
Hardware classes stay thin so the tested logic never touches the SDK.

**On-robot acceptance tests (per kit, on field tiles):**

Listed under Success criteria.
Results are recorded in `tasks/todo.md` with the date and robot.

## Boundaries

**Always**

- Run the unit tests and a full build before every commit.
- Keep `main` installable on both kits.
- Keep every existing setting name working; add new ones with a default.
- Test on the real robot before telling teams to update.

**Ask first**

- Adding any dependency beyond JUnit and Pedro Pathing.
- Renaming or removing a setting or a step.
- Changing hardware configuration names.
- Changing the calibration file format in a way that drops saved values.
- Pushing to GitHub or merging to `main`.

**Never**

- Edit `TeamSettings.java` upstream after the first release.
- Edit `FtcRobotController/` or any generated file.
- Add blocking sleeps or loops inside an OpMode.
- Silently correct a hardware problem; report it on the Driver Station.
- Remove or skip a failing test to get a build out.

## Success criteria

**Must be true for Saturday 2026-12-05:**

1. `main` builds, and all unit tests pass.
2. Tank kit: the "Cycle" routine written in `TeamSettings.java` runs start to finish on the real robot inside 30 seconds.
3. Tank kit: a 90 degree `turn` ends within 3 degrees, and a 48 inch `drive` ends within 1.5 inches after calibration.
4. Mecanum kit, `ENCODER_GYRO` mode: a routine with `drive`, `turn`, `strafe`, and `launch` runs start to finish on the real robot inside 30 seconds.
5. Both kits: teleop drives and launches using the shared mechanisms.
6. A student who has not seen the code changes one number and reorders two steps using only `TeamSettings.java` and `docs/TUNING.md`, reinstalls, and sees the change, with no mentor edits.
7. Each kit's Driver Station shows only that kit's programs.
8. Drive calibration and launcher calibration run, save on the Control Hub, survive an app reinstall, and are visible and editable in `Calibration: View and Edit`.
9. With the calibration file deleted, both kits still run on defaults.
10. Pulling an upstream update into a clone with a modified `TeamSettings.java` produces no conflict.

**Pedro go/no-go on Friday 2026-12-04:**

11. In `PEDRO` mode the mecanum robot runs the same routine as criterion 4, and after it returns to its start spot it is within 2 inches and 3 degrees, three runs in a row.

If 11 fails, `ENCODER_GYRO` stays the default and Pedro continues after the event.

## Risks

- **Six days.** Mitigation: the build order delivers the tank kit first and treats Pedro as optional.
- **Mecanum robot access.** Its drive, calibration, and Pedro work all need the robot in hand. Mitigation: unit-test everything that can be tested without it, and schedule robot time by Tuesday.
- **Strafing by encoders is imprecise.** Mitigation: strafe scale calibration and gyro heading hold; Pedro removes the problem once tuned.
- **Tank kit drift.** Without position sensing, error grows over a long routine. Mitigation: gyro turns, calibration, and routines that re-square against a wall.
- **Replacing code that runs today.** Mitigation: the existing auto files stay until the new tank auto passes criteria 2 and 3.

## Open questions

1. What exactly is the mecanum odometry hardware, and what are its configuration names and pod offsets?
2. What are the mecanum drive motor configuration names and which motor model (gear ratio) are they?
3. Does the mecanum robot use the same launcher, intake, and windmill hardware as the tank kit (assumption 1)?
4. How do teams get updates: `git pull`, or a downloaded zip?
   A zip overwrites `TeamSettings.java`, so zip users would need a one-line "keep your settings file" step in `docs/TUNING.md`.
5. On which days this week is each robot available for on-robot testing?
6. RESOLVED 2026-11-29: the mecanum `ENCODER_GYRO` mode uses drive motor encoders and the gyro only.
   It does not depend on the odometry, which is handled last.
