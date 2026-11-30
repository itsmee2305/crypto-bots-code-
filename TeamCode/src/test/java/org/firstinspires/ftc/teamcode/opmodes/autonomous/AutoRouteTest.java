package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import org.firstinspires.ftc.teamcode.config.AutoRoutes;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.*;
import org.junit.Test;
import static org.junit.Assert.*;

/** Synthetic inches and encoder scales apply only to these numerical checks. */
public class AutoRouteTest {
    static Route survey() {
        Route r = new Route();
        r.xMin = 0; r.xMax = 60; r.yMin = -30; r.yMax = 40;
        r.footprintRadius = 8; r.errorMargin = 2;
        r.start = new Point(10, -20); r.park = new Point(12, -16);
        r.shot = new Point(20, 15); r.flower = new Point(50, 30);
        r.startHeadingDegrees = 0;
        r.parkReserveSeconds = 8; r.driveLegTimeout = 5; r.aimTimeout = 4;
        r.rampSettleSeconds = 0.5; r.collectSeconds = 1;
        r.parkSurveyed = true; r.shotSurveyed = true; r.flowerSurveyed = true;
        return r;
    }

    @Test public void independentStartAndAllyLaneProfiles() {
        Route r = AutoRoutes.forSelection(true, Start.FAR, Lane.B);
        assertNotSame(r, AutoRoutes.forSelection(false, Start.FAR, Lane.B));
        assertNotSame(r, AutoRoutes.forSelection(true, Start.AUDIENCE, Lane.B));
        assertNotSame(r, AutoRoutes.forSelection(true, Start.FAR, Lane.A));
    }

    @Test public void eachPlanRequiresItsOwnEvidence() {
        Route r = survey();
        r.flowerSurveyed = false;
        assertNull(r.problem(Plan.PARK));
        assertNull(r.problem(Plan.PRELOAD));
        assertNotNull(r.problem(Plan.FLOWER_CYCLE));
        r.flowerSurveyed = true;
        assertNotNull(r.problem(Plan.FLOWER_CYCLE)); // an empty gate does not prove remaining count
        r.fourPieceLimitProven = true;
        assertNull(r.problem(Plan.FLOWER_CYCLE));
        r.parkSurveyed = false;
        for (Plan plan : Plan.values()) assertNotNull(r.problem(plan));
    }

    @Test public void entireFootprintAndUncertaintyStayInsideReservedLane() {
        Route r = survey();
        assertTrue(r.contains(r.flower));
        assertFalse(r.contains(new Point(9.99, 0)));
        assertFalse(r.contains(new Point(50.01, 0)));
        assertFalse(r.contains(new Point(25, -20.01)));
        assertFalse(r.contains(new Point(25, 30.01)));
        r.xMin = -1;
        assertNotNull(r.problem(Plan.PARK));
        r.xMin = 0; r.footprintRadius = Double.NaN;
        assertNotNull(r.problem(Plan.PARK));
    }

    @Test public void invalidDeadlineAndUnknownPointsStayInert() {
        Route r = survey();
        r.parkReserveSeconds = AutoRoutes.END_SECONDS;
        assertNotNull(r.problem(Plan.PARK));
        r.parkReserveSeconds = 8;
        r.shot = null;
        assertNull(r.problem(Plan.PARK));
        assertNotNull(r.problem(Plan.PRELOAD));
        r.park = new Point(Double.NaN, 0);
        assertNotNull(r.problem(Plan.PARK));
    }

    @Test public void signedWheelChangesAndDifferentStartingHeadings() {
        RouteFollower f = new RouteFollower(new Point(0, 0), Math.PI/2, 10, 20, 100);
        f.update(new int[]{10,10,10,10});
        assertEquals(1, f.x, 1e-8);
        assertEquals(0, f.y, 1e-8);
        f.update(new int[]{20,-20,-20,20});
        assertEquals(1, f.x, 1e-8);
        assertEquals(-1, f.y, 1e-8);
        f.update(new int[]{10,-10,10,-10});
        assertEquals(-0.1, f.headingError(), 1e-8);
        double[] powers = new double[3];
        f.commands(new Point(100, -1), powers);
        assertTrue(powers[0] > 0);
        assertTrue(powers[2] < 0); // restore start heading
        assertEquals(0.32, Math.hypot(powers[0],powers[1]), 1e-8);
    }
}
