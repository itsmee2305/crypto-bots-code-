package org.firstinspires.ftc.teamcode.config;

/** Measure with the team's belts, blocker and a legal load before using match feed. */
public final class ScoringConfig {
    private ScoringConfig() {}

    // Maximum open time for ONE batch. Zero keeps automatic release unavailable.
    public static final double BATCH_SECONDS = 0;
    // Worst measured servo closing time, including loaded travel.
    public static final double GATE_CLOSE_SECONDS = 0;
    // Fraction of calibrated intake power used to advance POLLEN during a batch.
    public static final double FEED_FRACTION = 0;
}
