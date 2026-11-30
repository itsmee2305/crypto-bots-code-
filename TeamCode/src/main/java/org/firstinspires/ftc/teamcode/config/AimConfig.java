package org.firstinspires.ftc.teamcode.config;

/** Team measurements go here after bench and field calibration. Distances are inches. */
public final class AimConfig {
    private AimConfig() {}

    public static final int WIDTH = 640, HEIGHT = 480;
    // N60 lens intrinsics at this exact resolution and zoom.
    public static final double FX = Double.NaN, FY = Double.NaN, CX = Double.NaN, CY = Double.NaN;

    // Level camera roll mechanically. Positive pitch is up. Offsets are from the flywheel
    // exit in the rotating turret's frame when camera and shooter are facing forward.
    public static final double CAMERA_HEIGHT = Double.NaN, CAMERA_PITCH_DEG = Double.NaN;
    public static final double CAMERA_RIGHT = Double.NaN, CAMERA_FORWARD = Double.NaN;
    public static final double CAMERA_YAW_RIGHT_DEG = Double.NaN;
    public static final double SHOT_TRIM_RIGHT_DEG = Double.NaN;

    // Record the opening-center height with each CELL up, down and in transition.
    // Enter a narrow common window for both verified upward states only.
    public static final double UP_HEIGHT_MIN = Double.NaN, UP_HEIGHT_MAX = Double.NaN;
    // Horizontal distance from shooter exit across which the single wheel speed was tested.
    public static final double MIN_DISTANCE = Double.NaN, MAX_DISTANCE = Double.NaN;

    // Signed turret bearing is positive right. Fill from measurements on the actual ring.
    public static final double LEFT_LIMIT_DEG = Double.NaN, RIGHT_LIMIT_DEG = Double.NaN;
    // Each row describes the same three physical points on the turret.
    public static final double LEFT_SERVO_AT_LEFT = Double.NaN, LEFT_SERVO_AT_CENTER = Double.NaN,
            LEFT_SERVO_AT_RIGHT = Double.NaN;
    public static final double RIGHT_SERVO_AT_LEFT = Double.NaN, RIGHT_SERVO_AT_CENTER = Double.NaN,
            RIGHT_SERVO_AT_RIGHT = Double.NaN;

    // Initial controller settings. Verify error tolerance and delays during field calibration.
    public static final double AIM_TOLERANCE_DEG = 1.5, MAX_TURN_DEG_SEC = 30.0;
    public static final long MAX_FRAME_AGE_NS = 200_000_000L, SETTLE_NS = 180_000_000L;
    public static final boolean FIELD_CHECK_PASSED = false;

    public static boolean lensValid() {
        return Double.isFinite(FX) && FX > 0 && Double.isFinite(FY) && FY > 0
                && CX > 0 && CX < WIDTH && CY > 0 && CY < HEIGHT;
    }

    public static boolean geometryValid() {
        return lensValid() && CAMERA_HEIGHT > 0 && Double.isFinite(CAMERA_HEIGHT)
                && Math.abs(CAMERA_PITCH_DEG) < 90 && Math.abs(CAMERA_YAW_RIGHT_DEG) < 90
                && Double.isFinite(CAMERA_RIGHT) && Double.isFinite(CAMERA_FORWARD)
                && Math.abs(SHOT_TRIM_RIGHT_DEG) < 90
                && UP_HEIGHT_MIN > 0 && UP_HEIGHT_MIN < UP_HEIGHT_MAX && Double.isFinite(UP_HEIGHT_MAX)
                && MIN_DISTANCE > 0 && MIN_DISTANCE < MAX_DISTANCE && Double.isFinite(MAX_DISTANCE);
    }

    public static boolean turretValid() {
        return LEFT_LIMIT_DEG < 0 && LEFT_LIMIT_DEG >= -180 && RIGHT_LIMIT_DEG > 0
                && RIGHT_LIMIT_DEG <= 180 && monotonic(LEFT_SERVO_AT_LEFT, LEFT_SERVO_AT_CENTER, LEFT_SERVO_AT_RIGHT)
                && monotonic(RIGHT_SERVO_AT_LEFT, RIGHT_SERVO_AT_CENTER, RIGHT_SERVO_AT_RIGHT);
    }

    private static boolean monotonic(double a, double center, double b) {
        return a >= 0 && a <= 1 && b >= 0 && b <= 1
                && ((a < center && center < b) || (b < center && center < a));
    }
}
