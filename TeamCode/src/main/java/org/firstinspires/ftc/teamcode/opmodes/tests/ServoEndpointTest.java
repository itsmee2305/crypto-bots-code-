package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Servo;

/** Independent positioning fixture: operator chooses the first position before enabling motion. */
abstract class ServoEndpointTest extends OpMode {
    private Servo servo;
    private double selected = 0.50;
    private double commanded = Double.NaN;
    private boolean previousLeft, previousRight, previousA, armed;

    protected abstract String hardwareName();
    protected abstract String endpointNames();

    @Override
    public void init() {
        servo = hardwareMap.get(Servo.class, hardwareName());
        servo.setDirection(Servo.Direction.FORWARD);
        telemetry.addLine("Start unlinked for first motion. Select a position before commanding it.");
    }

    @Override
    public void loop() {
        double step = gamepad1.left_bumper ? 0.05 : 0.01;
        if (gamepad1.dpad_left && !previousLeft) selected = Math.max(0.0, selected - step);
        if (gamepad1.dpad_right && !previousRight) selected = Math.min(1.0, selected + step);
        if (!gamepad1.a) armed = true;
        if (armed && gamepad1.right_bumper && gamepad1.a && !previousA) {
            servo.setPosition(selected);
            commanded = selected;
        }
        previousLeft = gamepad1.dpad_left;
        previousRight = gamepad1.dpad_right;
        previousA = gamepad1.a;

        telemetry.addData("Device", hardwareName());
        telemetry.addData("Selected", "%.2f", selected);
        telemetry.addData("Last commanded", Double.isNaN(commanded) ? "none" : Double.toString(commanded));
        telemetry.addLine("D-pad L/R selects. Hold LB for coarse steps; hold RB and tap A to apply.");
        telemetry.addData("Record calibration", endpointNames());
    }
}
