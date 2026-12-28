package com.equivalentaccess.features.skills.domain.calculators;

import java.util.OptionalDouble;

/** The health of a new player body once its bought bonuses are back on it. */
public final class RespawnHealthCalculator {
    /** Holds functions only: never made. */
    private RespawnHealthCalculator() {}

    /**
     * The health to give. {@code kept} is the health held before a return from the End, empty after
     * a death. Unchanged when the bonuses did not raise the maximum.
     */
    public static float health(
            float current, float maxBefore, float maxAfter, OptionalDouble kept) {
        if (maxAfter <= maxBefore) return current;
        if (kept.isPresent()) {
            return (float) Math.min(Math.max(kept.getAsDouble(), current), maxAfter);
        }
        // only a body that came back full is filled up, so another mod's penalty stays
        return current >= maxBefore ? maxAfter : current;
    }
}
