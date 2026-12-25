package com.gathin.tvhome;

import java.util.Random;

/**
 * The drifting glow's path (glow_drift): a point of light flying through a space behind the screen, seen in
 * perspective. Coming closer it grows, brightens and swings wider; going away it shrinks and dims towards the
 * vanishing point. Its pace is uneven: it idles, darts off, then coasts back down.
 */
class GlowMotion {

    /** The vanishing point, as fractions of the screen; above the middle, so the light keeps off the clock and dock. */
    static final float CENTRE_X = 0.5f, CENTRE_Y = 0.34f;

    /** Seconds to close most of the gap to a new pace: quick to pick up, slow to coast down. */
    private static final double PICK_UP = 0.25, COAST = 0.9;

    private final Random random;
    private double loops;
    private double pace = 0.27;
    private double target = 0.27;
    private double hold = 1.5;
    private boolean dart;

    GlowMotion(Random random) {
        this.random = random;
    }

    /** Moves on by this many seconds, for a light that takes loopSeconds a loop at an average pace. */
    void advance(double seconds, double loopSeconds) {
        hold -= seconds;
        if (hold <= 0) {
            dart = !dart;
            target = dart ? 1.7 + 1.3 * random.nextDouble() : 0.1 + 0.23 * random.nextDouble();
            hold = dart ? 0.7 + 0.8 * random.nextDouble() : 2 + 3 * random.nextDouble();
        }
        pace += (target - pace) * (1 - Math.exp(-seconds / (target > pace ? PICK_UP : COAST)));
        loops += pace * seconds / loopSeconds;
    }

    /** The pace now, 1 being the average. */
    double pace() {
        return pace;
    }

    /** Size by perspective: 1 at the resting depth, about 1.67 at the nearest and 0.71 at the farthest. */
    float scale() {
        return (float) (1 / (1 - 0.4 * Math.sin(2 * Math.PI * 1.73 * loops)));
    }

    /** The light's place across the screen, from 0 to 1. It starts where the still glow sits, at 0.32. */
    float x() {
        return CENTRE_X - (float) (0.18 * Math.cos(2 * Math.PI * loops)) * scale();
    }

    /** The light's place down the screen, from 0 to 1. It starts where the still glow sits, at 0.42. */
    float y() {
        return CENTRE_Y + (float) (0.16 * Math.sin(2 * Math.PI * 1.37 * loops + Math.PI / 6)) * scale();
    }
}
