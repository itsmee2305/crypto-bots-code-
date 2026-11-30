package org.firstinspires.ftc.teamcode.subsystems;

/** A fresh series of in-band motor encoder samples is required for feed readiness. */
final class VelocityWindow {
    private static final long MAX_SAMPLE_GAP = 250_000_000L;
    private long lastSample;
    private long firstInBand;
    private boolean tracking;

    void sample(long now, double velocity, double target, double tolerance) {
        if (!(Math.abs(velocity - target) <= tolerance)) {
            tracking = false;
        } else if (!tracking || now - lastSample > MAX_SAMPLE_GAP) {
            firstInBand = now;
            tracking = true;
        }
        lastSample = now;
    }

    boolean stable(long now, double seconds) {
        return tracking && now - lastSample <= MAX_SAMPLE_GAP && lastSample - firstInBand >= seconds * 1e9;
    }

    void reset() { tracking = false; }
}
