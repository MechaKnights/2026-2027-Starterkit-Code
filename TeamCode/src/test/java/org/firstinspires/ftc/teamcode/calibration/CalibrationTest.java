package org.firstinspires.ftc.teamcode.calibration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class CalibrationTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void defaultsChangeNothing() {
        Calibration calibration = new Calibration();
        assertTrue(calibration.isAllDefault());
        assertEquals(1.0, calibration.get(Calibration.DRIVE_SCALE), 0);
        assertEquals(0, calibration.get(Calibration.LAUNCHER_MAX_VELOCITY), 0);
    }

    @Test
    public void outOfRangeValuesAreRefused() {
        Calibration calibration = new Calibration();
        assertFalse(calibration.set(Calibration.DRIVE_SCALE, 5));
        assertFalse(calibration.set(Calibration.DRIVE_SCALE, Double.NaN));
        assertEquals(1.0, calibration.get(Calibration.DRIVE_SCALE), 0);
        assertTrue(calibration.set(Calibration.DRIVE_SCALE, 1.04));
        assertFalse(calibration.isAllDefault());
    }

    @Test
    public void saveThenLoadReturnsTheSameValues() throws Exception {
        File file = new File(folder.getRoot(), "sub/calibration.txt");
        Calibration calibration = new Calibration();
        calibration.set(Calibration.DRIVE_SCALE, 1.043);
        calibration.set(Calibration.LAUNCHER_MAX_VELOCITY, 2540);
        CalibrationStore.save(file, calibration);
        CalibrationStore.save(file, calibration);

        CalibrationStore.Loaded loaded = CalibrationStore.load(file);
        assertTrue(loaded.fromFile);
        assertTrue(loaded.notices.isEmpty());
        assertEquals(1.043, loaded.calibration.get(Calibration.DRIVE_SCALE), 1e-9);
        assertEquals(2540, loaded.calibration.get(Calibration.LAUNCHER_MAX_VELOCITY), 1e-9);
        assertEquals(1.0, loaded.calibration.get(Calibration.STRAFE_SCALE), 0);
        assertEquals("saved values loaded", loaded.summary());
    }

    @Test
    public void aMissingFileGivesDefaults() {
        CalibrationStore.Loaded loaded = CalibrationStore.load(new File(folder.getRoot(), "nope.txt"));
        assertFalse(loaded.fromFile);
        assertTrue(loaded.calibration.isAllDefault());
        assertTrue(loaded.notices.isEmpty());
        assertTrue(loaded.summary().startsWith("kit defaults"));
    }

    @Test
    public void badLinesAreSkippedWithANotice() {
        List<String> notices = new ArrayList<>();
        Calibration calibration = Calibration.fromText(
                "# comment\n\ndriveScale=1.02\nstrafeScale=banana\nencoderTurnScale=9\n"
                        + "someFutureValue=3\nnonsense\n", notices);
        assertEquals(1.02, calibration.get(Calibration.DRIVE_SCALE), 1e-9);
        assertEquals(1.0, calibration.get(Calibration.STRAFE_SCALE), 0);
        assertEquals(1.0, calibration.get(Calibration.ENCODER_TURN_SCALE), 0);
        assertEquals(3, notices.size());
    }

    @Test
    public void aCorruptFileStillLoads() throws Exception {
        File file = folder.newFile("garbage.txt");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[] {0, 1, 2, (byte) 0xff, '\n', '=', '=', '\n'});
        }
        CalibrationStore.Loaded loaded = CalibrationStore.load(file);
        assertTrue(loaded.calibration.isAllDefault());
    }

    @Test
    public void scaleIsCorrectedFromAMeasurement() {
        // Asked for 48, went 46: needs to try harder.
        assertEquals(48.0 / 46.0, CalibrationMath.correctedScale(1.0, 48, 46), 1e-9);
        // Asked for 48, went 50: ease off. The correction stacks on the scale already in use.
        assertEquals(1.02 * 48.0 / 50.0, CalibrationMath.correctedScale(1.02, 48, 50), 1e-9);
        assertEquals(1.0, CalibrationMath.correctedScale(1.0, 48, 48), 1e-9);
    }

    @Test
    public void impossibleMeasurementsAreRejected() {
        assertTrue(Double.isNaN(CalibrationMath.correctedScale(1.0, 48, 0)));
        assertTrue(Double.isNaN(CalibrationMath.correctedScale(1.0, 48, -3)));
        assertTrue(Double.isNaN(CalibrationMath.correctedScale(1.0, 48, 20)));
        assertTrue(Double.isNaN(CalibrationMath.correctedScale(1.0, 48, 90)));
    }

    @Test
    public void launcherGainComesFromTopSpeed() {
        assertEquals(12.5, CalibrationMath.launcherF(0, 12.5), 0);
        assertEquals(32767.0 / 2600, CalibrationMath.launcherF(2600, 12.5), 1e-9);
        assertTrue(CalibrationMath.isPlausibleMaxVelocity(2600, 1250));
        assertFalse(CalibrationMath.isPlausibleMaxVelocity(900, 1250));
        assertFalse(CalibrationMath.isPlausibleMaxVelocity(9000, 1250));
    }
}
