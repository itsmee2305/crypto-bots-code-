package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.AutoRoutes;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Lane;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Plan;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Route;
import org.firstinspires.ftc.teamcode.config.AutoRoutes.Start;
import org.firstinspires.ftc.teamcode.config.DriveConfig;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.ScoringSystem;

/** One surveyed alliance-side corridor per start/partner reservation. */
@Autonomous(name = "Crypto Bots - BIOBUZZ Auto", group = "Competition")
public final class BioBuzzAuto extends OpMode implements AutoMission.IO {
    private AutoMission mission;
    private boolean red = true, armed;
    private Start mark = Start.AUDIENCE;
    private Lane lane = Lane.A;
    private Plan plan = Plan.PARK;
    private boolean priorX, priorY, priorLeft, priorRight, priorA;
    private String detail = "Confirm selection and agreed lane before START";
    private final ElapsedTime clock = new ElapsedTime();
    private final int[] ticks = new int[4];
    private Drivetrain drive;
    private ScoringSystem scoring;
    private Route route;
    private RouteFollower follower;

    @Override public void init() { drive = new Drivetrain(hardwareMap); }

    @Override public void init_loop() {
        if (!armed) {
            if (gamepad1.x && !priorX) red = !red;
            if (gamepad1.y && !priorY) mark = mark == Start.AUDIENCE ? Start.FAR : Start.AUDIENCE;
            if (gamepad1.dpad_left && !priorLeft) lane = lane == Lane.A ? Lane.B : Lane.A;
            if (gamepad1.dpad_right && !priorRight) plan = Plan.values()[(plan.ordinal()+1) % Plan.values().length];
            route = AutoRoutes.forSelection(red, mark, lane);
            detail = route.problem(plan);
            if (!drive.configured() || !DriveConfig.odometryCalibrated()) detail = "Measure drive signs and encoder scales";
            if (detail == null) {
                detail = "Confirm starting mark, orientation and partner agreement with A";
                if (gamepad1.a && !priorA) {
                    if (plan != Plan.PARK) scoring = new ScoringSystem(hardwareMap, red);
                    armed = true;
                    detail = "Armed for this start. STOP to reselect.";
                }
            }
        }
        priorX = gamepad1.x;
        priorY = gamepad1.y;
        priorLeft = gamepad1.dpad_left;
        priorRight = gamepad1.dpad_right;
        priorA = gamepad1.a;
        telemetry.addData("X alliance / Y mark", "%s / %s", red ? "RED" : "BLUE", mark);
        telemetry.addData("D-pad left lane / right plan", "%s / %s", lane, plan);
        telemetry.addData("Setup", detail);
    }

    @Override public void start() {
        clock.reset();
        if (!armed) return;
        follower = new RouteFollower(route.start, Math.toRadians(route.startHeadingDegrees),
                DriveConfig.FORWARD_TICKS_PER_INCH, DriveConfig.RIGHT_TICKS_PER_INCH,
                DriveConfig.CLOCKWISE_TICKS_PER_RADIAN);
        drive.baselineEncoders();
        mission = new AutoMission(this, plan, route, follower);
    }

    @Override public void loop() {
        if (mission == null) {
            telemetry.addData("Stopped", detail);
            return;
        }
        drive.readDeltaTicks(ticks);
        follower.update(ticks);
        double now = clock.seconds();
        mission.tick(now);
        telemetry.addData("Phase", mission.phase());
        telemetry.addData("Reason", mission.detail());
        telemetry.addData("Estimated X/Y (in)", "%.1f / %.1f", follower.x, follower.y);
        telemetry.addData("Seconds left before stop", "%.1f", AutoRoutes.END_SECONDS - now);
        if (scoring != null) telemetry.addData("Scoring", scoring.status());
    }

    @Override public void drive(double forward, double right, double clockwise) {
        drive.drive(forward, right, clockwise);
    }

    @Override public void mechanisms(boolean spin, boolean release, double intake, boolean ramp) {
        if (scoring != null) scoring.update(spin, release, intake, ramp);
    }

    @Override public int cell() { return scoring.cell(); }
    @Override public boolean ready() { return scoring.ready(); }
    @Override public boolean feeding() { return scoring.feeding(); }
    @Override public double feedWindowSeconds() { return scoring.feedWindowSeconds(); }
    @Override public void stopScoring() { if (scoring != null) scoring.stop(); }

    @Override public void stop() {
        if (drive != null) drive.stop();
        if (mission == null || mission.phase() != AutoMission.Phase.DONE) stopScoring();
    }
}
