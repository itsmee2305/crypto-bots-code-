package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Independent raw-power and encoder-speed checks. This test has no feed control. */
@TeleOp(name = "Crypto Bots - Flywheel Test", group = "Tests")
public final class FlywheelTest extends OpMode {
    private DcMotorEx motor;
    private boolean velocityMode, previousY, previousUp, previousDown, released;
    private int percent;
    private int targetTps;

    @Override
    public void init() {
        motor = hardwareMap.get(DcMotorEx.class, RobotConfig.FLYWHEEL);
        motor.setPower(0);
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        telemetry.addLine("Test with the feed path empty. Release RB before first spin.");
    }

    @Override
    public void loop() {
        if (!gamepad1.right_bumper) {
            released = true;
            motor.setPower(0);
            if (gamepad1.y && !previousY) {
                velocityMode = !velocityMode;
                motor.setMode(velocityMode ? DcMotor.RunMode.RUN_USING_ENCODER
                        : DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            }
            int steps = 0;
            if (gamepad1.dpad_up && !previousUp) steps++;
            if (gamepad1.dpad_down && !previousDown) steps--;
            if (velocityMode) {
                targetTps += 25 * steps;
            } else {
                percent = Math.min(100, Math.max(-100, percent + 5 * steps));
            }
        } else if (released && velocityMode) {
            motor.setVelocity(targetTps);
        } else if (released) {
            motor.setPower(percent / 100.0);
        }
        previousY = gamepad1.y;
        previousUp = gamepad1.dpad_up;
        previousDown = gamepad1.dpad_down;
        telemetry.addLine("Release RB to stop; Y changes mode; D-pad up/down adjusts signed request.");
        telemetry.addData("Command", velocityMode ? targetTps + " ticks/s" : percent + "% power");
        telemetry.addData("Actual motor ticks/s", "%.1f", motor.getVelocity());
        telemetry.addData("Encoder ticks", motor.getCurrentPosition());
        telemetry.addLine("Only use speed mode after verifying raw rotation and encoder sign.");
    }

    @Override public void stop() {
        if (motor != null) motor.setPower(0);
    }
}
