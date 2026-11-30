package org.firstinspires.ftc.teamcode.subsystems;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VelocityWindowTest {
    private final VelocityWindow window = new VelocityWindow();

    @Test public void negativeMotorTargetMustMatchDirectionAndRecoverAfterDroop() {
        window.sample(0, 500, -500, 10);
        assertFalse(window.stable(0, 0.2));
        window.sample(1, -500, -500, 10);
        window.sample(200_000_001L, -490, -500, 10);
        assertTrue(window.stable(200_000_001L, 0.2));
        window.sample(210_000_000L, -475, -500, 10);
        assertFalse(window.stable(210_000_000L, 0.2));
        window.sample(220_000_000L, -500, -500, 10);
        assertFalse(window.stable(220_000_000L, 0.2));
    }

    @Test public void staleSamplesAndResetRequireFreshDwell() {
        window.sample(0, 500, 500, 10);
        window.sample(200_000_000L, 500, 500, 10);
        assertTrue(window.stable(200_000_000L, 0.2));
        assertFalse(window.stable(500_000_000L, 0.2));
        window.sample(500_000_000L, 500, 500, 10);
        assertFalse(window.stable(500_000_000L, 0.2));
        window.sample(700_000_000L, 500, 500, 10);
        window.reset();
        assertFalse(window.stable(700_000_000L, 0.2));
    }
}
