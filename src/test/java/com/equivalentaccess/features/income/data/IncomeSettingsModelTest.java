package com.equivalentaccess.features.income.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class IncomeSettingsModelTest {
    private static IncomeSettings parse(String json) {
        return IncomeSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonDefaultsToNoIncomeOnceASecond() {
            assertEquals(new IncomeSettings(0, 20), parse("{}"));
        }

        @Test
        void fromJsonReadsTheOldSecondsKey() {
            assertEquals(new IncomeSettings(0, 60), parse("{\"intervalSeconds\":3}"));
        }

        @Test
        void fromJsonPrefersTicksOverTheOldSecondsKey() {
            assertEquals(
                    new IncomeSettings(0, 5), parse("{\"intervalTicks\":5,\"intervalSeconds\":3}"));
        }

        @Test
        void fromJsonClampsNegativeAndZeroValues() {
            assertEquals(
                    new IncomeSettings(0, 1),
                    parse("{\"baseEmcPerMinute\":-4,\"intervalTicks\":0}"));
        }
    }
}
