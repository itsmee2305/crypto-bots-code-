package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

@TeleOp(name = "Crypto Bots - Ramp Test", group = "Tests")
public final class RampTest extends ServoEndpointTest {
    @Override protected String hardwareName() { return RobotConfig.RAMP; }
    @Override protected String endpointNames() { return "RAMP_STOWED and RAMP_DEPLOYED"; }
}
