package com.equivalentaccess.features.estate.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.datasources.ExampleFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests that the shipped {@code estate.json} loads. */
class EstateExampleTest {
    /** The example as a new config folder gets it. */
    private static JsonObject example() throws ConfigException {
        String text =
                ExampleFilesDataSource.withShipped(
                                Map.of(),
                                Constants.Config.SHIPPED_EXAMPLES_ROOT,
                                List.of("estate.json"))
                        .get("estate.json");
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** The five generators read, none without a limit. */
        @Test
        void fromJsonReadsTheShippedEstate() throws ConfigException {
            var holdings = EstateModel.fromJson(example()).holdings();

            assertEquals(5, holdings.size());
            assertEquals(List.of(), holdings.stream().filter(h -> h.maxOwned().isEmpty()).toList());
        }
    }
}
