package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.config.MechanismConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

public final class Ramp {
    private final Servo servo;

    public Ramp(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, RobotConfig.RAMP);
        servo.setDirection(Servo.Direction.FORWARD);
    }

    public boolean calibrated() {
        return MechanismConfig.validEndpoints(MechanismConfig.RAMP_STOWED, MechanismConfig.RAMP_DEPLOYED);
    }

    public void setDeployed(boolean deployed) {
        if (calibrated()) {
            servo.setPosition(deployed ? MechanismConfig.RAMP_DEPLOYED : MechanismConfig.RAMP_STOWED);
        }
    }
}
