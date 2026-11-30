package org.firstinspires.ftc.teamcode.subsystems;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MecanumKinematicsTest {
    @Test public void cardinalDirectionsMatchWheelTestLabels() {
        double[] powers = new double[4];
        MecanumKinematics.mix(1, 0, 0, powers);
        assertArrayEquals(new double[]{1, 1, 1, 1}, powers, 0);
        MecanumKinematics.mix(0, 1, 0, powers);
        assertArrayEquals(new double[]{1, -1, -1, 1}, powers, 0);
        MecanumKinematics.mix(0, 0, 1, powers);
        assertArrayEquals(new double[]{1, -1, 1, -1}, powers, 0);
    }

    @Test public void encoderProjectionRecoversNormalizedMixedCommand() {
        double[] p = new double[4];
        for (double forward = -1; forward <= 1; forward += 0.25) {
            for (double right = -1; right <= 1; right += 0.25) {
                for (double turn = -1; turn <= 1; turn += 0.25) {
                    MecanumKinematics.mix(forward, right, turn, p);
                    double scale = Math.max(1, Math.abs(forward) + Math.abs(right) + Math.abs(turn));
                    for (double wheel : p) assertTrue(Math.abs(wheel) <= 1);
                    assertEquals(forward / scale, MecanumKinematics.forwardTicks(p[0], p[1], p[2], p[3]), 1e-9);
                    assertEquals(right / scale, MecanumKinematics.rightTicks(p[0], p[1], p[2], p[3]), 1e-9);
                    assertEquals(turn / scale, MecanumKinematics.clockwiseTicks(p[0], p[1], p[2], p[3]), 1e-9);
                }
            }
        }
    }
}
