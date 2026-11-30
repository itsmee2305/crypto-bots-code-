package org.firstinspires.ftc.teamcode.config;

/** Enter measured signs in FL, FR, BL, BR order after running the wheel test. */
public final class DriveConfig {
    private DriveConfig() {}
    public static final int FRONT_LEFT_SIGN = 0, FRONT_RIGHT_SIGN = 0;
    public static final int BACK_LEFT_SIGN = 0, BACK_RIGHT_SIGN = 0;

    // Positive slopes of sign-corrected wheel combinations. Measure a known
    // forward distance, right strafe and clockwise turn on the actual tile.
    public static final double FORWARD_TICKS_PER_INCH = Double.NaN;
    public static final double RIGHT_TICKS_PER_INCH = Double.NaN;
    public static final double CLOCKWISE_TICKS_PER_RADIAN = Double.NaN;

    public static boolean odometryCalibrated() {
        return positive(FORWARD_TICKS_PER_INCH) && positive(RIGHT_TICKS_PER_INCH)
                && positive(CLOCKWISE_TICKS_PER_RADIAN);
    }

    private static boolean positive(double value) {
        return Double.isFinite(value) && value > 0;
    }
}
