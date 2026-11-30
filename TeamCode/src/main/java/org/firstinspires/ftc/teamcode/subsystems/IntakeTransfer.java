package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.MechanismConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

public final class IntakeTransfer {
    private final DcMotorEx motor;

    public IntakeTransfer(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConfig.INTAKE_TRANSFER);
        motor.setPower(0);
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public boolean calibrated() {
        double power = Math.abs(MechanismConfig.COLLECT_POWER);
        return power > 0 && power <= 1;
    }

    /** Positive requests collect, negative requests clear a jam. */
    public void run(double signedFraction) {
        if (!calibrated() || !Double.isFinite(signedFraction)) {
            stop();
            return;
        }
        motor.setPower(Math.max(-1, Math.min(1, signedFraction)) * MechanismConfig.COLLECT_POWER);
    }

    public void stop() {
        motor.setPower(0);
    }
}
