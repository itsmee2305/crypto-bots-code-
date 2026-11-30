package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.MecanumKinematics;

/** Measure effective wheel encoder slopes in the same convention Autonomous uses. */
@TeleOp(name = "Crypto Bots - Drive Calibration", group = "Tests")
public final class DriveCalibrationTest extends OpMode {
    private enum Axis { FORWARD, RIGHT, CLOCKWISE }
    private Axis axis = Axis.FORWARD;
    private Drivetrain drive;
    private final int[] delta = new int[4];
    private final long[] total = new long[4];
    private boolean released, previousX, previousY;

    @Override public void init() {
        drive = new Drivetrain(hardwareMap);
        telemetry.addLine("Measure one straight move or clockwise turn at a time.");
        telemetry.addData("Wheel signs", drive.configured() ? "Set" : "Enter wheel test signs in DriveConfig");
    }

    @Override public void start() { drive.baselineEncoders(); }

    @Override public void loop() {
        drive.readDeltaTicks(delta);
        for (int i = 0; i < total.length; i++) total[i] += delta[i];
        boolean held = gamepad1.right_bumper;
        if (!held) {
            released = true;
            if (gamepad1.y && !previousY) axis = Axis.values()[(axis.ordinal()+1)%Axis.values().length];
            if (gamepad1.x && !previousX) {
                java.util.Arrays.fill(total, 0);
                drive.baselineEncoders();
            }
        }
        previousX = gamepad1.x;
        previousY = gamepad1.y;
        double stick = -gamepad1.left_stick_y;
        double power = held && released && Math.abs(stick) > 0.08 ? 0.20 * stick : 0;
        drive.drive(axis == Axis.FORWARD ? power : 0, axis == Axis.RIGHT ? power : 0,
                axis == Axis.CLOCKWISE ? power : 0);
        long fl = total[0], fr = total[1], bl = total[2], br = total[3];
        telemetry.addData("Wheel signs", drive.configured() ? "Set" : "Missing; motion disabled");
        telemetry.addData("Axis", axis);
        telemetry.addLine("Stopped: Y selects next axis, X zeros counts at a marked pose.");
        telemetry.addLine("Hold RB and push left stick up for positive motion. Release to stop.");
        telemetry.addData("Forward ticks", "%.1f", MecanumKinematics.forwardTicks(fl, fr, bl, br));
        telemetry.addData("Right ticks", "%.1f", MecanumKinematics.rightTicks(fl, fr, bl, br));
        telemetry.addData("Clockwise ticks", "%.1f", MecanumKinematics.clockwiseTicks(fl, fr, bl, br));
        telemetry.addLine("Divide by measured inches (translation) or radians (turn).");
    }

    @Override public void stop() { if (drive != null) drive.stop(); }
}
