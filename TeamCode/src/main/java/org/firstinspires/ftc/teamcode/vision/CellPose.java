package org.firstinspires.ftc.teamcode.vision;

import org.firstinspires.ftc.teamcode.config.AimConfig;

/** Converts SDK cluster center (right, forward, up) into the rotating shooter's frame. */
public final class CellPose {
    public final double height, distance, error;

    public CellPose(double x, double y, double z) {
        double pitch = Math.toRadians(AimConfig.CAMERA_PITCH_DEG);
        double yaw = Math.toRadians(AimConfig.CAMERA_YAW_RIGHT_DEG);
        double levelForward = y * Math.cos(pitch) - z * Math.sin(pitch);
        height = AimConfig.CAMERA_HEIGHT + y * Math.sin(pitch) + z * Math.cos(pitch);
        double right = AimConfig.CAMERA_RIGHT + x * Math.cos(yaw) + levelForward * Math.sin(yaw);
        double forward = AimConfig.CAMERA_FORWARD - x * Math.sin(yaw) + levelForward * Math.cos(yaw);
        distance = Math.hypot(right, forward);
        error = Math.toDegrees(Math.atan2(right, forward)) - AimConfig.SHOT_TRIM_RIGHT_DEG;
    }
}
