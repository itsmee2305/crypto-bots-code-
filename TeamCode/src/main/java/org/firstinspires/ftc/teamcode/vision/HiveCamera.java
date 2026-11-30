package org.firstinspires.ftc.teamcode.vision;

import android.util.Size;
import com.qualcomm.robotcore.hardware.HardwareMap;
import java.util.List;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.AimConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

/** SDK v12 BIOBUZZ cluster poses describe the CELL opening, even with partial tag visibility. */
public final class HiveCamera implements AutoCloseable {
    private VisionPortal portal;
    private AprilTagProcessor processor;
    private String failure = "Camera unavailable";

    public HiveCamera(HardwareMap hardware) {
        try {
            WebcamName webcam = hardware.tryGet(WebcamName.class, RobotConfig.WEBCAM);
            if (webcam == null) return;
            AprilTagProcessor.Builder builder = new AprilTagProcessor.Builder()
                    .setTagLibrary(AprilTagGameDatabase.getBioBuzzTagLibrary())
                    .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES);
            if (AimConfig.lensValid()) {
                builder.setLensIntrinsics(AimConfig.FX, AimConfig.FY, AimConfig.CX, AimConfig.CY);
            }
            processor = builder.build();
            portal = new VisionPortal.Builder().setCamera(webcam)
                    .setCameraResolution(new Size(AimConfig.WIDTH, AimConfig.HEIGHT))
                    .addProcessor(processor).build();
        } catch (RuntimeException e) {
            failure = "Camera init: " + e.getClass().getSimpleName();
        }
    }

    public boolean streaming() {
        return portal != null && portal.getCameraState() == VisionPortal.CameraState.STREAMING;
    }

    public String status() { return portal == null ? failure : portal.getCameraState().toString(); }

    public List<AprilTagDetection> fresh() { return streaming() ? processor.getFreshDetections() : null; }

    @Override public void close() {
        if (portal != null) portal.close();
        portal = null;
    }
}
