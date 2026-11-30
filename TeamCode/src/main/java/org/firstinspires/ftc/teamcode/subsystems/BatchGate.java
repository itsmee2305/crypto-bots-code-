package org.firstinspires.ftc.teamcode.subsystems;

/** One request opens one bounded batch. Interrupted batches need a fresh request. */
final class BatchGate {
    private boolean previousRequest;
    private boolean open;
    private int openingCell;
    private double openedAt;

    boolean update(boolean request, boolean ready, int cell, double now, double maxSeconds) {
        boolean newRequest = request && !previousRequest;
        previousRequest = request;
        if (!request || !ready || cell < 0 || !Double.isFinite(maxSeconds) || maxSeconds <= 0) {
            open = false;
        } else if (newRequest) {
            openingCell = cell;
            openedAt = now;
            open = true;
        } else if (cell != openingCell || now - openedAt >= maxSeconds) {
            open = false;
        }
        return open;
    }
}
