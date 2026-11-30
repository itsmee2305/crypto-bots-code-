package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Run singly with the other pinion disengaged. */
@TeleOp(name = "Crypto Bots - Turret Right Endpoint", group = "Tests")
public final class TurretRightEndpointTest extends ServoEndpointTest {
    @Override protected String hardwareName() { return RobotConfig.TURRET_RIGHT; }
    @Override protected String endpointNames() { return "AimConfig.RIGHT_SERVO_AT_LEFT / CENTER / RIGHT"; }
}
