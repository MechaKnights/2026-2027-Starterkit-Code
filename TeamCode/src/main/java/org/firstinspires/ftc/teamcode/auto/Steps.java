package org.firstinspires.ftc.teamcode.auto;

/** The functions that create steps. TeamSettings can call these by their short names. */
public final class Steps {
    private Steps() { }

    public static Step drive(double inches) { return new Step(Step.Type.DRIVE, inches); }

    public static Step turn(double degrees) { return new Step(Step.Type.TURN, degrees); }

    public static Step strafe(double inches) { return new Step(Step.Type.STRAFE, inches); }

    public static Step launch(double seconds) { return new Step(Step.Type.LAUNCH, seconds); }

    public static Step waitSeconds(double seconds) { return new Step(Step.Type.WAIT, seconds); }

    public static Step intakeOn() { return new Step(Step.Type.INTAKE_ON, 0); }

    public static Step intakeOff() { return new Step(Step.Type.INTAKE_OFF, 0); }

    public static Step launcherOn() { return new Step(Step.Type.LAUNCHER_ON, 0); }

    public static Step launcherOff() { return new Step(Step.Type.LAUNCHER_OFF, 0); }
}
