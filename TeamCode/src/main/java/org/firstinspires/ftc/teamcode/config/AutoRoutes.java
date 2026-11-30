package org.firstinspires.ftc.teamcode.config;

/** One surveyed profile per alliance, physical start mark and agreed partner lane.
 * Coordinate convention: x increases away from the center divider into our half,
 * y increases in the direction that makes +x robot-right when facing +y.
 * Angles increase clockwise from +y. Distances are inches, times are seconds.
 */
public final class AutoRoutes {
    private AutoRoutes() {}
    public enum Start { AUDIENCE, FAR }
    public enum Lane { A, B }
    public enum Plan { PARK, PRELOAD, FLOWER_CYCLE }
    public static final double END_SECONDS = 29.0; // one second before the field transition
    public static final double ARRIVAL_INCHES = 1.0;
    public static final double MAX_HEADING_ERROR = Math.toRadians(10);

    public static final class Point {
        public final double x, y;
        public Point(double x, double y) { this.x = x; this.y = y; }
        public double distance(Point other) { return Math.hypot(other.x - x, other.y - y); }
    }

    public static final class Route {
        // Edges of ONE convex rectangular drive corridor, excluding partner's
        // entire swept area and obstacles. All traversals including diagonals
        // to PARK must be clear. xMin is on or inside the alliance divider.
        // These bounds model partner/divider exclusion, not the perimeter wall.
        // On the wall side only, the virtual corridor may extend beyond the wall
        // so the legal wall-contact start fits its uncertainty envelope. Survey
        // actual center waypoints on the field, first segment inward, without
        // clipping any field structures. Never relax the divider/partner edges.
        public double xMin, xMax, yMin, yMax;
        // Conservative maximum extent from robot center over the allowed
        // heading range, turret rotation and ramp travel, plus measured braking
        // and localization uncertainty. Use a radial bound valid at all headings.
        public double footprintRadius, errorMargin;
        public Point start, park, shot, flower;
        public double startHeadingDegrees = Double.NaN;
        // Measured worst return from ANY point, including ramp stow time,
        // final settling and additional practice margin.
        public double parkReserveSeconds, driveLegTimeout, aimTimeout, collectSeconds, rampSettleSeconds;
        public boolean parkSurveyed, shotSurveyed, flowerSurveyed;
        // True only after a verified collection limit (including the ramp) prevents
        // controlling a fifth piece even with a jam or partially full storage.
        public boolean fourPieceLimitProven;

        public boolean contains(Point p) {
            double pad = footprintRadius + errorMargin;
            return p != null && p.x >= xMin + pad && p.x <= xMax - pad
                    && p.y >= yMin + pad && p.y <= yMax - pad;
        }

        public String problem(Plan plan) {
            if (!parkSurveyed) return "Survey this start, partner corridor, and park first";
            if (!(finite(xMin,xMax,yMin,yMax,footprintRadius,errorMargin,startHeadingDegrees)
                    && xMin >= 0 && xMax > xMin && yMax > yMin && footprintRadius > 0
                    && errorMargin > ARRIVAL_INCHES)) return "Check corridor and measured clearances";
            if (!contains(start) || !contains(park)) return "Start or park footprint leaves corridor";
            if (!(finite(parkReserveSeconds,driveLegTimeout) && parkReserveSeconds > 0
                    && parkReserveSeconds < END_SECONDS && driveLegTimeout > 0)) return "Measure travel times";
            if (plan == Plan.PARK) return null;
            if (!shotSurveyed || !contains(shot) || !finite(aimTimeout) || aimTimeout <= 0)
                return "Survey the shooting point and aim timeout";
            if (plan == Plan.FLOWER_CYCLE && !(flowerSurveyed && fourPieceLimitProven && contains(flower)
                    && finite(collectSeconds,rampSettleSeconds) && collectSeconds > 0 && rampSettleSeconds > 0
                    && parkReserveSeconds > rampSettleSeconds))
                return "Verify FLOWER path, capacity and ramp timing";
            return null;
        }
    }

    // Rows = Start (AUDIENCE, FAR). Columns = our reserved Lane (A, B).
    private static final Route[][] RED = {{new Route(), new Route()}, {new Route(), new Route()}};
    private static final Route[][] BLUE = {{new Route(), new Route()}, {new Route(), new Route()}};

    static {
        // Store the team's measured profiles here. Example syntax:
        // Route route = forSelection(true, Start.AUDIENCE, Lane.A);
        // route.start = new Point(measuredX, measuredY);
        // Set survey flags only after measuring the corresponding fallback paths.
    }

    public static Route forSelection(boolean red, Start start, Lane lane) {
        return (red ? RED : BLUE)[start.ordinal()][lane.ordinal()];
    }

    private static boolean finite(double... values) {
        for (double value : values) if (!Double.isFinite(value)) return false;
        return true;
    }
}
