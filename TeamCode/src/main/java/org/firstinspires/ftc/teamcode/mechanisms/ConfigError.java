package org.firstinspires.ftc.teamcode.mechanisms;

/** A setup problem a student can fix, with a message written for the Driver Station. */
public class ConfigError extends RuntimeException {
    public ConfigError(String message) {
        super(message);
    }
}
