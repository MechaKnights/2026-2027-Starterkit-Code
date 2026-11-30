package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.HardwareMap;

/** Looks devices up in the robot configuration and explains clearly when one is missing. */
public final class Hardware {
    private Hardware() { }

    /**
     * @param what        a plain description of the device, such as "launcher motor"
     * @param settingName the TeamSettings field that holds the name, such as "launcherName"
     */
    public static <T> T get(HardwareMap map, Class<T> type, String name, String what, String settingName) {
        T device = map.tryGet(type, name);
        if (device == null) {
            throw new ConfigError("Cannot find the " + what + " named \"" + name + "\" in the robot "
                    + "configuration. Fix the name in the Driver Station configuration, or set "
                    + settingName + " in TeamSettings to match it.");
        }
        return device;
    }
}
