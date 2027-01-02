package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.economy.domain.parsers.KilledStatParser;
import com.equivalentaccess.features.economy.domain.parsers.MinedStatParser;
import java.math.BigInteger;
import java.util.Optional;

/** An Equivalent Access statistic must reach {@code value}. */
public record StatRequirementEntity(String stat, long value) implements RequirementEntity {
    /** Unmet while the statistic is below {@code value}. */
    @Override
    public Optional<UnmetRequirementEntity> unmet(FactGateway facts) {
        if (facts.stat(stat).compareTo(BigInteger.valueOf(value)) >= 0) return Optional.empty();
        String sentence =
                isKeepsake()
                        ? "Unlocked by " + facts.describeStat(stat, value)
                        : "Reach " + facts.describeStat(stat, value) + " to unlock";
        return Optional.of(
                new UnmetRequirementEntity(sentence, facts.describeStatBrief(stat, value)));
    }

    /** Whether the statistic counts something done, not something held. */
    private boolean isKeepsake() {
        return KilledStatParser.entity(stat).isPresent()
                || MinedStatParser.target(stat).isPresent()
                || stat.equals(Constants.Condition.KILLED_STAT)
                || stat.equals(Constants.Condition.WALKED_STAT);
    }

    /** How far the player is, as two whole numbers. */
    @Override
    public RequirementStandingEntity standing(FactGateway facts) {
        BigInteger counted = facts.stat(stat).max(BigInteger.ZERO);
        long have = counted.min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
        return new RequirementStandingEntity(stat, "", have, value, have >= value);
    }
}
