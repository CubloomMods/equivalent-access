package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JsonResourceDataSource}. */
class JsonResourceDataSourceTest {
    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** A resource that is not in the jar is an error. */
        @Test
        void readOfAMissingResourceThrows() {
            JsonResourceDataSource<JsonObject> source =
                    new JsonResourceDataSource<>("/config/missing.json", root -> root);

            assertThrows(ConfigException.class, source::read);
        }

        /** A resource that is not JSON is an error. */
        @Test
        void readOfABrokenResourceThrows() {
            JsonResourceDataSource<JsonObject> source =
                    new JsonResourceDataSource<>("/config/broken.json", root -> root);

            assertThrows(ConfigException.class, source::read);
        }
    }
}
