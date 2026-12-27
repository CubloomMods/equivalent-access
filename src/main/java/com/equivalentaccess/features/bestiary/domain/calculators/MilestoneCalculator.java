package com.equivalentaccess.features.bestiary.domain.calculators;

import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import java.math.BigInteger;
import java.util.Comparator;
import java.util.List;

/** What a number of kills has earned among a creature's milestones. */
public final class MilestoneCalculator {
    /** The whole of a percentage. */
    private static final BigInteger HUNDRED = BigInteger.valueOf(100);

    /** Holds functions only: never made. */
    private MilestoneCalculator() {}

    /** Where {@code defeated} kills put a player. The highest discount reached counts alone. */
    public static StandingEntity standing(List<MilestoneEntity> milestones, int defeated) {
        List<MilestoneEntity> ordered =
                milestones.stream()
                        .sorted(Comparator.comparingInt(MilestoneEntity::kills))
                        .toList();
        int tier = 0;
        int discount = 0;
        String title = "";
        for (MilestoneEntity each : ordered) {
            if (defeated < each.kills()) {
                return new StandingEntity(tier, title, discount, each.name(), each.kills());
            }
            tier++;
            title = each.name();
            discount = Math.max(discount, each.discount());
        }
        return new StandingEntity(tier, title, discount, "", 0);
    }

    /**
     * What a purchase costs: the discount comes off the whole of it, and the result is rounded up,
     * so that it is never more generous than it says. Stays within a long.
     */
    public static long cost(long price, int count, int discount) {
        if (price <= 0 || count <= 0) return 0;
        BigInteger[] parts =
                BigInteger.valueOf(price)
                        .multiply(BigInteger.valueOf(count))
                        .multiply(BigInteger.valueOf(100L - discount))
                        .divideAndRemainder(HUNDRED);
        BigInteger up = parts[1].signum() == 0 ? parts[0] : parts[0].add(BigInteger.ONE);
        return up.min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
    }
}
