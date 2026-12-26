package com.equivalentaccess.features.codex.shop.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.codex.shop.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.PerMissingPriceEntity;
import com.google.gson.JsonParser;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceModel}. */
class PriceModelTest {

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** A number parses to a fixed price and an object to a scaled one. */
        @Test
        void fromJsonReadsAFixedAndAScaledPrice() {
            Map<String, String> facts = Map.of("water", "p");
            assertEquals(
                    new FixedPriceEntity(5),
                    PriceModel.fromJson("e", JsonParser.parseString("5"), facts).toEntity());
            assertInstanceOf(
                    PerMissingPriceEntity.class,
                    PriceModel.fromJson(
                                    "e",
                                    JsonParser.parseString(
                                            "{\"perMissing\":60,\"fact\":\"water\",\"target\":40}"),
                                    facts)
                            .toEntity());
        }

        /** A scaled price on an undeclared fact or without a rate is refused. */
        @Test
        void fromJsonRefusesAnUndeclaredFactOrAZeroRate() {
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
}
