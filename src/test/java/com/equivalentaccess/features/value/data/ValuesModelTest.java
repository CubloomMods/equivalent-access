package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.shared.money.Copper;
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
                    Map.of("a:b", Copper.of(1), "c:d", Copper.of(8192)),
                    read("{\"values\":{\"a:b\":1,\"c:d\":8192}}").values());
        }

        @Test
        void fromJsonLeavesOutEntriesThatAreNotWholeAndPositive() {
            assertEquals(
                    Map.of("ok:one", Copper.of(2)),
                    read("{\"values\":{\"a:b\":0,\"c:d\":-1,\"e:f\":1.5,\"g:h\":\"x\",\"ok:one\":2}}")
                            .values());
        }

        @Test
        void fromJsonWithoutValuesThrows() {
            assertThrows(RuntimeException.class, () -> read("{}"));
        }

        @Test
        void fromJsonOfTheSampleFileKeepsEveryEntry() {
            assertEquals(
                    69,
                    read(com.equivalentaccess.core.constants.ValueConstants.SAMPLE_VALUES)
                            .values()
                            .size());
        }
    }
}
