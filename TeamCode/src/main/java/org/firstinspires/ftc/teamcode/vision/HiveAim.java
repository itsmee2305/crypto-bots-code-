package org.firstinspires.ftc.teamcode.vision;

import com.qualcomm.robotcore.hardware.HardwareMap;
import java.util.List;
import java.util.Locale;
import org.firstinspires.ftc.teamcode.config.AimConfig;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;

/** Owns vision and turret commands; never commands the drive, intake, blocker or flywheel. */
public final class HiveAim implements AutoCloseable {
    private final Turret turret;
    private final HiveCamera camera;
    private final boolean dryRun;
    private boolean active, red, locked, sweepRight = true;
    private int cell = -1;
    private long earliest, observed, alignedSince, lastStep;
    private String status = "Paused";

    public HiveAim(HardwareMap hw) {
        this(hw, false);
    }

    /** A dry run permits testing calibrated tracking while permanently inhibiting ready(). */
    public HiveAim(HardwareMap hw, boolean dryRun) {
        this.dryRun = dryRun;
        turret = new Turret(hw);
        camera = new HiveCamera(hw);
    }

    /** Call only after START and while aiming is requested. */
    public void update(boolean redAlliance) {
        long now = System.nanoTime();
        if (!active || red != redAlliance) {
            pause();
            active = true;
            red = redAlliance;
            earliest = lastStep = now;
        }
        if (!camera.streaming()) {
            lose(camera.status());
            return;
        }
        if ((!dryRun && !AimConfig.FIELD_CHECK_PASSED) || !AimConfig.geometryValid() || !turret.available()) {
            lose("Calibrate N60, CELL heights, shot range and paired servos");
            return;
        }
        if (!turret.initialized()) turret.setBearing(0);
        List<AprilTagDetection> detections = camera.fresh();
        if (detections == null) {
            if (now - observed > AimConfig.MAX_FRAME_AGE_NS) lose("Waiting for fresh HIVE frame");
            return;
        }

        double seconds = Math.min(0.1, (now - lastStep) / 1e9);
        lastStep = now;
        HiveObservation observation = new HiveObservation();
        boolean hasFreshFrame = detections.isEmpty();
        for (AprilTagDetection d : detections) {
            if (d.frameAcquisitionNanoTime >= earliest && d.frameAcquisitionNanoTime <= now
                    && now - d.frameAcquisitionNanoTime <= AimConfig.MAX_FRAME_AGE_NS) hasFreshFrame = true;
            if (!(d instanceof AprilTagClusterDetection)) continue;
            AprilTagClusterDetection c = (AprilTagClusterDetection) d;
            AprilTagPoseFtc p = c.ftcPose;
            // Two of the four coplanar tags stabilize the pose estimate at oblique viewing angles.
            if (p == null || !(p.y > 0) || c.metadata == null || c.percentClusterFound < 50) continue;
            CellPose pose = new CellPose(p.x, p.y, p.z);
            observation.consider(red, c.metadata.shortName, pose.height, AimConfig.UP_HEIGHT_MIN,
                    AimConfig.UP_HEIGHT_MAX, pose.distance, pose.error, d.frameAcquisitionNanoTime,
                    now, earliest, AimConfig.MAX_FRAME_AGE_NS);
        }
        if (observation.cell < 0) {
            if (!hasFreshFrame || observation.ambiguous()) {
                lose(observation.ambiguous() ? "Conflicting CELL heights" : "Stale camera frame");
            } else {
                lose("Searching for alliance upward CELL");
                sweep(seconds);
            }
            return;
        }

        if (observation.cell != cell || observation.timestamp - observed > AimConfig.MAX_FRAME_AGE_NS) {
            alignedSince = 0;
            locked = false;
        }
        cell = observation.cell;
        observed = observation.timestamp;
        double error = observation.error;
        if (Math.abs(error) > AimConfig.AIM_TOLERANCE_DEG) {
            double maxStep = AimConfig.MAX_TURN_DEG_SEC * seconds;
            double requested = turret.commandDeg() + Math.max(-maxStep, Math.min(maxStep, error * 0.5));
            turret.setBearing(requested);
            alignedSince = 0;
            locked = false;
            if (requested < AimConfig.LEFT_LIMIT_DEG) status = "Turn chassis left";
            else if (requested > AimConfig.RIGHT_LIMIT_DEG) status = "Turn chassis right";
            else status = String.format(Locale.US, "Tracking CELL %d; error %+.1f deg", cell, error);
        } else if (observation.distance < AimConfig.MIN_DISTANCE || observation.distance > AimConfig.MAX_DISTANCE) {
            alignedSince = 0;
            locked = false;
            status = String.format(Locale.US, "Outside tested range: %.1f in", observation.distance);
        } else {
            if (alignedSince == 0) alignedSince = observed;
            locked = observed - alignedSince >= AimConfig.SETTLE_NS;
            status = locked ? "HIVE aligned" : "Settling on upward CELL";
        }
    }

    private void sweep(double seconds) {
        double angle = turret.commandDeg();
        if (angle >= AimConfig.RIGHT_LIMIT_DEG) sweepRight = false;
        if (angle <= AimConfig.LEFT_LIMIT_DEG) sweepRight = true;
        turret.setBearing(angle + (sweepRight ? 1 : -1) * AimConfig.MAX_TURN_DEG_SEC * 0.5 * seconds);
    }

    private void lose(String reason) {
        cell = -1;
        alignedSince = observed = 0;
        locked = false;
        status = reason;
    }

    public boolean ready() {
        return !dryRun && locked && camera.streaming() && System.nanoTime() - observed <= AimConfig.MAX_FRAME_AGE_NS;
    }

    public int cell() { return cell; }
    public String status() { return status; }

    public void pause() {
        active = false;
        lose("Paused");
    }

    @Override public void close() {
        pause();
        camera.close();
    }
}
