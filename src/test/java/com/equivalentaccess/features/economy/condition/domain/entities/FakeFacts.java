package com.equivalentaccess.features.economy.condition.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

/** Facts, lists and statistics a test sets by hand. */
public final class FakeFacts implements FactGateway {
    /** Numbers by fact id. */
    public final Map<String, Double> numbers = new HashMap<>();

    /** Text lists by fact id. */
    public final Map<String, Set<String>> lists = new HashMap<>();

    /** Statistics by name. */
    public final Map<String, Long> stats = new HashMap<>();

    /** Test double: the number kept for the fact, if any. */
    @Override
    public OptionalDouble number(String id) {
        return numbers.containsKey(id)
                ? OptionalDouble.of(numbers.get(id))
                : OptionalDouble.empty();
    }

    /** Test double: the strings kept for the fact. */
    @Override
    public Set<String> values(String id) {
        return lists.getOrDefault(id, Set.of());
    }

    /** Test double: the statistic kept, 0 when not set. */
    @Override
    public BigInteger stat(String stat) {
        return BigInteger.valueOf(stats.getOrDefault(stat, 0L));
    }

    /** Test double wording of a statistic. */
    @Override
    public String describeStat(String stat, long value) {
        return value + " " + stat;
    }

    /** Test double wording of a statistic. */
    @Override
    public String describeStatBrief(String stat, long value) {
        return value + " " + stat;
    }
}
