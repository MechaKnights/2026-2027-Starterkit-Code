package org.firstinspires.ftc.teamcode.calibration;

import java.util.HashMap;
import java.util.Map;

/** Turns "this button is held" into "this button was just pressed", once per press. */
public final class Buttons {
    private final Map<String, Boolean> wasDown = new HashMap<>();

    /** True only on the first loop the button is down. */
    public boolean pressed(String name, boolean isDown) {
        Boolean before = wasDown.put(name, isDown);
        return isDown && (before == null || !before);
    }
}
