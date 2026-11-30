package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;

import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.auto.Routine;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 * Decides which programs appear on the Driver Station. It reads TeamSettings, so a team only
 * sees programs for its own kit, and gets one autonomous program for every routine it wrote.
 */
public final class Registrar {
    private Registrar() { }

    static final String GROUP = "Team";

    @OpModeRegistrar
    public static void register(OpModeManager manager) {
        KitDefaults settings;
        try {
            settings = new TeamSettings();
        } catch (Throwable problem) {
            String message = problem.getMessage() == null ? problem.toString() : problem.getMessage();
            manager.register(meta("SETTINGS ERROR", OpModeMeta.Flavor.AUTONOMOUS, null),
                    new SettingsErrorOpMode(message));
            return;
        }

        List<Routine> routines = settings.routines();
        Set<String> used = new HashSet<>();
        for (int i = 0; i < routines.size(); i++) {
            String name = routines.get(i).name == null ? "" : routines.get(i).name.trim();
            String display = "Auto: " + (name.isEmpty() ? "(no name)" : name);
            // The Driver Station needs every program to have its own name.
            while (!used.add(display)) {
                display += " (" + (i + 1) + ")";
            }
            manager.register(meta(display, OpModeMeta.Flavor.AUTONOMOUS, null), new RoutineAuto(i));
        }
    }

    private static OpModeMeta meta(String name, OpModeMeta.Flavor flavor, String teleopToPreselect) {
        OpModeMeta.Builder builder = new OpModeMeta.Builder()
                .setName(name)
                .setGroup(GROUP)
                .setFlavor(flavor);
        if (teleopToPreselect != null) {
            builder.setTransitionTarget(teleopToPreselect);
        }
        return builder.build();
    }
}
