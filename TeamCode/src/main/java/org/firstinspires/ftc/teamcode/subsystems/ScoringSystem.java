package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.ScoringConfig;
import org.firstinspires.ftc.teamcode.vision.HiveAim;

/** Shared by both match OpModes. This is the only match owner of the feed belts and gate. */
public final class ScoringSystem {
    private boolean red;
    private final IntakeTransfer belts;
    private final Transfer blocker;
    private final Ramp ramp;
    private final Flywheel flywheel;
    private final HiveAim aim;
    private final BatchGate batch = new BatchGate();
    private boolean ready;
    private boolean feeding;
    private double beltsInhibitedUntil;

    public ScoringSystem(HardwareMap map, boolean redAlliance) {
        red = redAlliance;
        belts = new IntakeTransfer(map);
        blocker = new Transfer(map);
        ramp = new Ramp(map);
        flywheel = new Flywheel(map);
        aim = new HiveAim(map);
    }

    /** Select only before starting a match; changing alliance invalidates the last lock. */
    public void selectAlliance(boolean redAlliance) {
        if (red != redAlliance) {
            aim.pause();
            ready = false;
        }
        red = redAlliance;
    }

    public void update(boolean spin, boolean fireRequest, double intakeRequest, boolean deployRamp) {
        if (spin) aim.update(red);
        else aim.pause();
        flywheel.setSpinning(spin);
        ramp.setDeployed(deployRamp);
        double now = System.nanoTime() / 1e9;
        boolean wasFeeding = feeding;
        ready = now >= beltsInhibitedUntil && spin && !deployRamp && aim.ready() && flywheel.ready() && feedCalibrated();
        feeding = batch.update(fireRequest, ready, cell(), now, feedWindowSeconds());
        if (wasFeeding && !feeding) {
            beltsInhibitedUntil = now + ScoringConfig.GATE_CLOSE_SECONDS;
            ready = false;
        }
        blocker.setOpen(feeding);
        // Aiming, opening the gate, and manual collection cannot compete for the belt motor.
        double manual = now >= beltsInhibitedUntil && !spin && !fireRequest && blocker.calibrated() ? intakeRequest : 0;
        belts.run(feeding ? ScoringConfig.FEED_FRACTION : manual);
    }

    private boolean feedCalibrated() {
        return belts.calibrated() && blocker.calibrated() && ramp.calibrated()
                && Double.isFinite(ScoringConfig.GATE_CLOSE_SECONDS) && ScoringConfig.GATE_CLOSE_SECONDS > 0
                && Double.isFinite(feedWindowSeconds()) && feedWindowSeconds() > 0
                && ScoringConfig.FEED_FRACTION > 0 && ScoringConfig.FEED_FRACTION <= 1;
    }

    public boolean ready() { return ready; }
    public boolean feeding() { return feeding; }
    public int cell() { return aim.cell(); }
    public double feedWindowSeconds() { return ScoringConfig.BATCH_SECONDS; }

    public String status() {
        if (!feedCalibrated()) return "Commission belts, gate, ramp and batch settings";
        if (!flywheel.calibrated()) return "Calibrate flywheel";
        if (feeding) return "Feeding POLLEN";
        if (ready) return "READY";
        return aim.status() + (flywheel.ready() ? " | flywheel ready" : " | flywheel below readiness");
    }

    public void stop() {
        belts.stop();
        blocker.setOpen(false);
        flywheel.stop();
        aim.close();
        ready = false;
        feeding = false;
    }
}
