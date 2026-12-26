package com.equivalentaccess.features.codex.shop.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.math.BigInteger;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link FixedPriceEntity}. */
class FixedPriceEntityTest {
    /** Facts that hold one number, or none. */
    private static FactGateway with(Double value) {
        return new FactGateway() {
            /** The value the test gives. */
            @Override
            public OptionalDouble number(String id) {
                return value == null ? OptionalDouble.empty() : OptionalDouble.of(value);
            }

            /** No lists. */
            @Override
            public Set<String> values(String id) {
                return Set.of();
            }

            /** A fixed statistic. */
            @Override
            public BigInteger stat(String stat) {
                return BigInteger.ZERO;
            }

            /** Plain wording. */
            @Override
            public String describeStat(String stat, long value) {
                return stat;
            }

            /** Plain wording. */
            @Override
            public String describeStatBrief(String stat, long value) {
                return stat;
            }
        };
    }

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class OfCalls {
        /** A fixed price is the same for everyone. */
        @Test
        void ofReturnsTheSameAmountForEveryone() {
            assertEquals(300, new FixedPriceEntity(300).of(with(5.0)));
        }
    }
}
