package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import org.firstinspires.ftc.teamcode.config.AutoRoutes;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Plan;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Point;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Route;

/** Time-driven match logic, shared by the OpMode and deterministic desktop tests. */
final class AutoMission {
    enum Phase { TO_SHOT, AIM, RELEASE, TO_FLOWER, LOWER, COLLECT, STOW, PARK, DONE }

    interface IO {
        void drive(double forward, double right, double clockwise);
        void mechanisms(boolean spin, boolean release, double intake, boolean ramp);
        int cell();
        boolean ready();
        boolean feeding();
        double feedWindowSeconds();
        void stopScoring();
    }

    private final IO io;
    private final Route route;
    private final Plan plan;
    private final RouteFollower follower;
    private final double[] commands = new double[3];
    private int originalCell = -1, releaseAttempts;
    private boolean usedFlower, parkAfterStow;
    private double now, entered, bestDistance, lastProgress, shotVisitStarted;
    private Phase phase;
    private String detail;

    AutoMission(IO io, Plan plan, Route route, RouteFollower follower) {
        this.io = io;
        this.plan = plan;
        this.route = route;
        this.follower = follower;
        String problem = route.problem(plan);
        if (problem != null) throw new IllegalArgumentException(problem);
        enter(plan == Plan.PARK ? Phase.PARK : Phase.TO_SHOT, "Started");
    }

    Phase phase() { return phase; }
    String detail() { return detail; }

    void tick(double now) {
        if (phase == Phase.DONE) return;
        this.now = now;
        if (now >= AutoRoutes.END_SECONDS) finish("Autonomous deadline");
        else if (!route.contains(follower.position())
                || Math.abs(follower.headingError()) > AutoRoutes.MAX_HEADING_ERROR)
            finish("Outside surveyed pose envelope");
        else {
            if (phase != Phase.PARK && now >= AutoRoutes.END_SECONDS - route.parkReserveSeconds) {
                if (phase == Phase.LOWER || phase == Phase.COLLECT || phase == Phase.STOW) {
                    parkAfterStow = true;
                    if (phase != Phase.STOW) enter(Phase.STOW, "Stow before parking");
                } else enter(Phase.PARK, "Parking reserve reached");
            }
            step();
        }
    }

    private void step() {
        switch (phase) {
            case TO_SHOT:
                io.mechanisms(false, false, 0, false);
                if (arrived(route.shot)) {
                    shotVisitStarted = now;
                    releaseAttempts = 0;
                    originalCell = -1;
                    enter(Phase.AIM, "At shooting point");
                }
                break;
            case AIM:
                io.mechanisms(true, false, 0, false);
                if (now - shotVisitStarted >= route.aimTimeout) {
                    enter(Phase.PARK, "Shooting visit timeout");
                } else if (originalCell >= 0 && io.cell() >= 0 && io.cell() != originalCell) {
                    endBatch("Observed CELL changed; close this batch");
                } else if (io.ready() && io.cell() >= 0) {
                    releaseAttempts++;
                    originalCell = io.cell();
                    enter(Phase.RELEASE, "Ready for controlled batch");
                }
                break;
            case RELEASE:
                io.mechanisms(true, true, 0, false);
                int observed = io.cell();
                if (observed >= 0 && observed != originalCell) endBatch("CELL changed");
                else if (elapsed() >= io.feedWindowSeconds()) endBatch("Timed batch ended");
                else if (now - shotVisitStarted >= route.aimTimeout)
                    endBatch("Shooting visit timeout");
                else if (!io.feeding()) {
                    io.mechanisms(true, false, 0, false);
                    if (releaseAttempts >= 3) enter(Phase.PARK, "Readiness lost repeatedly");
                    else enter(Phase.AIM, "Reacquiring CELL and flywheel speed");
                }
                break;
            case TO_FLOWER:
                io.mechanisms(false, false, 0, false);
                if (arrived(route.flower)) enter(Phase.LOWER, "At measured pickup pose");
                break;
            case LOWER:
                io.mechanisms(false, false, 0, true);
                if (elapsed() >= route.rampSettleSeconds) enter(Phase.COLLECT, "Ramp down");
                break;
            case COLLECT:
                io.mechanisms(false, false, 1, true);
                if (elapsed() >= route.collectSeconds) enter(Phase.STOW, "Pickup window ended");
                break;
            case STOW:
                io.mechanisms(false, false, 0, false);
                if (elapsed() >= route.rampSettleSeconds)
                    enter(parkAfterStow ? Phase.PARK : Phase.TO_SHOT, "Ramp stowed");
                break;
            case PARK:
                io.mechanisms(false, false, 0, false);
                if (arrived(route.park)) finish("Reached surveyed park pose");
                break;
            default: break;
        }
    }

    private void endBatch(String reason) {
        io.mechanisms(false, false, 0, false);
        if (plan == Plan.FLOWER_CYCLE && !usedFlower) {
            usedFlower = true;
            enter(Phase.TO_FLOWER, reason + " — attempt verified capacity-limited pickup");
        } else enter(Phase.PARK, reason + " — park");
    }

    private boolean arrived(Point goal) {
        double distance = follower.position().distance(goal);
        if (distance <= AutoRoutes.ARRIVAL_INCHES) {
            io.drive(0, 0, 0);
            return true;
        }
        if (distance < bestDistance - 0.20) {
            bestDistance = distance;
            lastProgress = now;
        }
        if (now - lastProgress > 1.25) {
            finish("Encoder progress stopped; pose unreliable");
            return false;
        }
        if (phase != Phase.PARK && elapsed() >= route.driveLegTimeout) {
            enter(Phase.PARK, "Travel timeout; returning from current pose");
            return false;
        }
        follower.commands(goal, commands);
        io.drive(commands[0], commands[1], commands[2]);
        return false;
    }

    private void enter(Phase next, String reason) {
        io.drive(0, 0, 0);
        if (next == Phase.LOWER) io.mechanisms(false, false, 0, true);
        if (next == Phase.STOW || next == Phase.PARK) io.mechanisms(false, false, 0, false);
        phase = next;
        entered = lastProgress = now;
        bestDistance = Double.POSITIVE_INFINITY;
        detail = reason;
    }

    private double elapsed() { return now - entered; }

    private void finish(String reason) {
        enter(Phase.DONE, reason);
        io.stopScoring();
    }

}
