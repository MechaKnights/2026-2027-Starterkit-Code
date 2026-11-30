package org.firstinspires.ftc.teamcode.calibration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/*
 * How one physical robot differs from a perfect one.
 *
 * TeamSettings says what the team wants the robot to do. Calibration corrects for this robot's
 * own build: worn wheels, a tight gearbox, a launcher that spins a little slower. It is saved on
 * the Control Hub, so it stays with the robot when the app is reinstalled.
 *
 * A robot that has never been calibrated uses the defaults below, which change nothing.
 */
public final class Calibration {
    public static final String DRIVE_SCALE = "driveScale";
    public static final String STRAFE_SCALE = "strafeScale";
    public static final String ENCODER_TURN_SCALE = "encoderTurnScale";
    public static final String LAUNCHER_MAX_VELOCITY = "launcherMaxVelocity";

    /** One calibration number, with everything needed to show and edit it. */
    public static final class Value {
        public final String key;
        public final String label;
        public final String unit;
        public final double defaultValue;
        public final double min;
        public final double max;
        public final double step;
        private double value;

        Value(String key, String label, String unit, double defaultValue,
              double min, double max, double step) {
            this.key = key;
            this.label = label;
            this.unit = unit;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.step = step;
            this.value = defaultValue;
        }

        public double get() {
            return value;
        }

        public boolean isDefault() {
            return value == defaultValue;
        }

        public boolean accepts(double candidate) {
            return !Double.isNaN(candidate) && candidate >= min && candidate <= max;
        }
    }

    private final Map<String, Value> values = new LinkedHashMap<>();

    public Calibration() {
        add(new Value(DRIVE_SCALE, "Drive distance scale",
                "x (1 = no correction)", 1.0, 0.5, 2.0, 0.005));
        add(new Value(STRAFE_SCALE, "Strafe distance scale (mecanum)",
                "x (1 = no correction)", 1.0, 0.5, 2.0, 0.005));
        add(new Value(ENCODER_TURN_SCALE, "Turn scale (only used without a gyro)",
                "x (1 = no correction)", 1.0, 0.5, 2.0, 0.005));
        add(new Value(LAUNCHER_MAX_VELOCITY, "Launcher top speed",
                "ticks/s (0 = not measured)", 0, 0, 6000, 10));
    }

    private void add(Value value) {
        values.put(value.key, value);
    }

    public double get(String key) {
        return values.get(key).value;
    }

    /** Sets a value if it is in range. Returns false, changing nothing, if it is not. */
    public boolean set(String key, double newValue) {
        Value value = values.get(key);
        if (value == null || !value.accepts(newValue)) {
            return false;
        }
        value.value = newValue;
        return true;
    }

    public void reset(String key) {
        Value value = values.get(key);
        value.value = value.defaultValue;
    }

    public void resetAll() {
        for (Value value : values.values()) {
            value.value = value.defaultValue;
        }
    }

    public List<Value> values() {
        return Collections.unmodifiableList(new ArrayList<>(values.values()));
    }

    public boolean isAllDefault() {
        for (Value value : values.values()) {
            if (!value.isDefault()) {
                return false;
            }
        }
        return true;
    }

    /** The contents of the calibration file: one "name=number" per line. */
    public String toText() {
        StringBuilder text = new StringBuilder();
        text.append("# Robot calibration. Written by the Calibration programs on the Driver Station.\n");
        text.append("# Delete this file to go back to kit defaults.\n");
        for (Value value : values.values()) {
            text.append("# ").append(value.label).append(", ").append(value.unit).append('\n');
            text.append(value.key).append('=')
                    .append(String.format(Locale.US, "%.6f", value.value)).append('\n');
        }
        return text.toString();
    }

    /**
     * Reads calibration text. Anything it cannot use (an unknown name, a number that is missing
     * or out of range) is skipped and explained in the notices, and that value keeps its default.
     */
    public static Calibration fromText(String text, List<String> notices) {
        Calibration calibration = new Calibration();
        if (text == null) {
            return calibration;
        }
        for (String rawLine : text.split("\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int equals = line.indexOf('=');
            if (equals < 1) {
                notices.add("Ignored a calibration line that is not name=number: " + line);
                continue;
            }
            String key = line.substring(0, equals).trim();
            String number = line.substring(equals + 1).trim();
            if (!calibration.values.containsKey(key)) {
                // Probably written by a newer or older version of the code. Harmless.
                continue;
            }
            double parsed;
            try {
                parsed = Double.parseDouble(number);
            } catch (NumberFormatException e) {
                notices.add("Calibration value " + key + " is not a number; using the default.");
                continue;
            }
            if (!calibration.set(key, parsed)) {
                notices.add("Calibration value " + key + "=" + number
                        + " is out of range; using the default.");
            }
        }
        return calibration;
    }
}
