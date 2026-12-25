package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.ValueConstants;
import com.equivalentaccess.features.value.domain.ShippedValues;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonResourceSource;
import com.equivalentaccess.shared.money.Copper;
import com.google.gson.JsonParser;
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
    private static ShippedValues read(String json) {
        return DefaultValuesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonReadsPricesFollowersAndWhatSellsAsAnother() {
            ShippedValues read =
                    read("{\"values\":{\"a:b\":2,\"a:c\":\"a:b\",\"a:d\":{\"sells_as\":\"a:b\"}}}");

            assertEquals(Map.of("a:b", Copper.of(2)), read.values());
            assertEquals(Map.of("a:c", "a:b"), read.follows());
            assertEquals(Map.of("a:d", "a:b"), read.sellsAs());
        }

        @Test
        void fromJsonOfAFractionalValueThrows() {
            assertThrows(ArithmeticException.class, () -> read("{\"values\":{\"a:b\":1.5}}"));
        }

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
