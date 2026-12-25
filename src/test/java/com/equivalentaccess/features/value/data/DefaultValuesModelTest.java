package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.ValueConstants;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonResourceSource;
import com.equivalentaccess.shared.money.Copper;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DefaultValuesModelTest {
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonOfTheShippedFileReadsItsAnchors() throws ConfigException {
            Map<String, Copper> values =
                    new JsonResourceSource<>(
                                    ValueConstants.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                            .read()
                            .values();

            assertEquals(Copper.of(1), values.get("minecraft:cobblestone"));
            assertEquals(Copper.of(30), values.get("minecraft:raw_iron"));
            assertEquals(Copper.of(500), values.get("minecraft:diamond"));
            assertTrue(values.values().stream().noneMatch(Copper::isZero));
        }

        @Test
        void fromJsonOfTheShippedFileHasNoItemTwice() throws IOException {
            Set<String> seen = new HashSet<>();
            try (JsonReader reader =
                    new JsonReader(
                            new InputStreamReader(
                                    getClass().getResourceAsStream(ValueConstants.DEFAULT_VALUES),
                                    StandardCharsets.UTF_8))) {
                reader.beginObject();
                reader.nextName();
                reader.beginObject();
                while (reader.hasNext()) {
                    String id = reader.nextName();
                    assertTrue(seen.add(id), id);
                    reader.skipValue();
                }
            }
        }
    }
}
