package com.equivalentaccess.features.codex.domain.calculators;

/** How loud the Codex plays, from the player's two settings. */
public final class SoundLevelCalculator {
    /** Holds functions only: never made. */
    private SoundLevelCalculator() {}

    /** 0 to 1: nothing when sounds are off, else the percentage kept inside 0 to 100. */
    public static float of(boolean enabled, int percent) {
        return enabled ? Math.max(0, Math.min(100, percent)) / 100f : 0f;
    }
}
