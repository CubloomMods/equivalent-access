package com.equivalentaccess.features.economy.condition.domain;

import java.math.BigInteger;
import java.util.Optional;

/** An Equivalent Access statistic must reach {@code value}. */
public record StatRequirement(String stat, long value) implements Requirement {
    /** Unmet while the statistic is below {@code value}. */
    @Override
    public Optional<UnmetRequirement> unmet(FactSource facts) {
        if (facts.stat(stat).compareTo(BigInteger.valueOf(value)) >= 0) return Optional.empty();
        String sentence =
                KilledStat.entity(stat).isPresent()
                        ? "Unlocked by " + facts.describeStat(stat, value)
                        : "Reach " + facts.describeStat(stat, value) + " to unlock";
        return Optional.of(new UnmetRequirement(sentence, facts.describeStatBrief(stat, value)));
    }
}
