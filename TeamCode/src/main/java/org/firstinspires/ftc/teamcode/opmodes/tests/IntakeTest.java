package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Measures raw direction and working power of the common intake/transfer motor. */
@TeleOp(name = "Crypto Bots - Intake Belt Test", group = "Tests")
public final class IntakeTest extends OpMode {
    private DcMotorEx motor;
    private boolean released;
    private boolean previousUp, previousDown;
    private int limitPercent = 10;

    @Override
    public void init() {
        motor = hardwareMap.get(DcMotorEx.class, RobotConfig.INTAKE_TRANSFER);
        motor.setPower(0);
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        telemetry.addLine("Hold RB and move left stick Y to run both belts.");
    }

    @Override
    public void loop() {
        if (!gamepad1.right_bumper) {
            released = true;
            if (gamepad1.dpad_up && !previousUp) limitPercent = Math.min(100, limitPercent + 5);
            if (gamepad1.dpad_down && !previousDown) limitPercent = Math.max(5, limitPercent - 5);
        }
        previousUp = gamepad1.dpad_up;
        previousDown = gamepad1.dpad_down;
        double stick = -gamepad1.left_stick_y;
        double power = released && gamepad1.right_bumper && Math.abs(stick) > 0.06
                ? stick * limitPercent / 100.0 : 0.0;
        motor.setPower(power);
        telemetry.addData("Raw signed power", "%.2f", power);
        telemetry.addData("Power limit", "%d%%", limitPercent);
        telemetry.addLine("D-pad up/down adjusts limit while stopped. RB + left Y runs belts.");
        telemetry.addLine("Record the signed power that reliably collects as COLLECT_POWER.");
    }

    @Override public void stop() {
        if (motor != null) motor.setPower(0);
    }
}
