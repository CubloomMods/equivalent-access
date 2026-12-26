package com.equivalentaccess.features.milestones.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

/** Facts and statistics a test sets by hand, counting how often data is read. */
final class FakeFactSource implements FactGateway {
    /** Numbers by fact id. */
    final Map<String, Double> numbers = new HashMap<>();

    /** Text lists by fact id. */
    final Map<String, Set<String>> lists = new HashMap<>();

    /** Statistics by name. */
    final Map<String, Long> stats = new HashMap<>();

    /** How often saved data was asked for. */
    int dataReads;

    /** Test double: the number kept for the fact, if any. */
    @Override
    public OptionalDouble number(String id) {
        dataReads++;
        return numbers.containsKey(id)
                ? OptionalDouble.of(numbers.get(id))
                : OptionalDouble.empty();
    }

    /** Test double: the strings kept for the fact. */
    @Override
    public Set<String> values(String id) {
        dataReads++;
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
