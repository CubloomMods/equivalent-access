package com.equivalentaccess.features.codex.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.codex.domain.AccessSettings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AccessModelTest {
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonWithNothingSetLeavesEveryWayOn() {
            assertEquals(new AccessModel(true, true, true), AccessModel.fromJson(json("{}")));
        }

        @Test
        void fromJsonWithOneWayOffKeepsTheOthersOn() {
            assertEquals(
                    new AccessModel(true, true, false),
                    AccessModel.fromJson(json("{\"key\":false}")));
        }

        @Test
        void fromJsonWithTextInsteadOfTrueOrFalseIsRejected() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> AccessModel.fromJson(json("{\"table\":\"off\"}")));
        }

        @Test
        void fromJsonWithANumberInsteadOfTrueOrFalseIsRejected() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> AccessModel.fromJson(json("{\"key\":0}")));
        }

        @Test
        void fromJsonWithNullIsRejected() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> AccessModel.fromJson(json("{\"tablet\":null}")));
        }
    }

    @Nested
    @DisplayName("Method toEntity() behaves correctly")
    class ToEntity {
        @Test
        void toEntityKeepsEachSwitchInItsPlace() {
            assertEquals(
                    new AccessSettings(false, true, false),
                    new AccessModel(false, true, false).toEntity());
        }
    }
}
