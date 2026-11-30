package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.settings.KitDefaults;

/** The intake roller, the two corner servos, and the windmill that feeds the launcher. */
public final class Intake {
    private final DcMotor roller;
    private final CRServo leftServo;
    private final CRServo rightServo;
    private final CRServo windmill;

    public Intake(HardwareMap map, KitDefaults settings) {
        roller = Hardware.get(map, DcMotor.class, settings.intakeName, "intake motor", "intakeName");
        leftServo = Hardware.get(map, CRServo.class, settings.leftIntakeServoName,
                "left intake servo", "leftIntakeServoName");
        rightServo = Hardware.get(map, CRServo.class, settings.rightIntakeServoName,
                "right intake servo", "rightIntakeServoName");
        windmill = Hardware.get(map, CRServo.class, settings.windmillName, "windmill servo", "windmillName");

        roller.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // The right servo mirrors the left, so both pull elements inward.
        rightServo.setDirection(DcMotorSimple.Direction.REVERSE);
        windmill.setDirection(DcMotorSimple.Direction.REVERSE);
        set(0, 0);
    }

    /**
     * @param intakePower   -1 to 1; positive pulls elements in
     * @param windmillPower -1 to 1; the sign that feeds the launcher is windmillFeedPower
     */
    public void set(double intakePower, double windmillPower) {
        roller.setPower(intakePower);
        leftServo.setPower(intakePower);
        rightServo.setPower(intakePower);
        windmill.setPower(windmillPower);
    }
}
