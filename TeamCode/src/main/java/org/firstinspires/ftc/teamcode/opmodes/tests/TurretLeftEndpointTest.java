package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Run singly with the other pinion disengaged. */
@TeleOp(name = "Crypto Bots - Turret Left Endpoint", group = "Tests")
public final class TurretLeftEndpointTest extends ServoEndpointTest {
    @Override protected String hardwareName() { return RobotConfig.TURRET_LEFT; }
    @Override protected String endpointNames() { return "AimConfig.LEFT_SERVO_AT_LEFT / CENTER / RIGHT"; }
}
