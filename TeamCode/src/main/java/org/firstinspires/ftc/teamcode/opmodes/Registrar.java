package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;

import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.firstinspires.ftc.teamcode.TeamSettings;
import org.firstinspires.ftc.teamcode.auto.Routine;
import org.firstinspires.ftc.teamcode.opmodes.calibrate.CalibrateDistance;
import org.firstinspires.ftc.teamcode.opmodes.calibrate.CalibrateEncoderTurn;
import org.firstinspires.ftc.teamcode.opmodes.calibrate.CalibrateLauncher;
import org.firstinspires.ftc.teamcode.opmodes.calibrate.CalibrationViewEdit;
import org.firstinspires.ftc.teamcode.opmodes.calibrate.CheckMotorDirections;
import org.firstinspires.ftc.teamcode.settings.Kit;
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
    static final String CALIBRATION_GROUP = "Team Calibration";
    static final String TANK_TELEOP = "TeleOp: 2-Motor";
    static final String MECANUM_TELEOP = "TeleOp: Mecanum";

    @OpModeRegistrar
    public static void register(OpModeManager manager) {
        KitDefaults settings;
        try {
            settings = new TeamSettings();
        } catch (Throwable problem) {
            String message = problem.getMessage() == null ? problem.toString() : problem.getMessage();
            manager.register(meta("SETTINGS ERROR", GROUP, OpModeMeta.Flavor.AUTONOMOUS, null),
                    new SettingsErrorOpMode(message));
            return;
        }

        String teleop = null;
        if (settings.kit == Kit.TANK) {
            teleop = TANK_TELEOP;
            manager.register(meta(teleop, GROUP, OpModeMeta.Flavor.TELEOP, null), new TankTeleop());
            manager.register(tool("Calibrate: Turn (no-gyro backup)"), new CalibrateEncoderTurn());
        } else if (settings.kit == Kit.MECANUM) {
            teleop = MECANUM_TELEOP;
            manager.register(meta(teleop, GROUP, OpModeMeta.Flavor.TELEOP, null), new MecanumTeleop());
            manager.register(tool("Calibrate: Strafe Distance"), new CalibrateDistance(true));
        }
        manager.register(tool("Calibrate: Drive Distance"), new CalibrateDistance(false));
        manager.register(tool("Calibrate: Launcher"), new CalibrateLauncher());
        manager.register(tool("Check: Motor Directions"), new CheckMotorDirections());
        manager.register(tool("Calibration: View and Edit"), new CalibrationViewEdit());

        List<Routine> routines = settings.routines();
        Set<String> used = new HashSet<>();
        for (int i = 0; i < routines.size(); i++) {
            String name = routines.get(i).name == null ? "" : routines.get(i).name.trim();
            String display = "Auto: " + (name.isEmpty() ? "(no name)" : name);
            // The Driver Station needs every program to have its own name.
            while (!used.add(display)) {
                display += " (" + (i + 1) + ")";
            }
            manager.register(meta(display, GROUP, OpModeMeta.Flavor.AUTONOMOUS, teleop), new RoutineAuto(i));
        }
    }

    /** Calibration programs are listed under TeleOp so they are never cut off by the auto timer. */
    private static OpModeMeta tool(String name) {
        return meta(name, CALIBRATION_GROUP, OpModeMeta.Flavor.TELEOP, null);
    }

    private static OpModeMeta meta(String name, String group, OpModeMeta.Flavor flavor,
                                   String teleopToPreselect) {
        OpModeMeta.Builder builder = new OpModeMeta.Builder()
                .setName(name)
                .setGroup(group)
                .setFlavor(flavor);
        if (teleopToPreselect != null) {
            builder.setTransitionTarget(teleopToPreselect);
        }
        return builder.build();
    }
}
