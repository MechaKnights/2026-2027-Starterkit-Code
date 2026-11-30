package org.firstinspires.ftc.teamcode.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.auto.RoutineValidator;
import org.junit.Test;

public class SettingsTest {

    @Test
    public void tankDefaultsMatchTheKit() {
        TankDefaults defaults = new TankDefaults() { };
        assertEquals(Kit.TANK, defaults.kit);
        assertEquals(1250, defaults.launcherTargetVelocity, 0);
        assertEquals(1200, defaults.launcherMinVelocity, 0);
        assertEquals(-1, defaults.windmillFeedPower, 0);
        assertEquals("left_drive", defaults.leftDriveName);
        assertEquals(96, defaults.wheelDiameterMm, 0);
        assertEquals(537.7, defaults.driveTicksPerRev, 0);
        assertEquals(402, defaults.trackWidthMm, 0);
        assertTrue(defaults.routines().isEmpty());
    }

    @Test
    public void aTeamFileOverridesOnlyWhatItSets() {
        TankDefaults team = new TankDefaults() {
            {
                launcherTargetVelocity = 1100;
            }
        };
        TankDefaults defaults = new TankDefaults() { };
        assertEquals(1100, team.launcherTargetVelocity, 0);
        assertEquals(defaults.launcherMinVelocity, team.launcherMinVelocity, 0);
        assertEquals(defaults.driveSpeed, team.driveSpeed, 0);
    }

    @Test
    public void theShippedTeamSettingsAreValid() {
        TeamSettings settings = new TeamSettings();
        assertFalse(settings.routines().isEmpty());
        assertEquals(java.util.Collections.emptyList(),
                RoutineValidator.validateAll(settings.kit, settings.routines()));
    }
}
