package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.MechanismConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

public final class Flywheel {
    private final DcMotorEx motor;
    private final VelocityWindow window = new VelocityWindow();
    private boolean running;

    public Flywheel(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConfig.FLYWHEEL);
        motor.setPower(0);
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    public boolean calibrated() {
        double target = Math.abs(MechanismConfig.FLYWHEEL_TARGET_TPS);
        double tolerance = MechanismConfig.FLYWHEEL_TOLERANCE_TPS;
        return Double.isFinite(target) && tolerance > 0 && tolerance < target
                && Double.isFinite(MechanismConfig.FLYWHEEL_STABLE_SECONDS)
                && MechanismConfig.FLYWHEEL_STABLE_SECONDS > 0;
    }

    /** Call each control loop, including during a batch so speed dips revoke readiness. */
    public void setSpinning(boolean requested) {
        if (!requested || !calibrated()) {
            stop();
            return;
        }
        if (!running) {
            motor.setVelocity(MechanismConfig.FLYWHEEL_TARGET_TPS);
            running = true;
        }
        window.sample(System.nanoTime(), velocity(), MechanismConfig.FLYWHEEL_TARGET_TPS,
                MechanismConfig.FLYWHEEL_TOLERANCE_TPS);
    }

    public boolean ready() {
        return running && window.stable(System.nanoTime(), MechanismConfig.FLYWHEEL_STABLE_SECONDS);
    }

    public double velocity() {
        return motor.getVelocity();
    }

    public void stop() {
        motor.setPower(0);
        running = false;
        window.reset();
    }
}
