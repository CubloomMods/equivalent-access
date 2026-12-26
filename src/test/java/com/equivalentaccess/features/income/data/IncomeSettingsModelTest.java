package com.equivalentaccess.features.income.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IncomeSettingsModel}. */
class IncomeSettingsModelTest {
    /** Reads the text as an income file. */
    private static IncomeSettings parse(String json) {
        return IncomeSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Packs opt in to income. */
        @Test
        void fromJsonDefaultsToNoIncomeOnceASecond() {
            assertEquals(new IncomeSettings(0, 20), parse("{}"));
        }

        /** Existing pack files keep working. */
        @Test
        void fromJsonReadsTheOldSecondsKey() {
            assertEquals(new IncomeSettings(0, 60), parse("{\"intervalSeconds\":3}"));
        }

        /** The newer key wins when both are present. */
        @Test
        void fromJsonPrefersTicksOverTheOldSecondsKey() {
            assertEquals(
                    new IncomeSettings(0, 5), parse("{\"intervalTicks\":5,\"intervalSeconds\":3}"));
        }

        /** An interval of 0 would divide by zero. */
        @Test
        void fromJsonClampsNegativeAndZeroValues() {
            assertEquals(
                    new IncomeSettings(0, 1),
                    parse("{\"baseCoinsPerMinute\":-4,\"intervalTicks\":0}"));
        }
    }
}
