package org.firstinspires.ftc.teamcode.config;

/** Fill in measured values from the Tests OpModes. NaN keeps that mechanism uncommissioned. */
public final class MechanismConfig {
    private MechanismConfig() {}

    // Signed raw power that collects POLLEN. The intake and transfer share a belt motor.
    public static final double COLLECT_POWER = Double.NaN;

    // Signed motor-encoder ticks/second that produce a repeatable shot from the tested range.
    // Measure at the encoder on this motor. Shaft RPM and belt ratio are not needed in these units.
    public static final double FLYWHEEL_TARGET_TPS = Double.NaN;
    public static final double FLYWHEEL_TOLERANCE_TPS = Double.NaN;
    public static final double FLYWHEEL_STABLE_SECONDS = 0.20;

    // Normalized Servo positions in the SDK FORWARD direction.
    public static final double BLOCKER_CLOSED = Double.NaN;
    public static final double BLOCKER_OPEN = Double.NaN;
    public static final double RAMP_STOWED = Double.NaN;
    public static final double RAMP_DEPLOYED = Double.NaN;

    public static boolean validEndpoints(double first, double second) {
        return first >= 0 && first <= 1 && second >= 0 && second <= 1 && first != second;
    }
}
