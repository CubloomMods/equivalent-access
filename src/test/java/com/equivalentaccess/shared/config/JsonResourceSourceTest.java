package com.equivalentaccess.shared.config;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JsonResourceSource}. */
class JsonResourceSourceTest {
    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** A resource that is not in the jar is an error. */
        @Test
        void readOfAMissingResourceThrows() {
            JsonResourceSource<JsonObject> source =
                    new JsonResourceSource<>("/config/missing.json", root -> root);

            assertThrows(ConfigException.class, source::read);
        }

        /** A resource that is not JSON is an error. */
        @Test
        void readOfABrokenResourceThrows() {
            JsonResourceSource<JsonObject> source =
                    new JsonResourceSource<>("/config/broken.json", root -> root);

            assertThrows(ConfigException.class, source::read);
        }
    }
}
