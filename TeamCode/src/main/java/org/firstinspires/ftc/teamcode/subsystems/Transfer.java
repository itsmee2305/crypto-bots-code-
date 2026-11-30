package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.config.MechanismConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** The batch blocker holds POLLEN while the intake and transfer belts collect together. */
public final class Transfer {
    private final Servo blocker;

    public Transfer(HardwareMap hardwareMap) {
        blocker = hardwareMap.get(Servo.class, RobotConfig.BLOCKER);
        blocker.setDirection(Servo.Direction.FORWARD);
    }

    public boolean calibrated() {
        return MechanismConfig.validEndpoints(MechanismConfig.BLOCKER_CLOSED, MechanismConfig.BLOCKER_OPEN);
    }

    public void setOpen(boolean open) {
        if (calibrated()) {
            blocker.setPosition(open ? MechanismConfig.BLOCKER_OPEN : MechanismConfig.BLOCKER_CLOSED);
        }
    }
}
