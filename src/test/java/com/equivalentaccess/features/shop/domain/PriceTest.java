package com.equivalentaccess.features.shop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.shop.data.PriceModel;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PriceTest {
    static FactSource with(Double value) {
        return new FactSource() {
            @Override
            public OptionalDouble number(String id) {
                return value == null ? OptionalDouble.empty() : OptionalDouble.of(value);
            }

            @Override
            public Set<String> values(String id) {
                return Set.of();
            }

            @Override
            public BigInteger stat(String stat) {
                return BigInteger.ZERO;
            }

            @Override
            public String describeStat(String stat, long value) {
                return stat;
            }

            @Override
            public String describeStatBrief(String stat, long value) {
                return stat;
            }
        };
    }

    static final Price KNOWLEDGE = new PerMissingPrice("water", 40, 60);

    @Test
    void aFixedPriceIsTheSameForEveryone() {
        assertEquals(300, new FixedPrice(300).of(with(5.0)));
    }

    @Test
    void thePriceIsWhatIsMissingTimesTheRate() {
        assertEquals(60 * 12, KNOWLEDGE.of(with(28.0)));
    }

    @Test
    void missingDataCountsAsNothingOwned() {
        assertEquals(60 * 40, KNOWLEDGE.of(with(null)));
    }

    @Test
    void partOfAPointIsRoundedUp() {
        assertEquals(60 * 11 + 6, KNOWLEDGE.of(with(28.9))); // 11.1 missing = 666
    }

    @Test
    void floatingPointNoiseDoesNotAddAnEmc() {
        assertEquals(720, KNOWLEDGE.of(with(28.0 + 1e-13)));
    }

    @Test
    void nothingMissingCostsNothing() {
        assertEquals(0, KNOWLEDGE.of(with(40.0)));
        assertEquals(0, KNOWLEDGE.of(with(75.0)));
    }

    @Test
    void aTinyAmountStillCostsAtLeastOneEmc() {
        assertEquals(1, new PerMissingPrice("water", 40, 0.001).of(with(39.0)));
    }

    @Test
    void aNumberParsesToAFixedPriceAndAnObjectToAScaledOne() {
        Map<String, String> facts = Map.of("water", "p");
        assertEquals(
                new FixedPrice(5),
                PriceModel.fromJson("e", JsonParser.parseString("5"), facts).toEntity());
        assertInstanceOf(
                PerMissingPrice.class,
                PriceModel.fromJson(
                                "e",
                                JsonParser.parseString(
                                        "{\"perMissing\":60,\"fact\":\"water\",\"target\":40}"),
                                facts)
                        .toEntity());
    }

    @Test
    void aScaledPriceOnAnUndeclaredFactOrWithoutARateIsRefused() {
        Map<String, String> facts = Map.of("water", "p");
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        PriceModel.fromJson(
                                "e",
                                JsonParser.parseString(
                                        "{\"perMissing\":60,\"fact\":\"ghost\",\"target\":40}"),
                                facts));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        PriceModel.fromJson(
                                "e",
                                JsonParser.parseString(
                                        "{\"perMissing\":0,\"fact\":\"water\",\"target\":40}"),
                                facts));
    }
}
