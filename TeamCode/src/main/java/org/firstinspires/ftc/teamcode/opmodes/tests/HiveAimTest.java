package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.vision.HiveAim;

/** Dry run with only the webcam and turret; release RB to stop issuing servo commands. */
@TeleOp(name = "Crypto Bots - HIVE Aim Dry Run", group = "Tests")
public final class HiveAimTest extends LinearOpMode {
    @Override public void runOpMode() {
        try (HiveAim aim = new HiveAim(hardwareMap, true)) {
            boolean red = true;
            while (opModeInInit()) {
                if (gamepad1.dpad_left) red = true;
                if (gamepad1.dpad_right) red = false;
                telemetry.addData("Alliance - d-pad left/red, right/blue", red ? "Red" : "Blue");
                telemetry.addLine("After START, hold RB to track. Flywheel and blocker stay idle.");
                telemetry.update();
                sleep(20);
            }
            boolean released = false;
            while (opModeIsActive()) {
                if (!gamepad1.right_bumper) released = true;
                if (released && gamepad1.right_bumper) aim.update(red);
                else aim.pause();
                telemetry.addData("Tracker", aim.status());
                telemetry.addData("CELL (0 audience, 1 scoring)", aim.cell());
                telemetry.update();
                sleep(20);
            }
        }
    }
}
