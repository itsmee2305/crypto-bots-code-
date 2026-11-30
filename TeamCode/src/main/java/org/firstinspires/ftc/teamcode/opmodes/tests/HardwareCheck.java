package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

@TeleOp(name = "Crypto Bots - Hardware Check", group = "Tests")
public final class HardwareCheck extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        telemetry.setAutoClear(false);
        check(DcMotorEx.class, RobotConfig.FRONT_LEFT);
        check(DcMotorEx.class, RobotConfig.FRONT_RIGHT);
        check(DcMotorEx.class, RobotConfig.BACK_LEFT);
        check(DcMotorEx.class, RobotConfig.BACK_RIGHT);
        check(DcMotorEx.class, RobotConfig.INTAKE_TRANSFER);
        check(DcMotorEx.class, RobotConfig.FLYWHEEL);
        check(Servo.class, RobotConfig.TURRET_LEFT);
        check(Servo.class, RobotConfig.TURRET_RIGHT);
        check(Servo.class, RobotConfig.RAMP);
        check(Servo.class, RobotConfig.BLOCKER);
        check(WebcamName.class, RobotConfig.WEBCAM);
        telemetry.update();
        waitForStart();
    }

    private <T extends HardwareDevice> void check(Class<T> type, String name) {
        T device = hardwareMap.tryGet(type, name);
        telemetry.addData(name, device == null ? "Missing or wrong type" : "Configured");
    }
}
