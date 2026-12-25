package com.equivalentaccess.shared.config;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JsonResourceSourceTest {
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        @Test
        void readOfAMissingResourceThrows() {
            JsonResourceSource<JsonObject> source =
                    new JsonResourceSource<>("/config/missing.json", root -> root);

            assertThrows(ConfigException.class, source::read);
        }

        @Test
        void readOfABrokenResourceThrows() {
            JsonResourceSource<JsonObject> source =
                    new JsonResourceSource<>("/config/broken.json", root -> root);

            assertThrows(ConfigException.class, source::read);
        }
    }
}
