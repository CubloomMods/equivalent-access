package com.equivalentaccess.features.economy.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.money.domain.Copper;
import com.equivalentaccess.features.economy.value.domain.ShippedValues;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonResourceSource;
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

/** Tests of {@link DefaultValuesModel}. */
class DefaultValuesModelTest {
    /** Reads the text as the shipped values file. */
    private static ShippedValues read(String json) {
        return DefaultValuesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Prices, followers and stand-ins are each read. */
        @Test
        void fromJsonReadsPricesFollowersAndWhatSellsAsAnother() {
            ShippedValues read =
                    read("{\"values\":{\"a:b\":2,\"a:c\":\"a:b\",\"a:d\":{\"sells_as\":\"a:b\"}}}");

            assertEquals(Map.of("a:b", Copper.of(2)), read.values());
            assertEquals(Map.of("a:c", "a:b"), read.follows());
            assertEquals(Map.of("a:d", "a:b"), read.sellsAs());
        }

        /** A value with a fraction is refused. */
        @Test
        void fromJsonOfAFractionalValueThrows() {
            assertThrows(ArithmeticException.class, () -> read("{\"values\":{\"a:b\":1.5}}"));
        }

        /** The values the mod ships can be read. */
        @Test
        void fromJsonOfTheShippedFileReadsItsAnchors() throws ConfigException {
            Map<String, Copper> values =
                    new JsonResourceSource<>(
                                    Constants.Value.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                            .read()
                            .values();

            assertEquals(Copper.of(1), values.get("minecraft:cobblestone"));
            assertEquals(Copper.of(30), values.get("minecraft:raw_iron"));
            assertEquals(Copper.of(500), values.get("minecraft:diamond"));
            assertTrue(values.values().stream().noneMatch(Copper::isZero));
        }

        /** No item is listed twice in the shipped file. */
        @Test
        void fromJsonOfTheShippedFileHasNoItemTwice() throws IOException {
            Set<String> seen = new HashSet<>();
            try (JsonReader reader =
                    new JsonReader(
                            new InputStreamReader(
                                    getClass().getResourceAsStream(Constants.Value.DEFAULT_VALUES),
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
