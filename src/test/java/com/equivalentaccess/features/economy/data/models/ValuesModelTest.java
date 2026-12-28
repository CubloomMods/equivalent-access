package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.google.gson.JsonParser;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValuesModel}. */
class ValuesModelTest {
    /** Reads the text as a values file. */
    private static ValuesModel read(String json) {
        return ValuesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Each entry's copper is read. */
        @Test
        void fromJsonReadsEachValue() {
            assertEquals(
                    Map.of("a:b", 1L, "c:d", 8192L),
                    read("{\"values\":{\"a:b\":1,\"c:d\":8192}}").values());
        }

        /** A fraction or a negative number drops only that entry. */
        @Test
        void fromJsonLeavesOutEntriesThatAreNotWholeOrAreNegative() {
            assertEquals(
                    Map.of("no:trade", 0L, "ok:one", 2L),
                    read("{\"values\":{\"no:trade\":0,\"c:d\":-1,\"e:f\":1.5,\"g:h\":\"x\",\"ok:one\":2}}")
                            .values());
        }

        /** A file without values is refused. */
        @Test
        void fromJsonWithoutValuesThrows() {
            assertThrows(RuntimeException.class, () -> read("{}"));
        }

        /** The built-in values count unless the file says no, which needs no list. */
        @Test
        void fromJsonReadsTheBuiltInSwitch() {
            assertTrue(read("{\"values\":{}}").builtInValues());
            assertFalse(read("{\"builtInValues\":false}").builtInValues());
            assertFalse(read("{\"builtInValues\":false}").toOverrides().builtInValues());
        }

        /** The sample written for new packs changes nothing. */
        @Test
        void fromJsonOfTheSampleFileChangesNothing() {
            assertEquals(
                    Map.of(),
                    read(com.equivalentaccess.core.constants.Constants.Value.SAMPLE_VALUES)
                            .values());
        }
    }

    /** Cases for {@code toOverrides()}. */
    @Nested
    @DisplayName("Method toOverrides() behaves correctly")
    class ToOverrides {
        /** Names starting with # are kept as tags. */
        @Test
        void toOverridesSplitsItemsFromTags() {
            ValueOverridesEntity overrides =
                    read("{\"values\":{\"a:b\":3,\"#c:d\":4}}").toOverrides();

            assertEquals(Map.of("a:b", 3L), overrides.items());
            assertEquals(Map.of("c:d", 4L), overrides.tags());
        }

        /** A stand-in is read for items and tags alike. */
        @Test
        void toOverridesKeepsWhatAnItemSellsAs() {
            ValueOverridesEntity overrides =
                    read("{\"values\":{\"a:b\":{\"sells_as\":\"c:d\"},\"#e:f\":{\"sells_as\":\"c:d\"}}}")
                            .toOverrides();

            assertEquals(Map.of("a:b", "c:d"), overrides.sellsAs());
            assertEquals(Map.of(), overrides.items());
        }
    }
}
