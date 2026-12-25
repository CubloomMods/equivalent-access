package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.value.domain.EconomySettings;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EconomyModelTest {
    private static EconomyModel read(String json) {
        return EconomyModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonWithoutKeysUsesTheDefaults() {
            assertEquals(new EconomyModel(100, 75), read("{}"));
        }

        @Test
        void fromJsonReadsBothPercentages() {
            assertEquals(
                    new EconomyModel(120, 60), read("{\"buyPercent\":120,\"sellPercent\":60}"));
        }

        @Test
        void fromJsonWithAFractionOrAHugePercentageThrows() {
            assertThrows(ArithmeticException.class, () -> read("{\"buyPercent\":1.5}"));
            assertThrows(IllegalArgumentException.class, () -> read("{\"buyPercent\":10001}"));
        }

        @Test
        void fromJsonWithANumberOutOfRangeThrows() {
            assertThrows(IllegalArgumentException.class, () -> read("{\"sellPercent\":-1}"));
            assertThrows(IllegalArgumentException.class, () -> read("{\"buyPercent\":0}"));
        }

        @Test
        void fromJsonOfTheSampleFileIsValid() {
            assertEquals(
                    new EconomySettings(100, 75),
                    read(com.equivalentaccess.core.constants.ValueConstants.SAMPLE_ECONOMY)
                            .toEntity());
        }
    }
}
