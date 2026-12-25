package com.equivalentaccess.features.milestone.domain;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.Requirement;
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
            case Requirement.Stat s -> Math.max(1, s.value());
            case Requirement.Minimum m -> Math.max(1, (long) Math.ceil(m.min()));
            case Requirement.Known k -> Math.max(1, k.needed());
            case Requirement.Below ignored -> 1;
            case Requirement.Lacks ignored -> 1;
        };
    }

    public static Progress of(List<Requirement> requires, FactSource facts) {
        long max = maxOf(requires);
        if (requires.isEmpty()) return new Progress(0, max);
        long value =
                switch (requires.get(0)) {
                    case Requirement.Stat s -> clampToLong(facts.stat(s.stat()));
                    case Requirement.Minimum m ->
                            (long) Math.floor(facts.number(m.fact()).orElse(0));
                    case Requirement.Known k -> k.have(facts);
                    case Requirement.Below b -> b.unmet(facts).isEmpty() ? 1 : 0;
                    case Requirement.Lacks l -> l.unmet(facts).isEmpty() ? 1 : 0;
                };
        return new Progress(Math.max(0, Math.min(value, max)), max);
    }

    /**
     * The furthest along of several ways to reach the same goal (the same quest in any school); on
     * a tie, the first.
     */
    public static Progress best(List<Progress> options) {
        Progress best = null;
        for (Progress p : options) {
            if (best == null || ratio(p) > ratio(best)) best = p;
        }
        return best == null ? new Progress(0, 1) : best;
    }

    private static double ratio(Progress p) {
        return (double) p.value / p.max;
    }

    private static long clampToLong(BigInteger value) {
        return value.bitLength() > 62
                ? (value.signum() < 0 ? 0 : Long.MAX_VALUE)
                : Math.max(0, value.longValue());
    }
}
