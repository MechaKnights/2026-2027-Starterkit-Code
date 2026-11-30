package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.auto.RobotActions;
import org.firstinspires.ftc.teamcode.calibration.Calibration;
import org.firstinspires.ftc.teamcode.settings.KitDefaults;

/** The launcher and intake working together. Shared by autonomous and teleop on every kit. */
public final class Mechanisms implements RobotActions {
    private final KitDefaults settings;
    private final Launcher launcher;
    private final Intake intake;
    private boolean feeding = false;

    public Mechanisms(HardwareMap map, KitDefaults settings, Calibration calibration) {
        this.settings = settings;
        this.launcher = new Launcher(map, settings, calibration);
        this.intake = new Intake(map, settings);
    }

    @Override
    public void apply(boolean launcherOn, boolean feed, boolean intakeOn) {
        applyManual(launcherOn, feed, intakeOn ? settings.intakeCollectPower : 0);
    }

    /**
     * Same as apply(), but with the intake power given directly, so a driver can run the intake
     * at any speed or in reverse.
     */
    public void applyManual(boolean launcherOn, boolean feed, double intakePower) {
        launcher.set(launcherOn);
        feeding = FeedLogic.shouldFeed(feed, launcher.velocity(), settings.launcherMinVelocity);
        double power = feeding
                ? Math.max(intakePower, settings.intakeLaunchAssistPower)
                : intakePower;
        intake.set(power, feeding ? settings.windmillFeedPower : 0);
    }

    @Override
    public void stop() {
        launcher.set(false);
        intake.set(0, 0);
        feeding = false;
    }

    public double launcherVelocity() {
        return launcher.velocity();
    }

    public boolean isFeeding() {
        return feeding;
    }
}
