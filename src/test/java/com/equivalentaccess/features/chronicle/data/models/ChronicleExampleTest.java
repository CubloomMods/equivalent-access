package com.equivalentaccess.features.chronicle.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.datasources.DefaultFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests that the shipped {@code chronicle/stories.json} loads. */
class ChronicleExampleTest {
    /** The example as a new config folder gets it. */
    private static JsonObject example() throws ConfigException {
        String text =
                DefaultFilesDataSource.shipped(
                                Constants.Config.SHIPPED_DEFAULTS_ROOT,
                                List.of("chronicle/stories.json"))
                        .get("chronicle/stories.json");
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** The five generators read, none without a limit. */
        @Test
        void fromJsonReadsTheShippedChronicle() throws ConfigException {
            var stories = ChronicleModel.fromJson(example()).stories();

            assertEquals(5, stories.size());
            assertEquals(List.of(), stories.stream().filter(h -> h.maxOwned().isEmpty()).toList());
        }
    }
}
