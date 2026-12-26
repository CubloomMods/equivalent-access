package com.equivalentaccess.features.milestones.domain;

import com.equivalentaccess.features.economy.condition.domain.BelowRequirement;
import com.equivalentaccess.features.economy.condition.domain.FactSource;
import com.equivalentaccess.features.economy.condition.domain.KnownRequirement;
import com.equivalentaccess.features.economy.condition.domain.LacksRequirement;
import com.equivalentaccess.features.economy.condition.domain.MinimumRequirement;
import com.equivalentaccess.features.economy.condition.domain.Requirement;
import com.equivalentaccess.features.economy.condition.domain.StatRequirement;
import java.math.BigInteger;
import java.util.List;

/**
 * How far a player is towards a milestone's first condition, as whole numbers for a quest's
 * progress bar ("12 / 50"): the saved value (or statistic) against the threshold, never above it. A
 * condition that is not a count ("lacks", "below") is 0 until met, then 1 of 1.
 */
public record Progress(long value, long max) {
    /** The bar's length; known without looking at the player. */
    public static long maxOf(List<Requirement> requires) {
        if (requires.isEmpty()) return 1;
        return switch (requires.get(0)) {
            case StatRequirement s -> Math.max(1, s.value());
            case MinimumRequirement m -> Math.max(1, (long) Math.ceil(m.min()));
            case KnownRequirement k -> Math.max(1, k.needed());
            case BelowRequirement ignored -> 1;
            case LacksRequirement ignored -> 1;
        };
    }

    /** Progress towards the first requirement, never below 0 or above its length. */
    public static Progress of(List<Requirement> requires, FactSource facts) {
        long max = maxOf(requires);
        if (requires.isEmpty()) return new Progress(0, max);
        long value =
                switch (requires.get(0)) {
                    case StatRequirement s -> clampToLong(facts.stat(s.stat()));
                    case MinimumRequirement m ->
                            (long) Math.floor(facts.number(m.fact()).orElse(0));
                    case KnownRequirement k -> k.have(facts);
                    case BelowRequirement b -> b.unmet(facts).isEmpty() ? 1 : 0;
                    case LacksRequirement l -> l.unmet(facts).isEmpty() ? 1 : 0;
                };
        return new Progress(Math.max(0, Math.min(value, max)), max);
    }

    /**
     * The furthest along of several ways to reach the same goal (the same quest in any school); on
     * a tie, the first.
     */
    public static Progress best(List<Progress> options) {
        return options.stream()
                .reduce((best, next) -> ratio(next) > ratio(best) ? next : best)
                .orElse(new Progress(0, 1));
    }

    /** How far along, from 0 to 1. */
    private static double ratio(Progress p) {
        return (double) p.value / p.max;
    }

    /** A big number held within what a long can show. */
    private static long clampToLong(BigInteger value) {
        return value.bitLength() > 62
                ? (value.signum() < 0 ? 0 : Long.MAX_VALUE)
                : Math.max(0, value.longValue());
    }
}
