package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.CalibrationMath;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

/** The launcher wheel, held at a target speed by the motor's built-in velocity control. */
public final class Launcher {
    private final DcMotorEx motor;
    private final double targetVelocity;
    private boolean rawMode = false;

    public Launcher(HardwareMap map, KitDefaults settings, Calibration calibration) {
        motor = Hardware.get(map, DcMotorEx.class, settings.launcherName, "launcher motor", "launcherName");
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(
                settings.launcherP, settings.launcherI, settings.launcherD,
                CalibrationMath.launcherF(
                        calibration.get(Calibration.LAUNCHER_MAX_VELOCITY), settings.launcherF)));
        targetVelocity = settings.launcherTargetVelocity;
    }

    public void set(boolean on) {
        if (rawMode) {
            rawMode = false;
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        motor.setVelocity(on ? targetVelocity : 0);
    }

    /** Drives the motor with raw power and no speed control. Only for measuring its top speed. */
    public void setRawPower(double power) {
        if (!rawMode) {
            rawMode = true;
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        motor.setPower(power);
    }

    /** Current wheel speed in encoder ticks per second. */
    public double velocity() {
        return motor.getVelocity();
    }
}
