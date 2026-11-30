# Implementation Plan: Multi-kit StarterBot framework

Spec: `/Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/SPEC.md` (approved 2026-11-29).
Task list: `/Users/jhumes/Code/Custom/2026-2027-Starterkit-Code/tasks/todo.md`.
Deadline: competition on Saturday 2026-12-05.

## Overview

Rebuild the team code as one framework that runs the tank kit and the mecanum kit from a single `main` branch.
Students edit one file, `TeamSettings.java`, to tune numbers and to write autos as lists of raw moves.
Per-robot calibration is saved on the Control Hub.
The tank kit is delivered first because it is built and running.
The mecanum kit then gets an auto that uses wheel encoders and the gyro only.
All odometry and Pedro Pathing work is last, because the odometry hardware is not confirmed.

## Architecture decisions

- **Pure logic is separated from hardware.**
  Step lists, the step runner, unit conversions, settings, and calibration math have no SDK imports, so they are unit-tested on the laptop.
  Hardware classes are thin wrappers.
- **One `Drive` interface, three implementations.**
  `TankDrive`, `MecanumDrive` (encoders and gyro), and `PedroDrive`.
  The step runner only knows the interface, so a routine runs unchanged on any of them.
- **Settings are instance fields on a class hierarchy.**
  `TeamSettings extends TankDefaults` or `MecanumDefaults`, which extend `KitDefaults`.
  New settings get a default upstream, so old team files keep compiling.
- **Programs are registered dynamically** with the SDK's `@OpModeRegistrar`, filtered by the kit named in `TeamSettings`.
  Each named routine becomes one autonomous entry.
- **Calibration is a small key-value file on the Control Hub**, loaded at INIT and applied as corrections on top of settings.
  A missing or unreadable file means defaults, with a telemetry notice.
- **Gyro heading for turns on both kits**, with an encoder fallback on the tank kit when no IMU is configured.
- **Old programs stay until replaced.**
  `BioBuzzCycleAuto*`, `BioBuzzStarterbotTeleop`, and `StarterBotAuto` are deleted only after Checkpoint A passes on the robot.

## Dependency graph

```
settings (KitDefaults, TeamSettings)
   ├── auto steps + validation ── step runner ──┐
   ├── mechanisms (Launcher, Intake) ───────────┤
   ├── Drive interface                          │
   │      ├── TankDrive ────────────────────────┼── RoutineAuto + Registrar ── tank auto on robot
   │      ├── MecanumDrive ─────────────────────┤        └── teleop per kit
   │      └── PedroDrive (odometry, LAST) ──────┘
   └── calibration store ── calibration programs ── View and Edit
```

## Schedule

| Day | Work | Needs a robot |
|---|---|---|
| Sun 11/29 - Mon 11/30 | Phase 1: tank kit end to end (Tasks 1-7) | Tank robot Monday for Checkpoint A |
| Tue 12/1 | Phase 2: calibration and student guide (Tasks 8-11) | Tank robot for Checkpoint B |
| Wed 12/2 | Phase 3: mecanum on encoders and gyro (Tasks 12-13) | Mecanum robot for Checkpoint C |
| Thu 12/3 - Fri 12/4 | Phase 4: odometry and Pedro (Tasks 14-17) | Mecanum robot both days |
| Fri 12/4 evening | Code freeze, final APK for each kit | Both |

## Task list

See `tasks/todo.md` for acceptance criteria, verification, and files.

### Phase 1: Tank kit end to end
- Task 1: Test setup and settings classes
- Task 2: Auto steps and routine builder
- Task 3: Step runner and `Drive` interface
- Task 4: Shared mechanisms (launcher, intake)
- Task 5: `TankDrive`
- Task 6: `RoutineAuto` and dynamic registration
- Checkpoint A: tank auto on the real robot
- Task 7: Tank teleop and removal of old programs

### Phase 2: Calibration and student guide
- Task 8: Calibration store
- Task 9: Calibration programs
- Task 10: Calibration View and Edit
- Checkpoint B: tank calibration on the real robot
- Task 11: `docs/TUNING.md` and the student test

### Phase 3: Mecanum on encoders and gyro
- Task 12: `MecanumDrive`
- Task 13: Mecanum teleop, registration, and strafe calibration
- Checkpoint C: mecanum auto and teleop on the real robot

### Phase 4: Odometry and Pedro Pathing (last)
- Task 14: Confirm the odometry hardware
- Task 15: Add Pedro Pathing and its tuning programs
- Task 16: Tune Pedro on the robot
- Task 17: `PedroDrive`
- Checkpoint D: Pedro go/no-go, Friday 12/4

## Parallelization

- Tasks 4 and 5 are independent once Task 3 defines the `Drive` interface.
- Task 11 (the guide) can be written alongside Tasks 8-10.
- Task 12 can be written and unit-tested before the mecanum robot is available; only Checkpoint C needs it.
- Everything in Phase 4 is sequential and needs the robot.

## Risks and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Six days to the event | High | Tank kit first; every phase ends with an installable app; Pedro is a stretch goal |
| Odometry last leaves two days for Pedro | High | Mecanum competes on encoders and gyro unless Checkpoint D passes; no Pedro code is on by default |
| Mecanum robot details unknown (motor names, model) | Medium | Needed by Wednesday morning; defaults are settings, so they can be changed in `TeamSettings.java` without a code change |
| Replacing a working tank auto | Medium | Old programs stay installed until Checkpoint A passes |
| Gyro not in the robot configuration | Medium | Encoder-turn fallback on tank; clear INIT message on both kits |
| Encoder strafing is imprecise | Medium | Gyro heading hold plus strafe scale calibration; routines should square against a wall |
| Teams update by zip and overwrite their settings | Medium | Answer open question 4; the guide tells zip users to keep their `TeamSettings.java` |

## Open questions

1. Mecanum drive motor configuration names and motor model. Needed before Checkpoint C.
2. Does the mecanum robot have the same launcher, intake, and windmill as the tank kit?
3. How do teams get updates: `git pull` or a zip?
4. Which days is each robot available this week?
5. Odometry hardware, names, and pod offsets. Answered by Task 14 on the robot.
