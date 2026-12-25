package com.equivalentaccess.features.locator.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.locator.domain.LocatorSettings;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LocatorSettingsModelTest {
    private static LocatorSettings parse(String json) {
        return LocatorSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonDefaultsToFreeSearchingOverOneHundredChunks() {
            assertEquals(new LocatorSettings(0, 100), parse("{}"));
        }

        @Test
        void fromJsonClampsTheCostAndRadius() {
            assertEquals(
                    new LocatorSettings(0, 1), parse("{\"emcCost\":-1,\"searchRadiusChunks\":0}"));
        }
    }
}
