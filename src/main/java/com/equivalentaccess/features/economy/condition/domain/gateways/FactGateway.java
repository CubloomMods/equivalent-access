package com.equivalentaccess.features.economy.condition.domain.gateways;

import java.math.BigInteger;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * What a requirement can ask about a player. Implemented by the game adapter (PlayerFacts) and by
 * fakes in tests.
 */
public interface FactGateway {
    /**
     * Numeric value of a fact (a number found at the fact's data path), empty when the data is not
     * there.
     */
    OptionalDouble number(String factId);

    /**
     * Strings of a list fact (e.g. known spells); empty when the list is absent, which is how empty
     * lists are saved.
     */
    Set<String> values(String factId);

    /** One of Equivalent Access's own statistics: coins, income, holdings, earned. */
    BigInteger stat(String stat);

    /** Wording of a statistic value for a sentence. */
    String describeStat(String stat, long value);

    /** The same as a few characters, e.g. "100 coins/min". */
    String describeStatBrief(String stat, long value);
}
