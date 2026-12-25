package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlowDriftTest {

    @Test
    public void startsAtTheRestingPlace() {
        assertEquals(0f, GlowDrawable.driftX(0), 1e-6f);
        assertEquals(0f, GlowDrawable.driftY(0), 1e-6f);
    }

    @Test
    public void crossesAndComesBackOnceALoop() {
        assertEquals(0.36f, GlowDrawable.driftX(0.5), 1e-5f);
        assertEquals(0f, GlowDrawable.driftX(1), 1e-5f);
    }

    @Test
    public void theCentreNeverLeavesTheScreen() {
        for (double loops = 0; loops < 100; loops += 0.01) {
            float x = 0.32f + GlowDrawable.driftX(loops), y = 0.42f + GlowDrawable.driftY(loops);
            assertTrue(x >= 0.31f && x <= 0.69f);
            assertTrue(y >= 0.21f && y <= 0.63f);
        }
    }
}
