package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Commission the four drive wheels without requiring any scoring hardware. */
@TeleOp(name = "Crypto Bots - Mecanum Drive Test", group = "Tests")
public final class MecanumDriveTest extends OpMode {
    private static final double TEST_POWER = 0.20;
    private static final String[] NAMES = {
        RobotConfig.FRONT_LEFT, RobotConfig.FRONT_RIGHT,
        RobotConfig.BACK_LEFT, RobotConfig.BACK_RIGHT
    };
    private final DcMotorEx[] motors = new DcMotorEx[NAMES.length];
    private final int[] startingTicks = new int[NAMES.length];
    private final int[] signs = {1, 1, 1, 1};
    private int selected;
    private boolean mixed;
    private boolean enabledAfterRelease;
    private boolean previousRight, previousLeft, previousX, previousY;

    @Override
    public void init() {
        for (int i = 0; i < motors.length; i++) {
            motors[i] = hardwareMap.get(DcMotorEx.class, NAMES[i]);
            motors[i].setPower(0);
            motors[i].setDirection(DcMotorSimple.Direction.FORWARD);
            motors[i].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            startingTicks[i] = motors[i].getCurrentPosition();
        }
        telemetry.addLine("Raise wheels for initial check. Release RB before testing.");
    }

    @Override
    public void loop() {
        boolean held = gamepad1.right_bumper;
        if (!held) {
            enabledAfterRelease = true;
            if (gamepad1.y && !previousY) mixed = !mixed;
            if (!mixed) {
                if (gamepad1.dpad_right && !previousRight) selected = (selected + 1) % motors.length;
                if (gamepad1.dpad_left && !previousLeft) selected = (selected + motors.length - 1) % motors.length;
                if (gamepad1.x && !previousX) signs[selected] *= -1;
            }
        }
        previousRight = gamepad1.dpad_right;
        previousLeft = gamepad1.dpad_left;
        previousX = gamepad1.x;
        previousY = gamepad1.y;

        double forward = deadband(-gamepad1.left_stick_y);
        double strafe = deadband(gamepad1.left_stick_x);
        double turn = deadband(gamepad1.right_stick_x);
        double[] powers = {
            forward + strafe + turn, forward - strafe - turn,
            forward - strafe + turn, forward + strafe - turn
        };
        double scale = Math.max(1, Math.abs(forward) + Math.abs(strafe) + Math.abs(turn));
        telemetry.addData("Mode", mixed ? "Mecanum" : "Single wheel");
        telemetry.addLine("Release RB to stop. Y changes mode while stopped.");
        telemetry.addLine(mixed ? "Hold RB: left stick drive/strafe, right stick turn"
                : "D-pad L/R selects; X flips sign; hold RB + left stick Y to test");
        for (int i = 0; i < motors.length; i++) {
            double request = mixed ? powers[i] / scale : (i == selected ? forward : 0);
            double power = held && enabledAfterRelease ? TEST_POWER * signs[i] * request : 0;
            motors[i].setPower(power);
            telemetry.addData(NAMES[i], "%s sign %+d  power %+.2f  ticks %+d",
                    !mixed && i == selected ? ">" : "", signs[i], power,
                    motors[i].getCurrentPosition() - startingTicks[i]);
        }
    }

    private static double deadband(double input) {
        return Math.abs(input) < 0.06 ? 0 : input;
    }

    @Override
    public void stop() {
        for (DcMotorEx motor : motors) {
            if (motor != null) motor.setPower(0);
        }
    }
}
