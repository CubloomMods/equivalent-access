package com.equivalentaccess.features.codex.shop.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.math.BigInteger;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PerMissingPriceEntity}. */
class PerMissingPriceEntityTest {
    /** Forty, plus sixty for each missing level. */
    private static final PriceEntity KNOWLEDGE = new PerMissingPriceEntity("water", 40, 60);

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
        /** The price is what is missing times the rate. */
        @Test
        void ofChargesTheRateForEachMissingUnit() {
            assertEquals(60 * 12, KNOWLEDGE.of(with(28.0)));
        }

        /** Missing data counts as nothing owned. */
        @Test
        void ofCountsMissingDataAsZero() {
            assertEquals(60 * 40, KNOWLEDGE.of(with(null)));
        }

        /** Part of a point is rounded up. */
        @Test
        void ofRoundsAPartialUnitUp() {
            assertEquals(60 * 11 + 6, KNOWLEDGE.of(with(28.9))); // 11.1 missing = 666
        }

        /** Floating point noise does not add a copper. */
        @Test
        void ofIgnoresFloatingPointNoise() {
            assertEquals(720, KNOWLEDGE.of(with(28.0 + 1e-13)));
        }

        /** Nothing missing costs nothing. */
        @Test
        void ofIsFreeWhenNothingIsMissing() {
            assertEquals(0, KNOWLEDGE.of(with(40.0)));
            assertEquals(0, KNOWLEDGE.of(with(75.0)));
        }

        /** A tiny amount still costs at least one copper. */
        @Test
        void ofChargesAtLeastOneCopper() {
            assertEquals(1, new PerMissingPriceEntity("water", 40, 0.001).of(with(39.0)));
        }
    }
}
