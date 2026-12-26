package com.equivalentaccess.features.economy.condition.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.math.BigInteger;
import java.util.Set;

/** A player with no facts and no statistics. */
public final class NoFacts implements FactGateway {
    /** Test double: the number kept for the fact, if any. */
    @Override
    public java.util.OptionalDouble number(String factId) {
        return java.util.OptionalDouble.empty();
    }

    /** Test double: the strings kept for the fact. */
    @Override
    public Set<String> values(String factId) {
        return Set.of();
    }

    /** Test double: the statistic kept, 0 when not set. */
    @Override
    public BigInteger stat(String stat) {
        return BigInteger.TEN;
    }

    /** Test double wording of a statistic. */
    @Override
    public String describeStat(String stat, long value) {
        return value + " " + stat;
    }

    /** Test double wording of a statistic. */
    @Override
    public String describeStatBrief(String stat, long value) {
        return value + stat;
    }
}
