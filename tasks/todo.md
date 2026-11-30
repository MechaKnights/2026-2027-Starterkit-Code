# Task list: Multi-kit StarterBot framework

Plan: `/Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/tasks/plan.md`.
Spec: `/Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/SPEC.md`.

Paths below are relative to `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/` unless they start with another folder.
Tests mirror them under `TeamCode/src/test/java/org/firstinspires/ftc/teamcode/`.

Commands used in every task:

```bash
# TEST
cd /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code && ANDROID_HOME=~/Library/Android/sdk JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :TeamCode:testDebugUnitTest

# BUILD
cd /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code && ANDROID_HOME=~/Library/Android/sdk JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :TeamCode:assembleDebug

# BUILD the mecanum app (uses docs/examples/TeamSettings-mecanum.java.txt)
cd /Users/jhumes/Code/Custom/2026-2027-Starterkit-Code && ANDROID_HOME=~/Library/Android/sdk JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :TeamCode:assembleDebug -Pkit=mecanum
```

Builds land in `/Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/dist/` as `TeamCode-2motor-debug.apk` and `TeamCode-mecanum-debug.apk`.

Every task ends with TEST and BUILD passing.

## Phase 1: Tank kit end to end

- [x] **Task 1: Test setup and settings classes** (M)
  - Description: add JUnit, and create the settings hierarchy and the team file with today's tank numbers.
  - Acceptance:
    - `./gradlew :TeamCode:testDebugUnitTest` runs and passes at least one test.
    - `TeamSettings` with no overrides equals `TankDefaults`.
    - Every field has a unit in its comment; no SDK imports in `settings/`.
  - Verify: TEST, BUILD.
  - Dependencies: none.
  - Files: `TeamCode/build.gradle`, `settings/Kit.java`, `settings/KitDefaults.java`, `settings/TankDefaults.java`, `TeamSettings.java`, test `settings/SettingsTest.java`.

- [x] **Task 2: Auto steps and routine builder** (M)
  - Description: the step data types and the builder functions students call (`drive`, `turn`, `strafe`, `launch`, `intakeOn`, `intakeOff`, `launcherOn`, `launcherOff`, `waitSeconds`, `.speed()`, `routine(name, ...)`).
  - Acceptance:
    - A routine written exactly as in the spec's code sample compiles inside `TeamSettings`.
    - Validation rejects `strafe` for `Kit.TANK`, negative times, speeds outside 0..1, duplicate routine names, and empty routines, each with a plain-language message naming the routine and step number.
  - Verify: TEST, BUILD.
  - Dependencies: Task 1.
  - Files: `auto/Step.java`, `auto/Steps.java`, `auto/Routine.java`, `auto/RoutineValidator.java`, test `auto/StepsTest.java`.

- [x] **Task 3: Step runner and Drive interface** (M)
  - Description: the non-blocking runner that executes a routine one step at a time against a `Drive` and the mechanisms, written test-first with fakes.
  - Acceptance:
    - Steps run in order; a move finishes when the drive reports done or its timeout passes.
    - `launch` holds for its duration and stops the feed after; `intakeOn` and `launcherOn` persist across later steps until turned off.
    - The runner exposes current step number and name for telemetry and stops all outputs at the end.
  - Verify: TEST, BUILD.
  - Dependencies: Task 2.
  - Files: `drive/Drive.java`, `auto/StepRunner.java`, `auto/RobotActions.java`, test `auto/StepRunnerTest.java`, test fakes.

- [x] **Task 4: Shared mechanisms** (S)
  - Description: `Launcher` and `Intake` wrappers used by auto and teleop, with the feed-only-at-speed rule and the confirmed windmill direction.
  - Acceptance:
    - The feed decision (at speed or not) is a pure function with tests.
    - Each motor and servo is written once per loop.
    - A missing hardware name is reported at INIT in plain words.
  - Verify: TEST, BUILD.
  - Dependencies: Task 1.
  - Files: `mechanisms/Launcher.java`, `mechanisms/Intake.java`, `mechanisms/FeedLogic.java`, test `mechanisms/FeedLogicTest.java`.

- [x] **Task 5: TankDrive** (M)
  - Description: 2-motor driving behind the `Drive` interface: encoder distance for `drive`, gyro heading for `turn`, encoder-turn fallback when no IMU is configured.
  - Acceptance:
    - Inches to ticks and heading error math are pure and tested (including wrap-around at 180 degrees).
    - `strafe` is unsupported and never reached, because validation rejects it at INIT.
    - With no IMU configured, turns fall back to encoders and telemetry says so.
  - Verify: TEST, BUILD.
  - Dependencies: Task 3.
  - Files: `drive/TankDrive.java`, `drive/DriveMath.java`, `drive/Heading.java`, test `drive/DriveMathTest.java`.

- [x] **Task 6: RoutineAuto and dynamic registration** (M)
  - Description: one autonomous OpMode class that runs a named routine, and a registrar that creates one Driver Station entry per routine for the selected kit only.
  - Acceptance:
    - With `kit = Kit.TANK`, the Driver Station lists one auto per routine in `TeamSettings` and no mecanum programs.
    - A validation error shows on the Driver Station at INIT and the routine does not start.
    - Telemetry shows step number, step name, elapsed time, and launcher speed.
  - Verify: TEST, BUILD, install on the tank robot and confirm the list.
  - Status 2026-11-29: code complete, TEST and BUILD pass. The Driver Station list is not yet confirmed on a robot; that happens at Checkpoint A.
  - Dependencies: Tasks 3, 4, 5.
  - Files: `opmodes/Registrar.java`, `opmodes/RoutineAuto.java`, `opmodes/RobotFactory.java`.

### Checkpoint A: tank auto on the real robot (Mon 11/30)

- [x] TEST and BUILD pass.
- Status 2026-11-30: the mentor reported "everything worked" on the 2-motor robot. The individual measurements below were not reported one by one.
- [ ] The "Cycle" routine from `TeamSettings.java` runs start to finish inside 30 seconds (success criterion 2).
- [ ] A 90 degree `turn` ends within 3 degrees (first half of criterion 3).
- [ ] Reordering two steps in `TeamSettings.java`, reinstalling, and re-running shows the new order.
- [ ] Review with the human before proceeding. Record date and robot here.

- [x] **Task 7: Tank teleop and removal of old programs** (S)
  - Status 2026-11-30: the five old program files are deleted after the mentor reported the 2-motor robot working on the new framework.
  - Description: `TankTeleop` on the shared mechanisms with the same controls as today, then delete the four old programs.
  - Acceptance:
    - Controls match `BioBuzzStarterbotTeleop` (arcade drive, triggers for intake, bumpers for launcher and feed).
    - `BioBuzzCycleAuto*`, `BioBuzzStarterbotTeleop`, and `StarterBotAuto` are deleted, only after Checkpoint A passed.
    - Autos preselect the kit's teleop.
  - Verify: TEST, BUILD, drive and launch on the tank robot (criterion 5).
  - Dependencies: Checkpoint A.
  - Files: `opmodes/TankTeleop.java`, `opmodes/Registrar.java`, four deletions.

## Phase 2: Calibration and student guide

- [x] **Task 8: Calibration store** (S)
  - Description: the calibration values, their defaults, and loading and saving a key-value file on the Control Hub.
  - Acceptance:
    - Save then load returns identical values; unknown keys are ignored; a missing or corrupt file yields defaults and a notice.
    - Scale-from-measurement and launcher-F-from-top-speed are pure and tested, with out-of-range results rejected.
    - Drive and launcher code apply the corrections; INIT telemetry says "calibrated" or "defaults".
  - Verify: TEST, BUILD.
  - Dependencies: Task 5.
  - Files: `calibration/Calibration.java`, `calibration/CalibrationStore.java`, `calibration/CalibrationMath.java`, tests for each, small edits to `drive/TankDrive.java` and `mechanisms/Launcher.java`.

- [x] **Task 9: Calibration programs** (M)
  - Description: Driver Station programs for drive distance, launcher speed control, motor direction check, and encoder turn scale.
  - Acceptance:
    - Drive: robot drives a set distance, student dials in the measured distance with the gamepad, value saves on confirm.
    - Launcher and turn scale run with no student input beyond start and confirm.
    - Direction check reports each motor as pass or fail and changes nothing by itself.
  - Verify: TEST, BUILD, run each on the tank robot.
  - Status 2026-11-29: code complete for Tasks 8 to 10, TEST and BUILD pass. None of the calibration programs has run on a robot; that happens at Checkpoint B.
  - Dependencies: Task 8.
  - Files: `opmodes/calibrate/CalibrateDrive.java`, `CalibrateLauncher.java`, `CalibrateTurn.java`, `CheckMotorDirections.java`, `opmodes/Registrar.java`.

- [x] **Task 10: Calibration View and Edit** (S)
  - Description: a program that lists every saved value, edits any of them with the gamepad, and resets one or all.
  - Acceptance:
    - Every value in `Calibration` appears with its unit and its default.
    - Edits and resets save only on an explicit confirm button.
    - The value-stepping logic is pure and tested.
  - Verify: TEST, BUILD, edit and reset a value on the robot.
  - Dependencies: Task 8.
  - Files: `opmodes/calibrate/CalibrationViewEdit.java`, `calibration/ValueEditor.java`, test `calibration/ValueEditorTest.java`.

### Checkpoint B: tank calibration on the real robot (Tue 12/1)

- [ ] After drive calibration, a 48 inch `drive` ends within 1.5 inches (criterion 3).
- [ ] Calibration survives reinstalling the app (criterion 8).
- [ ] With the calibration file deleted, the robot runs on defaults (criterion 9).
- [ ] Review with the human before proceeding. Record date and robot here.

- [ ] **Task 11: Student guide and the student test** (S)
  - Status 2026-11-29: `docs/TUNING.md` and `docs/examples/TeamSettings-mecanum.java.txt` are written. The student test and the pull test are not done.
  - Description: `docs/TUNING.md` covering the settings file, writing a routine, calibration, and updating without losing settings.
  - Acceptance:
    - One sentence per line; no em dashes; every command works from any directory.
    - A student who has not seen the code changes one number and reorders two steps using only the guide (criterion 6).
    - `git pull` of a later commit into a clone with a modified `TeamSettings.java` gives no conflict (criterion 10).
  - Verify: the student test, witnessed; the pull test, run in a scratch clone.
  - Dependencies: Task 7.
  - Files: `docs/TUNING.md`, `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/readme.md`.

## Phase 3: Mecanum on encoders and gyro

- [x] **Task 12: MecanumDrive** (M)
  - Description: 4-motor driving behind the `Drive` interface: `drive`, `turn`, and `strafe` using drive motor encoders with gyro heading hold. No odometry.
  - Acceptance:
    - Wheel-target math for drive and strafe is pure and tested.
    - Heading is held during drive and strafe.
    - `MecanumDefaults` holds motor names, directions, wheel size, and ticks per revolution as settings.
  - Verify: TEST, BUILD.
  - Dependencies: Task 3. Needs open question 1 (motor names and model) for correct defaults.
  - Files: `settings/MecanumDefaults.java`, `drive/MecanumDrive.java`, `drive/MecanumMath.java`, test `drive/MecanumMathTest.java`.

- [ ] **Task 13: Mecanum teleop, registration, and strafe calibration** (M)
  - Status 2026-11-29: code complete for Tasks 12 and 13, TEST and BUILD pass. Motor names, directions, and wheel size are unconfirmed defaults. Nothing has run on the mecanum robot; that happens at Checkpoint C.
  - Description: `MecanumTeleop` on the shared mechanisms, kit filtering for mecanum, and a strafe distance calibration program.
  - Acceptance:
    - With `kit = Kit.MECANUM`, only mecanum programs are listed (criterion 7).
    - Teleop drives, strafes, turns, and launches.
    - Strafe scale saves and is applied.
  - Verify: TEST, BUILD, install on the mecanum robot.
  - Dependencies: Tasks 6, 8, 12.
  - Files: `opmodes/MecanumTeleop.java`, `opmodes/calibrate/CalibrateStrafe.java`, `opmodes/Registrar.java`, `opmodes/RobotFactory.java`.

### Checkpoint C: mecanum on the real robot (Wed 12/2)

- [ ] A routine with `drive`, `turn`, `strafe`, and `launch` runs start to finish inside 30 seconds (criterion 4).
- [ ] Teleop drives and launches (criterion 5).
- [ ] Motor direction check passes on all four motors.
- [ ] Review with the human before proceeding. Record date and robot here.
- [ ] From this point both kits have a competition-ready app.

## Phase 4: Odometry and Pedro Pathing (last)

- [ ] **Task 14: Confirm the odometry hardware** (XS)
  - Description: read the mecanum robot's active configuration and identify the odometry device, its name, and pod offsets.
  - Acceptance:
    - Device type, configuration name, pod offsets, and encoder directions are written into `SPEC.md` open question 1.
    - If it is not a Pinpoint, stop and review before Task 15.
  - Verify: values read back on telemetry while pushing the robot by hand.
  - Dependencies: Checkpoint C.
  - Files: `SPEC.md`.

- [ ] **Task 15: Add Pedro Pathing and its tuning programs** (S)
  - Description: add the pinned Pedro dependency and repository, its constants file, and its tuning programs, shown only for the mecanum kit.
  - Acceptance:
    - The app builds for both kits and the tank kit's behavior is unchanged.
    - Pedro's localization test reports sensible motion when the robot is pushed by hand.
  - Verify: TEST, BUILD, localization test on the robot.
  - Dependencies: Task 14.
  - Files: `build.dependencies.gradle`, `pedro/Constants.java`, `pedro/Tuning.java`, `opmodes/Registrar.java`.

- [ ] **Task 16: Tune Pedro on the robot** (M, mentor with robot)
  - Description: run Pedro's tuning sequence and record the results in its constants file.
  - Acceptance:
    - Localization, velocity, and follower tuning are complete and committed.
    - Pedro's own line and curve tests track visibly straight and return to start.
  - Verify: Pedro's test programs on field tiles.
  - Dependencies: Task 15.
  - Files: `pedro/Constants.java`.

- [ ] **Task 17: PedroDrive** (M)
  - Description: a `Drive` implementation that turns `drive`, `turn`, and `strafe` into Pedro paths from the current pose, selected by `mecanumDriveMode` in `TeamSettings`.
  - Acceptance:
    - Target-pose math from a raw move is pure and tested.
    - The same routine runs in `ENCODER_GYRO` and `PEDRO` modes with no edits.
    - `ENCODER_GYRO` remains the default.
  - Verify: TEST, BUILD, run the Checkpoint C routine in `PEDRO` mode.
  - Dependencies: Task 16.
  - Files: `drive/PedroDrive.java`, `drive/PoseMath.java`, test `drive/PoseMathTest.java`, `settings/MecanumDefaults.java`, `opmodes/RobotFactory.java`.

### Checkpoint D: Pedro go/no-go (Fri 12/4, end of practice)

- [ ] In `PEDRO` mode the routine returns to its start within 2 inches and 3 degrees, three runs in a row (criterion 11).
- [ ] Go: the mecanum team's `TeamSettings.java` sets `PEDRO`. No-go: it stays `ENCODER_GYRO` and Phase 4 continues after the event.
- [ ] Code freeze. Build and hand out the final APK for each kit.
