package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.DriveConfig;
import org.firstinspires.ftc.teamcode.config.RobotConfig;

/** Robot-relative commands and signed encoder deltas share a common wheel convention. */
public final class Drivetrain {
    private final DcMotorEx[] wheels = new DcMotorEx[4];
    private final double[] powers = new double[4];
    private final int[] last = new int[4];
    private final int[] signs = { DriveConfig.FRONT_LEFT_SIGN, DriveConfig.FRONT_RIGHT_SIGN,
            DriveConfig.BACK_LEFT_SIGN, DriveConfig.BACK_RIGHT_SIGN };
    private final boolean configured;

    public Drivetrain(HardwareMap map) {
        String[] names = {RobotConfig.FRONT_LEFT, RobotConfig.FRONT_RIGHT,
                RobotConfig.BACK_LEFT, RobotConfig.BACK_RIGHT};
        boolean valid = true;
        for (int i = 0; i < wheels.length; i++) {
            wheels[i] = map.get(DcMotorEx.class, names[i]);
            wheels[i].setPower(0);
            valid &= Math.abs(signs[i]) == 1;
            wheels[i].setDirection(signs[i] < 0 ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
            wheels[i].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            wheels[i].setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
        configured = valid;
        baselineEncoders();
    }

    public boolean configured() { return configured; }

    public void drive(double forward, double right, double clockwise) {
        drive(forward, right, clockwise, 1);
    }

    public void drive(double forward, double right, double clockwise, double limit) {
        if (!configured || !Double.isFinite(forward + right + clockwise) || !(limit >= 0 && limit <= 1)) {
            stop();
            return;
        }
        MecanumKinematics.mix(forward, right, clockwise, powers);
        for (int i = 0; i < wheels.length; i++) wheels[i].setPower(limit * powers[i]);
    }

    public void stop() {
        for (DcMotorEx wheel : wheels) wheel.setPower(0);
    }

    public void baselineEncoders() {
        for (int i = 0; i < wheels.length; i++) last[i] = wheels[i].getCurrentPosition();
    }

    public void readDeltaTicks(int[] delta) {
        for (int i = 0; i < wheels.length; i++) {
            int now = wheels[i].getCurrentPosition();
            delta[i] = now - last[i];
            last[i] = now;
        }
    }
}
