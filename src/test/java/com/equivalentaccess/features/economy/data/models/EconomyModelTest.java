package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EconomyModel}. */
class EconomyModelTest {
    /** Reads the text as an economy file. */
    private static EconomyModel read(String json) {
        return EconomyModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** An empty file sells at 75 and buys at 100. */
        @Test
        void fromJsonWithoutKeysUsesTheDefaults() {
            assertEquals(
                    new EconomyModel(
                            100,
                            75,
                            com.equivalentaccess.features.economy.domain.entities.MoneyEntity
                                    .DEFAULT),
                    read("{}"));
        }

        /** Both percentages are taken from the file. */
        @Test
        void fromJsonReadsBothPercentages() {
            assertEquals(
                    new EconomyModel(
                            120,
                            60,
                            com.equivalentaccess.features.economy.domain.entities.MoneyEntity
                                    .DEFAULT),
                    read("{\"buyPercent\":120,\"sellPercent\":60}"));
        }

        /** A fraction or an absurdly large percentage is refused. */
        @Test
        void fromJsonWithAFractionOrAHugePercentageThrows() {
            assertThrows(ArithmeticException.class, () -> read("{\"buyPercent\":1.5}"));
            assertThrows(IllegalArgumentException.class, () -> read("{\"buyPercent\":10001}"));
        }

        /** A negative sale or a free purchase is refused. */
        @Test
        void fromJsonWithANumberOutOfRangeThrows() {
            assertThrows(IllegalArgumentException.class, () -> read("{\"sellPercent\":-1}"));
            assertThrows(IllegalArgumentException.class, () -> read("{\"buyPercent\":0}"));
        }

        /** The sample written for new packs is accepted. */
        @Test
        void fromJsonOfTheSampleFileIsValid() {
            assertEquals(
                    new EconomySettingsEntity(100, 75),
                    read(com.equivalentaccess.core.constants.Constants.Value.SAMPLE_ECONOMY)
                            .toEntity());
        }
    }
}
