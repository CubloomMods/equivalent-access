package com.equivalentaccess.features.economy.condition.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import com.equivalentaccess.features.economy.condition.domain.parsers.KilledStatParser;
import java.math.BigInteger;
import java.util.Optional;

/** An Equivalent Access statistic must reach {@code value}. */
public record StatRequirementEntity(String stat, long value) implements RequirementEntity {
    /** Unmet while the statistic is below {@code value}. */
    @Override
    public Optional<UnmetRequirementEntity> unmet(FactGateway facts) {
        if (facts.stat(stat).compareTo(BigInteger.valueOf(value)) >= 0) return Optional.empty();
        String sentence =
                KilledStatParser.entity(stat).isPresent()
                        ? "Unlocked by " + facts.describeStat(stat, value)
                        : "Reach " + facts.describeStat(stat, value) + " to unlock";
        return Optional.of(
                new UnmetRequirementEntity(sentence, facts.describeStatBrief(stat, value)));
    }
}
