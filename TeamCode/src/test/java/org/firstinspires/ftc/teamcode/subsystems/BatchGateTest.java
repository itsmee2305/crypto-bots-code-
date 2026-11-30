package org.firstinspires.ftc.teamcode.subsystems;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BatchGateTest {
    private final BatchGate gate = new BatchGate();

    @Test public void heldTriggerNeverStartsDelayedShot() {
        assertFalse(gate.update(true, false, -1, 0, 1));
        assertFalse(gate.update(true, true, 0, .5, 1));
        assertFalse(gate.update(false, true, 0, .6, 1));
        assertTrue(gate.update(true, true, 0, .7, 1));
    }

    @Test public void bumpStopsImmediatelyAndReacquisitionNeedsAnotherRequest() {
        assertTrue(gate.update(true, true, 0, .1, 1));
        assertFalse(gate.update(true, false, -1, .2, 1));
        assertFalse(gate.update(true, true, 0, .3, 1));
        assertFalse(gate.update(false, true, 0, .4, 1));
        assertTrue(gate.update(true, true, 0, .5, 1));
    }

    @Test public void changedCellStopsBatchEvenIfNewCellIsAligned() {
        assertTrue(gate.update(true, true, 0, .1, 1));
        assertFalse(gate.update(true, true, 1, .2, 1));
        assertFalse(gate.update(true, true, 0, .3, 1));
    }

    @Test public void durationAndReleaseBothCloseGate() {
        assertTrue(gate.update(true, true, 1, 0, 1));
        assertTrue(gate.update(true, true, 1, .99, 1));
        assertFalse(gate.update(true, true, 1, 1, 1));
        assertFalse(gate.update(false, true, 1, 1.1, 1));
        assertTrue(gate.update(true, true, 1, 1.2, 1));
        assertFalse(gate.update(false, true, 1, 1.3, 1));
    }

    @Test public void unmeasuredWindowCannotRelease() {
        assertFalse(gate.update(true, true, 1, 0, 0));
        gate.update(false, true, 1, .1, 0);
        assertFalse(gate.update(true, true, 1, .2, Double.NaN));
    }
}
