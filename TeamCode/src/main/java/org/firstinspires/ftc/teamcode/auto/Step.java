package org.firstinspires.ftc.teamcode.auto;

import java.util.Locale;

/** One line of an autonomous routine. Create steps with the functions in {@link Steps}. */
public final class Step {

    public enum Type {
        DRIVE, TURN, STRAFE, LAUNCH, INTAKE_ON, INTAKE_OFF, LAUNCHER_ON, LAUNCHER_OFF, WAIT
    }

    public final Type type;
    /** Inches for DRIVE and STRAFE, degrees for TURN, seconds for LAUNCH and WAIT, unused otherwise. */
    public final double amount;
    private double speed = Double.NaN;

    Step(Type type, double amount) {
        this.type = type;
        this.amount = amount;
    }

    /** Overrides the default speed for this one move. From 0 (stopped) to 1 (full power). */
    public Step speed(double speed) {
        this.speed = speed;
        return this;
    }

    public boolean hasSpeed() {
        return !Double.isNaN(speed);
    }

    /** The speed set on this step, or the given default when none was set. */
    public double speedOr(double defaultSpeed) {
        return hasSpeed() ? speed : defaultSpeed;
    }

    /** True for steps that move the drivetrain. */
    public boolean isMove() {
        return type == Type.DRIVE || type == Type.TURN || type == Type.STRAFE;
    }

    /** True for steps that take no time: they only switch something on or off. */
    public boolean isInstant() {
        return type == Type.INTAKE_ON || type == Type.INTAKE_OFF
                || type == Type.LAUNCHER_ON || type == Type.LAUNCHER_OFF;
    }

    /** The step as a student would write it, for telemetry and error messages. */
    public String describe() {
        switch (type) {
            case DRIVE: return withAmount("drive");
            case TURN: return withAmount("turn");
            case STRAFE: return withAmount("strafe");
            case LAUNCH: return withAmount("launch");
            case WAIT: return withAmount("waitSeconds");
            case INTAKE_ON: return "intakeOn()";
            case INTAKE_OFF: return "intakeOff()";
            case LAUNCHER_ON: return "launcherOn()";
            default: return "launcherOff()";
        }
    }

    private String withAmount(String name) {
        String text = String.format(Locale.US, "%s(%s)", name, trim(amount));
        return hasSpeed() ? text + ".speed(" + trim(speed) + ")" : text;
    }

    private static String trim(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e9) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    @Override
    public String toString() {
        return describe();
    }
}
