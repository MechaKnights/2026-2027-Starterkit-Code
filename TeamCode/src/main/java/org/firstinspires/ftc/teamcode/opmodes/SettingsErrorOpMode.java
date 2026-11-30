package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

/** Shown on the Driver Station when TeamSettings itself cannot be loaded. */
final class SettingsErrorOpMode extends OpMode {
    private final String message;

    SettingsErrorOpMode(String message) {
        this.message = message;
    }

    @Override
    public void init() {
        show();
    }

    @Override
    public void loop() {
        show();
    }

    private void show() {
        telemetry.addLine("TeamSettings could not be loaded. Fix this and reinstall:");
        telemetry.addLine(message);
    }
}
