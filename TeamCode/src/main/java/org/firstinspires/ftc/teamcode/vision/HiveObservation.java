package org.firstinspires.ftc.teamcode.vision;

/** Alliance filtering and ambiguity handling for one camera frame. Cell 0 is audience-side. */
final class HiveObservation {
    private int matches;
    int cell = -1;
    double distance;
    double error;
    long timestamp;

    void consider(boolean red, String cluster, double height, double minHeight, double maxHeight,
                  double range, double bearingError, long frameNs, long now, long earliest, long maxAge) {
        int candidate;
        if ((red ? "RED AUDIENCE" : "BLUE AUDIENCE").equals(cluster)) candidate = 0;
        else if ((red ? "RED SCORING" : "BLUE SCORING").equals(cluster)) candidate = 1;
        else return;

        if (frameNs <= 0 || frameNs < earliest || frameNs > now || now - frameNs > maxAge
                || !Double.isFinite(height) || !(height >= minHeight && height <= maxHeight)
                || !Double.isFinite(range) || range <= 0 || !Double.isFinite(bearingError)) return;
        matches++;
        cell = matches == 1 ? candidate : -1;
        distance = range;
        error = bearingError;
        timestamp = frameNs;
    }

    boolean ambiguous() { return matches > 1; }
}
