package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EconomyModel}. */
class EconomyModelTest {
    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** An empty file uses the mod's coins. */
        @Test
        void fromJsonWithoutKeysUsesTheDefaultCoins() {
            assertEquals(
                    new EconomyModel(MoneyEntity.DEFAULT),
                    EconomyModel.fromJson(JsonParser.parseString("{}").getAsJsonObject()));
        }
    }
}
