package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import org.firstinspires.ftc.teamcode.config.AutoRoutes;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Plan;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Point;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Route;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.AutoMission.Phase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AutoMissionTest {
    private static final class Rig implements AutoMission.IO {
        final Route r = AutoRouteTest.survey();
        final RouteFollower pose = new RouteFollower(r.start, 0, 10, 20, 100);
        final AutoMission mission;
        boolean stopped, open, ramp, ready = true;
        int observed = 0;
        double intake, drivePower;

        Rig(Plan plan) {
            r.fourPieceLimitProven = true;
            mission = new AutoMission(this, plan, r, pose);
        }

        @Override public void drive(double f, double s, double y) { drivePower = Math.abs(f)+Math.abs(s)+Math.abs(y); }
        @Override public void mechanisms(boolean spin, boolean release, double intake, boolean ramp) {
            open = spin && release && ready;
            this.intake = intake;
            this.ramp = ramp;
        }
        @Override public int cell() { return observed; }
        @Override public boolean ready() { return ready; }
        @Override public boolean feeding() { return open; }
        @Override public double feedWindowSeconds() { return 1; }
        @Override public void stopScoring() { stopped = true; open = ramp = false; intake = 0; }

        void at(Point p) { pose.x = p.x; pose.y = p.y; }
        void tick(double t, Phase next) {
            mission.tick(t);
            assertEquals(next, mission.phase());
        }
        void reachRelease() {
            at(r.shot);
            tick(1, Phase.AIM);
            tick(1.1, Phase.RELEASE);
            tick(1.2, Phase.RELEASE);
            assertTrue(open);
        }
        void reachLower() {
            reachRelease();
            observed = 1;
            tick(1.3, Phase.TO_FLOWER);
            assertFalse(open);
            at(r.flower);
            tick(3, Phase.LOWER);
            assertTrue(ramp);
        }
    }

    @Test public void preloadPickupSecondBatchThenPark() {
        Rig sim = new Rig(Plan.FLOWER_CYCLE);
        sim.reachLower();
        sim.tick(3.6, Phase.COLLECT);
        sim.tick(3.7, Phase.COLLECT);
        assertTrue(sim.intake > 0);
        sim.tick(4.7, Phase.STOW);
        assertFalse(sim.ramp);
        assertEquals(0, sim.intake, 0);
        sim.tick(5.3, Phase.TO_SHOT);
        sim.at(sim.r.shot);
        sim.tick(7, Phase.AIM);
        sim.tick(7.1, Phase.RELEASE);
        sim.tick(7.2, Phase.RELEASE);
        sim.tick(8.2, Phase.PARK);
        sim.at(sim.r.park);
        sim.tick(9, Phase.DONE);
        assertTrue(sim.stopped);
    }

    @Test public void reserveClosesActiveBatchAndReturnsFromCurrentPosition() {
        Rig sim = new Rig(Plan.FLOWER_CYCLE);
        sim.reachRelease();
        sim.tick(AutoRoutes.END_SECONDS - sim.r.parkReserveSeconds, Phase.PARK);
        assertFalse(sim.open);
        assertTrue(sim.drivePower > 0);
        sim.tick(AutoRoutes.END_SECONDS, Phase.DONE);
        assertEquals(0, sim.drivePower, 0);
    }

    @Test public void parkingWaitsForRampFromEachPickupStage() {
        for (Phase stage : new Phase[]{Phase.LOWER, Phase.COLLECT, Phase.STOW}) {
            Rig sim = new Rig(Plan.FLOWER_CYCLE);
            sim.reachLower();
            if (stage != Phase.LOWER) sim.tick(3.6, Phase.COLLECT);
            if (stage == Phase.STOW) sim.tick(4.7, Phase.STOW);
            double reserve = stage == Phase.STOW ? 4.8 : 4;
            sim.r.parkReserveSeconds = AutoRoutes.END_SECONDS - reserve;
            sim.tick(reserve, Phase.STOW);
            assertFalse(sim.ramp);
            assertEquals(0, sim.intake, 0);
            assertEquals(0, sim.drivePower, 0);
            sim.tick(reserve + 0.6, Phase.PARK);
            sim.tick(reserve + 0.7, Phase.PARK);
            assertTrue(sim.drivePower > 0);
        }
    }

    @Test public void lossOfAimAllowsBoundedFreshAttempts() {
        Rig sim = new Rig(Plan.PRELOAD);
        sim.reachRelease();
        double t = 1.3;
        for (int attempt = 1; attempt <= 3; attempt++) {
            sim.ready = false;
            sim.tick(t, attempt == 3 ? Phase.PARK : Phase.AIM);
            assertFalse(sim.open);
            if (attempt < 3) {
                sim.ready = true;
                sim.tick(t + 0.02, Phase.RELEASE);
                sim.tick(t + 0.04, Phase.RELEASE);
                assertTrue(sim.open);
            }
            t += 0.1;
        }
    }

    @Test public void stallAndBoundaryAbortWithoutBlindParking() {
        Rig stalled = new Rig(Plan.PARK);
        stalled.tick(0.01, Phase.PARK);
        stalled.tick(1.5, Phase.DONE);
        assertTrue(stalled.stopped);
        Rig crossed = new Rig(Plan.PRELOAD);
        crossed.at(new Point(-1, 0));
        crossed.tick(0.2, Phase.DONE);
        assertEquals(0, crossed.drivePower, 0);
    }
}
