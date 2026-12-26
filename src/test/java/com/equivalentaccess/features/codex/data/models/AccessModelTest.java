package com.equivalentaccess.features.codex.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AccessModel}. */
class AccessModelTest {
    /** The text as a JSON object. */
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** A file that says nothing allows every way. */
        @Test
        void fromJsonWithNothingSetLeavesEveryWayOn() {
            assertEquals(new AccessModel(true, true, true), AccessModel.fromJson(json("{}")));
        }

        /** Turning one way off leaves the other two. */
        @Test
        void fromJsonWithOneWayOffKeepsTheOthersOn() {
            assertEquals(
                    new AccessModel(true, true, false),
                    AccessModel.fromJson(json("{\"key\":false}")));
        }

        /** A word where true or false belongs is refused. */
        @Test
        void fromJsonWithTextInsteadOfTrueOrFalseIsRejected() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> AccessModel.fromJson(json("{\"table\":\"off\"}")));
        }

        /** A number where true or false belongs is refused. */
        @Test
        void fromJsonWithANumberInsteadOfTrueOrFalseIsRejected() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> AccessModel.fromJson(json("{\"key\":0}")));
        }

        /** A null where true or false belongs is refused. */
        @Test
        void fromJsonWithNullIsRejected() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> AccessModel.fromJson(json("{\"tablet\":null}")));
        }
    }

    /** Cases for {@code toEntity()}. */
    @Nested
    @DisplayName("Method toEntity() behaves correctly")
    class ToEntity {
        /** Each switch of the file reaches its own setting. */
        @Test
        void toEntityKeepsEachSwitchInItsPlace() {
            assertEquals(
                    new AccessSettingsEntity(false, true, false),
                    new AccessModel(false, true, false).toEntity());
        }
    }
}
