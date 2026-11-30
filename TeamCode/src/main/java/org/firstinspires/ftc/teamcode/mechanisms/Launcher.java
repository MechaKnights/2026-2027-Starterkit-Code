package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.settings.KitDefaults;

/** The launcher wheel, held at a target speed by the motor's built-in velocity control. */
public final class Launcher {
    private final DcMotorEx motor;
    private final double targetVelocity;

    public Launcher(HardwareMap map, KitDefaults settings) {
        motor = Hardware.get(map, DcMotorEx.class, settings.launcherName, "launcher motor", "launcherName");
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(
                settings.launcherP, settings.launcherI, settings.launcherD, settings.launcherF));
        targetVelocity = settings.launcherTargetVelocity;
    }

    public void set(boolean on) {
        motor.setVelocity(on ? targetVelocity : 0);
    }

    /** Current wheel speed in encoder ticks per second. */
    public double velocity() {
        return motor.getVelocity();
    }
}
