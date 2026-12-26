package com.equivalentaccess.features.surveyor.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.surveyor.domain.LocatorSettings;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link LocatorSettingsModel}. */
class LocatorSettingsModelTest {
    /** Reads the text as a locator file. */
    private static LocatorSettings parse(String json) {
        return LocatorSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** An empty file must be usable. */
        @Test
        void fromJsonDefaultsToFreeSearchingOverOneHundredChunks() {
            assertEquals(new LocatorSettings(0, 100), parse("{}"));
        }

        /** Negative costs would pay the player. */
        @Test
        void fromJsonClampsTheCostAndRadius() {
            assertEquals(
                    new LocatorSettings(0, 1), parse("{\"cost\":-1,\"searchRadiusChunks\":0}"));
        }
    }
}
