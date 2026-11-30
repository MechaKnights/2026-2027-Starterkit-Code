package org.firstinspires.ftc.teamcode.calibration;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Loads and saves a robot's calibration file. */
public final class CalibrationStore {
    private CalibrationStore() { }

    /** What came back from loading: the values, and anything worth telling the team. */
    public static final class Loaded {
        public final Calibration calibration;
        /** True when a calibration file exists on this robot. */
        public final boolean fromFile;
        public final List<String> notices;

        Loaded(Calibration calibration, boolean fromFile, List<String> notices) {
            this.calibration = calibration;
            this.fromFile = fromFile;
            this.notices = Collections.unmodifiableList(notices);
        }

        /** One line for telemetry. */
        public String summary() {
            if (!fromFile) {
                return "kit defaults (this robot has not been calibrated)";
            }
            return calibration.isAllDefault() ? "saved, all at default" : "saved values loaded";
        }
    }

    /** Never fails: a missing or unreadable file gives defaults and a notice. */
    public static Loaded load(File file) {
        List<String> notices = new ArrayList<>();
        if (file == null || !file.isFile()) {
            return new Loaded(new Calibration(), false, notices);
        }
        try {
            String text = new String(readAll(file), StandardCharsets.UTF_8);
            return new Loaded(Calibration.fromText(text, notices), true, notices);
        } catch (IOException e) {
            notices.add("Could not read the calibration file; using kit defaults. (" + e.getMessage() + ")");
            return new Loaded(new Calibration(), false, notices);
        }
    }

    /** Writes to a temporary file first, so a power cut cannot leave a half-written calibration. */
    public static void save(File file, Calibration calibration) throws IOException {
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Could not create the folder " + folder);
        }
        File temporary = new File(file.getAbsolutePath() + ".tmp");
        try (OutputStream out = new FileOutputStream(temporary)) {
            out.write(calibration.toText().getBytes(StandardCharsets.UTF_8));
        }
        if (file.exists() && !file.delete()) {
            throw new IOException("Could not replace " + file);
        }
        if (!temporary.renameTo(file)) {
            throw new IOException("Could not write " + file);
        }
    }

    private static byte[] readAll(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) > 0) {
                bytes.write(buffer, 0, count);
            }
            return bytes.toByteArray();
        }
    }
}
