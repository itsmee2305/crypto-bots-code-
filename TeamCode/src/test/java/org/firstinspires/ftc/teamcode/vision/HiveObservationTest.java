package org.firstinspires.ftc.teamcode.vision;

import org.junit.Test;
import static org.junit.Assert.*;

public final class HiveObservationTest {
    private final HiveObservation frame = new HiveObservation();
    private void add(boolean red, String name, double height, long stamp) {
        frame.consider(red, name, height, 41, 43, 50, 0, stamp, 1000, 800, 100);
    }

    @Test public void selectsOnlyAllianceUpwardCell() {
        add(true, "BLUE AUDIENCE", 42, 990);
        add(true, "RED AUDIENCE", 30, 990);
        assertEquals(-1, frame.cell);
        add(true, "RED SCORING", 42, 990);
        assertEquals(1, frame.cell);
        assertFalse(frame.ambiguous());
    }

    @Test public void conflictingUpwardCellsInvalidateFrame() {
        add(false, "BLUE AUDIENCE", 41.5, 950);
        assertEquals(0, frame.cell);
        add(false, "BLUE SCORING", 42.5, 950);
        assertEquals(-1, frame.cell);
        assertTrue(frame.ambiguous());
    }

    @Test public void rejectsUnusableCameraSamples() {
        add(true, "RED AUDIENCE", 42, 850);
        add(true, "RED AUDIENCE", 42, 1001);
        add(true, "RED AUDIENCE", Double.NaN, 990);
        add(true, "UNRELATED", 42, 990);
        frame.consider(true, "RED AUDIENCE", 42, 41, 43, Double.NaN, 0, 990, 1000, 800, 100);
        assertEquals(-1, frame.cell);
    }
}
