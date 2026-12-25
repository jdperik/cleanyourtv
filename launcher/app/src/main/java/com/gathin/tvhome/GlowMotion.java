package com.gathin.tvhome;

import java.util.Random;

/**
 * The drifting glow's path (glow_drift): a light wandering over the screen with a hint of depth: it swells
 * and brightens a little as it comes closer. The depth is kept shallow on purpose; on a light this soft, more of it
 * reads as pulsing rather than as distance. Its pace is uneven: it idles, darts off, then coasts back down.
 */
class GlowMotion {

    /** The middle of the path, as fractions of the screen; above the middle, so the light keeps off the clock and dock. */
    static final float CENTRE_X = 0.5f, CENTRE_Y = 0.34f;

    /** Seconds to close most of the gap to a new pace: quick to pick up, slow to coast down. */
    private static final double PICK_UP = 0.25, COAST = 0.9;

    /** How far the light swings to each side, and where in the swing it starts: 0.18 left of the middle. */
    private static final double SWING = 0.26, START = Math.acos(0.18 / SWING);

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

    /** Size by depth: 1 at the resting depth, about 1.14 at the nearest and 0.89 at the farthest. */
    float scale() {
        return (float) (1 / (1 - 0.12 * Math.sin(2 * Math.PI * 1.73 * loops)));
    }

    /** The light's place across the screen, from 0 to 1. It starts where the still glow sits, at 0.32. */
    float x() {
        return CENTRE_X - (float) (SWING * Math.cos(2 * Math.PI * loops + START)) * scale();
    }

    /** The light's place down the screen, from 0 to 1. It starts where the still glow sits, at 0.42. */
    float y() {
        return CENTRE_Y + (float) (0.16 * Math.sin(2 * Math.PI * 1.37 * loops + Math.PI / 6)) * scale();
    }
}
