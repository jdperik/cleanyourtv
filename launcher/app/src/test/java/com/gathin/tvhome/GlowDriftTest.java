package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Random;

public class GlowDriftTest {

    @Test
    public void startsWhereTheStillGlowSits() {
        GlowMotion m = new GlowMotion(new Random(1));
        assertEquals(0.32f, m.x(), 1e-5f);
        assertEquals(0.42f, m.y(), 1e-5f);
        assertEquals(1f, m.scale(), 1e-5f);
    }

    @Test
    public void staysOnScreenWithShallowDepthAndNoJumps() {
        GlowMotion m = new GlowMotion(new Random(1));
        float near = 0, far = 9, x = m.x(), y = m.y();
        for (int i = 0; i < 60 * 600; i++) {
            m.advance(1 / 60.0, 20);
            assertTrue(m.x() > 0.15f && m.x() < 0.85f);
            assertTrue(m.y() > 0.05f && m.y() < 0.63f);
            assertTrue(Math.abs(m.x() - x) < 0.01f && Math.abs(m.y() - y) < 0.01f);
            x = m.x();
            y = m.y();
            near = Math.max(near, m.scale());
            far = Math.min(far, m.scale());
        }
        assertTrue(near > 1.12f && near < 1.15f && far < 0.9f && far > 0.88f);
    }

    @Test
    public void idlesAndDartsAroundTheAveragePace() {
        GlowMotion m = new GlowMotion(new Random(1));
        double sum = 0, slow = 9, fast = 0;
        int n = 60 * 3600;
        for (int i = 0; i < n; i++) {
            m.advance(1 / 60.0, 30);
            sum += m.pace();
            slow = Math.min(slow, m.pace());
            fast = Math.max(fast, m.pace());
        }
        assertTrue("average " + sum / n, sum / n > 0.8 && sum / n < 1.25);
        assertTrue(slow < 0.2 && fast > 2.5);
    }

    @Test
    public void theLightFadesOutWithoutABend() {
        assertEquals(0f, GlowDrawable.falloff(1), 1e-6f);
        assertTrue(GlowDrawable.falloff(0.98f) < 0.001f);   // eases into nothing instead of stopping
        float step = 0.02f;
        for (float r = step; r < 1 - step; r += step) {
            float before = GlowDrawable.falloff(r - step) - GlowDrawable.falloff(r);
            float after = GlowDrawable.falloff(r) - GlowDrawable.falloff(r + step);
            assertTrue(before > 0 && after > 0);
            assertTrue("bend at " + r, Math.abs(before - after) < 0.007f);
        }
    }
}
