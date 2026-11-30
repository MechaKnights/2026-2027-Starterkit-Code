package org.firstinspires.ftc.teamcode.drive;

/** Decides when a move is really finished: on target, and still on target a moment later. */
public final class Settle {
    private double arrivedAt = Double.NaN;

    public void reset() {
        arrivedAt = Double.NaN;
    }

    /** @return true once the robot has been on target continuously for settleSeconds. */
    public boolean update(boolean onTarget, double nowSeconds, double settleSeconds) {
        if (!onTarget) {
            arrivedAt = Double.NaN;
            return false;
        }
        if (Double.isNaN(arrivedAt)) {
            arrivedAt = nowSeconds;
        }
        return nowSeconds - arrivedAt >= settleSeconds;
    }
}
