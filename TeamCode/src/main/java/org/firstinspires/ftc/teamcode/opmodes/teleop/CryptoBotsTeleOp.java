package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.ScoringSystem;

@TeleOp(name = "Crypto Bots - Match TeleOp", group = "Crypto Bots")
public final class CryptoBotsTeleOp extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        Drivetrain drive = new Drivetrain(hardwareMap);
        // Open the USB stream during INIT. Mechanism constructors issue no servo positions.
        ScoringSystem scoring = new ScoringSystem(hardwareMap, false);
        try {
            runMatch(drive, scoring);
        } finally {
            drive.stop();
            scoring.stop();
        }
    }

    private void runMatch(Drivetrain drive, ScoringSystem scoring) throws InterruptedException {
        Boolean red = null;
        while (opModeInInit()) {
            if (gamepad1.dpad_left) red = true;
            if (gamepad1.dpad_right) red = false;
            telemetry.addData("D-pad left: RED / right: BLUE", red == null ? "Choose alliance" : red ? "RED" : "BLUE");
            telemetry.addData("Drive", drive.configured() ? "Configured" : "Set tested motor signs in DriveConfig");
            telemetry.update();
            sleep(20);
        }
        if (isStopRequested()) return;

        // An unselected alliance allows driving and collection, with assisted scoring inhibited.
        scoring.selectAlliance(Boolean.TRUE.equals(red));
        boolean lastRamp = gamepad1.a;
        boolean lastTrigger = gamepad1.right_trigger > 0.5;
        boolean rampDown = false;
        boolean batchRequested = false;
        while (opModeIsActive()) {
            boolean trigger = gamepad1.right_trigger > 0.5;
            boolean aimHeld = gamepad1.left_trigger > 0.5 && red != null;
            if (gamepad1.a && !lastRamp) rampDown = !rampDown;
            if (trigger && !lastTrigger && scoring.ready()) batchRequested = true;
            if (!aimHeld || rampDown) batchRequested = false;
            lastTrigger = trigger;
            lastRamp = gamepad1.a;

            double speed = gamepad1.left_stick_button ? 0.35 : 1;
            drive.drive(axis(-gamepad1.left_stick_y), axis(gamepad1.left_stick_x),
                    axis(gamepad1.right_stick_x), speed);
            double intake = (gamepad1.right_bumper ? 1 : 0) - (gamepad1.left_bumper ? 1 : 0);
            scoring.update(aimHeld, batchRequested, intake, rampDown);
            if (!scoring.feeding()) batchRequested = false;

            telemetry.addData("Alliance", red == null ? "Unselected - aim disabled" : red ? "RED" : "BLUE");
            telemetry.addData("Drive", drive.configured() ? "Robot-relative" : "Uncalibrated");
            telemetry.addData("Ramp request", rampDown ? "Deploy" : "Stow");
            telemetry.addData("HIVE", scoring.status());
            telemetry.update();
            idle();
        }
    }

    private static double axis(double input) {
        return Math.abs(input) < 0.06 ? 0 : input;
    }
}
