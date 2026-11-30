package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import java.util.List;
import java.util.Locale;
import org.firstinspires.ftc.teamcode.vision.HiveCamera;
import org.firstinspires.ftc.teamcode.vision.CellPose;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@TeleOp(name = "Crypto Bots - HIVE Camera Test", group = "Tests")
public final class HiveCameraTest extends LinearOpMode {
    @Override public void runOpMode() {
        try (HiveCamera camera = new HiveCamera(hardwareMap)) {
            String frame = "Waiting for BIOBUZZ tags";
            long received = 0;
            while (!isStopRequested()) {
                List<AprilTagDetection> latest = camera.fresh();
                if (latest != null) {
                    StringBuilder rows = new StringBuilder();
                    for (AprilTagDetection d : latest) {
                        if (!(d instanceof AprilTagClusterDetection)) continue;
                        AprilTagClusterDetection c = (AprilTagClusterDetection) d;
                        if (c.metadata == null || c.ftcPose == null) continue;
                        CellPose pose = new CellPose(c.ftcPose.x, c.ftcPose.y, c.ftcPose.z);
                        rows.append(String.format(Locale.US,
                                "%s (%d%%) x/y/z %.1f / %.1f / %.1f in; height %.1f, range %.1f in, error %+.1f deg\n",
                                c.metadata.shortName, c.percentClusterFound, c.ftcPose.x, c.ftcPose.y, c.ftcPose.z,
                                pose.height, pose.distance, pose.error));
                    }
                    frame = rows.length() == 0 ? "No CELL cluster" : rows.toString();
                    received = System.nanoTime();
                }
                telemetry.addData("Webcam", camera.status());
                telemetry.addLine(frame);
                if (received != 0) telemetry.addData("Last result", "%.0f ms ago", (System.nanoTime() - received) / 1e6);
                telemetry.update();
                sleep(40);
            }
        }
    }
}
