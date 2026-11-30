package org.firstinspires.ftc.teamcode.calibration;

import java.util.List;

/** The logic behind the Calibration View and Edit screen: pick a value, nudge it, reset it. */
public final class ValueEditor {
    private final Calibration calibration;
    private int selected = 0;
    private boolean unsaved = false;

    public ValueEditor(Calibration calibration) {
        this.calibration = calibration;
    }

    public List<Calibration.Value> values() {
        return calibration.values();
    }

    public int selectedIndex() {
        return selected;
    }

    public Calibration.Value selected() {
        return values().get(selected);
    }

    /** Moves the selection down (positive) or up (negative), wrapping at the ends. */
    public void move(int direction) {
        int count = values().size();
        selected = ((selected + direction) % count + count) % count;
    }

    /** Changes the selected value by a number of steps. Stops at the value's limits. */
    public void nudge(int steps) {
        Calibration.Value value = selected();
        double candidate = value.get() + steps * value.step;
        candidate = Math.max(value.min, Math.min(value.max, candidate));
        // Snap to the step grid so repeated nudges do not build up rounding error.
        candidate = Math.rint(candidate / value.step) * value.step;
        if (candidate != value.get() && calibration.set(value.key, candidate)) {
            unsaved = true;
        }
    }

    public void resetSelected() {
        if (!selected().isDefault()) {
            calibration.reset(selected().key);
            unsaved = true;
        }
    }

    public void resetAll() {
        if (!calibration.isAllDefault()) {
            calibration.resetAll();
            unsaved = true;
        }
    }

    public boolean hasUnsavedChanges() {
        return unsaved;
    }

    public void markSaved() {
        unsaved = false;
    }
}
