package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;

/** Times the belt and blocker on an open discharge fixture before live scoring tests. */
@TeleOp(name = "Crypto Bots - Batch Feed Test", group = "Tests")
public final class BatchFeedTest extends OpMode {
    private static final double MAX_TRIAL_SECONDS = 5;
    private IntakeTransfer belts;
    private Transfer blocker;
    private int fractionPercent = 10;
    private boolean previousUp, previousDown, released, running;
    private long startTime;
    private double lastSeconds;

    @Override
    public void init() {
        belts = new IntakeTransfer(hardwareMap);
        blocker = new Transfer(hardwareMap);
        telemetry.addLine("Open the discharge path into a tray before loading POLLEN.");
        telemetry.addLine("This fixture operates only the shared belt motor and blocker.");
    }

    @Override
    public void loop() {
        boolean held = gamepad1.right_bumper;
        long now = System.nanoTime();
        if (!held) {
            released = true;
            if (gamepad1.dpad_up && !previousUp) fractionPercent = Math.min(100, fractionPercent + 5);
            if (gamepad1.dpad_down && !previousDown) fractionPercent = Math.max(5, fractionPercent - 5);
        }
        previousUp = gamepad1.dpad_up;
        previousDown = gamepad1.dpad_down;
        boolean calibrated = belts.calibrated() && blocker.calibrated();
        if (held && released && calibrated) {
            released = false;
            running = true;
            startTime = now;
        }
        if (running) {
            lastSeconds = (now - startTime) / 1e9;
            if (!held || lastSeconds >= MAX_TRIAL_SECONDS) running = false;
        }
        blocker.setOpen(running);
        belts.run(running ? fractionPercent / 100.0 : 0);
        telemetry.addData("Fixture", calibrated ? "Enabled" : "Commission COLLECT_POWER and both blocker endpoints");
        telemetry.addLine("D-pad up/down selects feed fraction. Hold RB; release when the last piece clears.");
        telemetry.addData("Feed fraction", "%.2f", fractionPercent / 100.0);
        telemetry.addData("Open time (s)", "%.2f", lastSeconds);
        telemetry.addData("Gate command", running ? "Open" : "Closed");
    }

    @Override
    public void stop() {
        if (belts != null) belts.stop();
        if (blocker != null) blocker.setOpen(false);
    }
}
