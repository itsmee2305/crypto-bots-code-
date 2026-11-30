package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import org.firstinspires.ftc.teamcode.config.AutoRoutes.Point;
import org.firstinspires.ftc.teamcode.subsystems.MecanumKinematics;

/** Short, constant-field-heading segments using the four calibrated drive encoders. */
public final class RouteFollower {
    public double x, y, heading;
    private final double initialHeading, forwardScale, rightScale, turnScale;

    public RouteFollower(Point start, double initialRadians, double forwardScale,
                         double rightScale, double turnScale) {
        x = start.x;
        y = start.y;
        initialHeading = heading = initialRadians;
        this.forwardScale = forwardScale;
        this.rightScale = rightScale;
        this.turnScale = turnScale;
    }

    public void update(int[] ticks) {
        double fl = ticks[0], fr = ticks[1], bl = ticks[2], br = ticks[3];
        double forward = MecanumKinematics.forwardTicks(fl, fr, bl, br) / forwardScale;
        double right = MecanumKinematics.rightTicks(fl, fr, bl, br) / rightScale;
        double yaw = MecanumKinematics.clockwiseTicks(fl, fr, bl, br) / turnScale;
        double midHeading = heading + yaw / 2;
        x += forward * Math.sin(midHeading) + right * Math.cos(midHeading);
        y += forward * Math.cos(midHeading) - right * Math.sin(midHeading);
        heading += yaw;
    }

    public double headingError() {
        return Math.atan2(Math.sin(initialHeading - heading), Math.cos(initialHeading - heading));
    }

    public Point position() { return new Point(x, y); }

    /** Encoder tracking uses proportional slowdown and a low testable speed cap. */
    public void commands(Point target, double[] out) {
        double dx = target.x - x, dy = target.y - y;
        double gain = Math.min(0.08, 0.32 / Math.max(0.01, Math.hypot(dx, dy)));
        out[0] = (dy * Math.cos(heading) + dx * Math.sin(heading)) * gain;
        out[1] = (dx * Math.cos(heading) - dy * Math.sin(heading)) * gain;
        out[2] = Math.max(-0.12, Math.min(0.12, 0.8 * headingError()));
    }
}
