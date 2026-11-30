package org.firstinspires.ftc.teamcode.subsystems;

/** Wheel order throughout TeamCode is front-left, front-right, back-left, back-right. */
public final class MecanumKinematics {
    private MecanumKinematics() {}

    public static void mix(double forward, double right, double clockwise, double[] powers) {
        double scale = Math.max(1, Math.abs(forward) + Math.abs(right) + Math.abs(clockwise));
        powers[0] = (forward + right + clockwise) / scale;
        powers[1] = (forward - right - clockwise) / scale;
        powers[2] = (forward - right + clockwise) / scale;
        powers[3] = (forward + right - clockwise) / scale;
    }

    public static double forwardTicks(double fl, double fr, double bl, double br) {
        return (fl + fr + bl + br) / 4;
    }

    public static double rightTicks(double fl, double fr, double bl, double br) {
        return (fl - fr - bl + br) / 4;
    }

    public static double clockwiseTicks(double fl, double fr, double bl, double br) {
        return (fl - fr + bl - br) / 4;
    }
}
