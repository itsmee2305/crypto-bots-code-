package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

@TeleOp(name = "Crypto Bots - Transfer Blocker Test", group = "Tests")
public final class TransferTest extends ServoEndpointTest {
    @Override protected String hardwareName() { return RobotConfig.BLOCKER; }
    @Override protected String endpointNames() { return "BLOCKER_CLOSED and BLOCKER_OPEN"; }
}
