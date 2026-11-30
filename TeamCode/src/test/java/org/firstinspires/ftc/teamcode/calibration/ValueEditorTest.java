package org.firstinspires.ftc.teamcode.calibration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValueEditorTest {
    private final Calibration calibration = new Calibration();
    private final ValueEditor editor = new ValueEditor(calibration);

    @Test
    public void selectionWrapsAround() {
        int count = editor.values().size();
        assertEquals(0, editor.selectedIndex());
        editor.move(-1);
        assertEquals(count - 1, editor.selectedIndex());
        editor.move(1);
        assertEquals(0, editor.selectedIndex());
    }

    @Test
    public void nudgingChangesTheSelectedValueByItsStep() {
        editor.nudge(2);
        assertEquals(1.01, calibration.get(Calibration.DRIVE_SCALE), 1e-9);
        assertTrue(editor.hasUnsavedChanges());
        editor.nudge(-2);
        assertEquals(1.0, calibration.get(Calibration.DRIVE_SCALE), 1e-9);
    }

    @Test
    public void nudgingStopsAtTheLimits() {
        editor.nudge(100000);
        assertEquals(2.0, calibration.get(Calibration.DRIVE_SCALE), 1e-9);
        editor.nudge(-100000);
        assertEquals(0.5, calibration.get(Calibration.DRIVE_SCALE), 1e-9);
    }

    @Test
    public void repeatedNudgesDoNotDrift() {
        for (int i = 0; i < 100; i++) {
            editor.nudge(1);
        }
        for (int i = 0; i < 100; i++) {
            editor.nudge(-1);
        }
        assertEquals(1.0, calibration.get(Calibration.DRIVE_SCALE), 0);
        assertTrue(calibration.isAllDefault());
    }

    @Test
    public void resetsAndSaveTracking() {
        assertFalse(editor.hasUnsavedChanges());
        editor.resetSelected();
        editor.resetAll();
        assertFalse(editor.hasUnsavedChanges());

        editor.nudge(3);
        editor.markSaved();
        assertFalse(editor.hasUnsavedChanges());
        editor.resetSelected();
        assertTrue(editor.hasUnsavedChanges());
        assertTrue(calibration.isAllDefault());

        editor.move(1);
        editor.nudge(4);
        editor.markSaved();
        editor.resetAll();
        assertTrue(editor.hasUnsavedChanges());
        assertTrue(calibration.isAllDefault());
    }

    @Test
    public void buttonsFireOncePerPress() {
        Buttons buttons = new Buttons();
        assertTrue(buttons.pressed("a", true));
        assertFalse(buttons.pressed("a", true));
        assertFalse(buttons.pressed("a", false));
        assertTrue(buttons.pressed("a", true));
        assertFalse(buttons.pressed("b", false));
        assertTrue(buttons.pressed("b", true));
    }
}
