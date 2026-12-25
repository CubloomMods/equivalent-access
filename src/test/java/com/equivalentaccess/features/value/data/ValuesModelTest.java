package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.value.domain.ValueOverrides;
import com.google.gson.JsonParser;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ValuesModelTest {
    private static ValuesModel read(String json) {
        return ValuesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonReadsEachValue() {
            assertEquals(
                    Map.of("a:b", 1L, "c:d", 8192L),
                    read("{\"values\":{\"a:b\":1,\"c:d\":8192}}").values());
        }

        @Test
        void fromJsonLeavesOutEntriesThatAreNotWholeOrAreNegative() {
            assertEquals(
                    Map.of("no:trade", 0L, "ok:one", 2L),
                    read("{\"values\":{\"no:trade\":0,\"c:d\":-1,\"e:f\":1.5,\"g:h\":\"x\",\"ok:one\":2}}")
                            .values());
        }

        @Test
        void fromJsonWithoutValuesThrows() {
            assertThrows(RuntimeException.class, () -> read("{}"));
        }

        @Test
        void fromJsonOfTheSampleFileChangesNothing() {
            assertEquals(
                    Map.of(),
                    read(com.equivalentaccess.core.constants.ValueConstants.SAMPLE_VALUES)
                            .values());
        }
    }

    @Nested
    @DisplayName("Method toOverrides() behaves correctly")
    class ToOverrides {
        @Test
        void toOverridesSplitsItemsFromTags() {
            ValueOverrides overrides = read("{\"values\":{\"a:b\":3,\"#c:d\":4}}").toOverrides();

            assertEquals(Map.of("a:b", 3L), overrides.items());
            assertEquals(Map.of("c:d", 4L), overrides.tags());
        }

        @Test
        void toOverridesKeepsWhatAnItemSellsAs() {
            ValueOverrides overrides =
                    read("{\"values\":{\"a:b\":{\"sells_as\":\"c:d\"},\"#e:f\":{\"sells_as\":\"c:d\"}}}")
                            .toOverrides();

            assertEquals(Map.of("a:b", "c:d"), overrides.sellsAs());
            assertEquals(Map.of(), overrides.items());
        }
    }
}
