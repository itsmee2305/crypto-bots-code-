package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.config.AimConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Paired positional servos on one ring. Bearing is a command, not measured feedback. */
public final class Turret {
    private final Servo left, right;
    private double command;
    private boolean initialized;

    public Turret(HardwareMap hw) {
        left = hw.tryGet(Servo.class, RobotConfig.TURRET_LEFT);
        right = hw.tryGet(Servo.class, RobotConfig.TURRET_RIGHT);
    }

    public boolean available() { return left != null && right != null && AimConfig.turretValid(); }
    public double commandDeg() { return command; }
    public boolean initialized() { return initialized; }

    public void setBearing(double degrees) {
        if (!available() || !Double.isFinite(degrees)) return;
        command = Math.max(AimConfig.LEFT_LIMIT_DEG, Math.min(AimConfig.RIGHT_LIMIT_DEG, degrees));
        left.setPosition(position(AimConfig.LEFT_SERVO_AT_LEFT, AimConfig.LEFT_SERVO_AT_CENTER,
                AimConfig.LEFT_SERVO_AT_RIGHT));
        right.setPosition(position(AimConfig.RIGHT_SERVO_AT_LEFT, AimConfig.RIGHT_SERVO_AT_CENTER,
                AimConfig.RIGHT_SERVO_AT_RIGHT));
        initialized = true;
    }

    private double position(double atLeft, double center, double atRight) {
        if (command < 0) return center + (atLeft - center) * command / AimConfig.LEFT_LIMIT_DEG;
        return center + (atRight - center) * command / AimConfig.RIGHT_LIMIT_DEG;
    }
}
