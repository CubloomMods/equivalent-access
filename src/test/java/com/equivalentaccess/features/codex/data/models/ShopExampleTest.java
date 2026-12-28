package com.equivalentaccess.features.codex.data.models;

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

/** Tests that the shipped {@code shops/general.json} loads. */
class ShopExampleTest {
    /** The example as a new config folder gets it. */
    private static JsonObject example() throws ConfigException {
        String text =
                ExampleFilesDataSource.withShipped(
                                Map.of(),
                                Constants.Config.SHIPPED_EXAMPLES_ROOT,
                                List.of("shops/general.json"))
                        .get("shops/general.json");
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Every entry reads, in a category the shop has. */
        @Test
        void fromJsonReadsTheShippedShop() throws ConfigException {
            ShopModel shop = ShopModel.fromJson(example());

            assertEquals(6, shop.entries().size());
            var categories = shop.categories().stream().map(ShopCategoryModel::id).toList();
            assertEquals(
                    List.of(),
                    shop.entries().stream()
                            .filter(e -> !categories.contains(e.category().orElse("")))
                            .toList());
        }
    }
}
