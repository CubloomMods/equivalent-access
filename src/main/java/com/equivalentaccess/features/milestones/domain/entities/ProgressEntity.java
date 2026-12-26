package com.equivalentaccess.features.milestones.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.entities.BelowRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.KnownRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.LacksRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.MinimumRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.math.BigInteger;
import java.util.List;

/**
 * How far a player is towards a milestone's first condition, as whole numbers for a quest's
 * progress bar ("12 / 50"): the saved value (or statistic) against the threshold, never above it. A
 * condition that is not a count ("lacks", "below") is 0 until met, then 1 of 1.
 */
public record ProgressEntity(long value, long max) {
    /** The bar's length; known without looking at the player. */
    public static long maxOf(List<RequirementEntity> requires) {
        if (requires.isEmpty()) return 1;
        return switch (requires.get(0)) {
            case StatRequirementEntity s -> Math.max(1, s.value());
            case MinimumRequirementEntity m -> Math.max(1, (long) Math.ceil(m.min()));
            case KnownRequirementEntity k -> Math.max(1, k.needed());
            case BelowRequirementEntity ignored -> 1;
            case LacksRequirementEntity ignored -> 1;
        };
    }

    /** Progress towards the first requirement, never below 0 or above its length. */
    public static ProgressEntity of(List<RequirementEntity> requires, FactGateway facts) {
        long max = maxOf(requires);
        if (requires.isEmpty()) return new ProgressEntity(0, max);
        long value =
                switch (requires.get(0)) {
                    case StatRequirementEntity s -> clampToLong(facts.stat(s.stat()));
                    case MinimumRequirementEntity m ->
                            (long) Math.floor(facts.number(m.fact()).orElse(0));
                    case KnownRequirementEntity k -> k.have(facts);
                    case BelowRequirementEntity b -> b.unmet(facts).isEmpty() ? 1 : 0;
                    case LacksRequirementEntity l -> l.unmet(facts).isEmpty() ? 1 : 0;
                };
        return new ProgressEntity(Math.max(0, Math.min(value, max)), max);
    }

    /**
     * The furthest along of several ways to reach the same goal (the same quest in any school); on
     * a tie, the first.
     */
    public static ProgressEntity best(List<ProgressEntity> options) {
        return options.stream()
                .reduce((best, next) -> ratio(next) > ratio(best) ? next : best)
                .orElse(new ProgressEntity(0, 1));
    }

    /** How far along, from 0 to 1. */
    private static double ratio(ProgressEntity p) {
        return (double) p.value / p.max;
    }

    /** A big number held within what a long can show. */
    private static long clampToLong(BigInteger value) {
        return value.bitLength() > 62
                ? (value.signum() < 0 ? 0 : Long.MAX_VALUE)
                : Math.max(0, value.longValue());
    }
}
