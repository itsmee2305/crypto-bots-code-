package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.config.AimConfig;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@TeleOp(name = "Crypto Bots - Turret Test", group = "Tests")
public final class TurretTest extends LinearOpMode {
    @Override public void runOpMode() {
        Turret turret = new Turret(hardwareMap);
        telemetry.addLine("After START: hold RB and use right stick X to jog. Release RB to hold.");
        telemetry.addData("Paired endpoints and names valid", turret.available());
        telemetry.update();
        waitForStart();
        boolean released = false;
        long last = System.nanoTime();
        while (opModeIsActive()) {
            long now = System.nanoTime();
            double dt = Math.min(0.1, (now - last) / 1e9);
            last = now;
            if (!gamepad1.right_bumper) released = true;
            if (released && gamepad1.right_bumper && Math.abs(gamepad1.right_stick_x) > 0.08) {
                turret.setBearing(turret.commandDeg() + gamepad1.right_stick_x * AimConfig.MAX_TURN_DEG_SEC * dt);
            }
            telemetry.addData("Available", turret.available());
            telemetry.addData("Commanded degrees (+right)", turret.commandDeg());
            telemetry.update();
            sleep(20);
        }
    }
}
