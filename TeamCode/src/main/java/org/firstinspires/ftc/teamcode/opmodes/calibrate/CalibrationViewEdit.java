package org.firstinspires.ftc.teamcode.opmodes.calibrate;

import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.calibration.ValueEditor;

import java.util.List;
import java.util.Locale;

/*
 * Shows every calibration value saved on this robot and lets a student change or reset them.
 * Nothing moves. Nothing is saved until A is pressed.
 */
public final class CalibrationViewEdit extends CalibrationOpMode {
    private ValueEditor editor;

    @Override
    protected void setUp() {
        editor = new ValueEditor(calibration);
    }

    @Override
    protected void showInstructions() {
        show();
        telemetry.addLine("Press START to edit.");
    }

    @Override
    protected void run() {
        if (buttons.pressed("down", gamepad1.dpad_down)) editor.move(1);
        if (buttons.pressed("up", gamepad1.dpad_up)) editor.move(-1);
        if (buttons.pressed("right", gamepad1.dpad_right)) editor.nudge(gamepad1.right_bumper ? 10 : 1);
        if (buttons.pressed("left", gamepad1.dpad_left)) editor.nudge(gamepad1.right_bumper ? -10 : -1);
        if (buttons.pressed("x", gamepad1.x)) editor.resetSelected();
        if (buttons.pressed("y", gamepad1.y) && gamepad1.left_bumper) editor.resetAll();
        if (buttons.pressed("a", gamepad1.a) && save()) editor.markSaved();

        show();
        telemetry.addLine("D-pad up/down: choose.  Left/right: change (hold right bumper for x10).");
        telemetry.addLine("X: reset this value.  Left bumper + Y: reset ALL.  A: SAVE.");
        if (editor.hasUnsavedChanges()) {
            telemetry.addLine("* UNSAVED CHANGES. Press A to save, or STOP to throw them away.");
        }
    }

    private void show() {
        List<Calibration.Value> values = calibration.values();
        for (int i = 0; i < values.size(); i++) {
            Calibration.Value value = values.get(i);
            String marker = editor != null && i == editor.selectedIndex() ? "> " : "  ";
            telemetry.addLine(String.format(Locale.US, "%s%s: %.3f%s", marker, value.label, value.get(),
                    value.isDefault() ? " (default)" : String.format(Locale.US, " (default %.3f)", value.defaultValue)));
            telemetry.addLine("      " + value.unit);
        }
    }

    @Override
    protected void halt() { }
}
