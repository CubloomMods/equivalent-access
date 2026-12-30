package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.ValueEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.shared.config.datasources.ExampleFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValuesModel}. */
class ValuesModelTest {
    /** The text of the file a new config folder gets under this name. */
    private static String shipped(String name) throws ConfigException {
        return ExampleFilesDataSource.shipped(
                        Constants.Config.SHIPPED_EXAMPLES_ROOT, java.util.List.of(name))
                .get(name);
    }

    /** Reads the text as a values file. */
    private static ValuesModel read(String json) {
        return ValuesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Each entry's value is read. */
        @Test
        void fromJsonReadsEachValue() {
            assertEquals(
                    Map.of("a:b", 1L, "c:d", 8192L),
                    values(read("{\"values\":{\"a:b\":1,\"c:d\":8192}}")));
        }

        /** A fraction or a negative number drops only that entry. */
        @Test
        void fromJsonLeavesOutEntriesThatAreNotWholeOrAreNegative() {
            assertEquals(
                    Map.of("no:trade", 0L, "ok:one", 2L),
                    values(
                            read(
                                    "{\"values\":{\"no:trade\":0,\"c:d\":-1,\"e:f\":1.5,\"g:h\":\"x\",\"ok:one\":2}}")));
        }

        /** An object can set the value, what it teaches, or both. */
        @Test
        void fromJsonReadsValueAndLearns() {
            ValuesModel read =
                    read(
                            "{\"values\":{\"a:b\":{\"value\":200,\"learns\":\"c:d\"},"
                                    + "\"a:c\":{\"learns\":false},\"a:d\":{\"value\":5}}}");

            assertEquals(Map.of("a:b", 200L, "a:d", 5L), values(read));
            assertEquals(Map.of("a:b", Optional.of("c:d"), "a:c", Optional.empty()), learns(read));
            assertEquals(List.of(), read.problems());
        }

        /** A bad field drops the whole entry and is reported. */
        @Test
        void fromJsonReportsEachBadObject() {
            List<String> bad =
                    List.of(
                            "{}",
                            "{\"learns\":true}",
                            "{\"learns\":5}",
                            "{\"sells_as\":\"c:d\"}",
                            "{\"value\":-1,\"learns\":\"c:d\"}",
                            "{\"value\":1.5}",
                            "{\"value\":1,\"lerns\":false}",
                            "{\"learns\":null}",
                            "{\"value\":null}");

            for (String entry : bad) {
                ValuesModel read = read("{\"values\":{\"a:b\":" + entry + "}}");

                assertEquals(Map.of(), values(read), entry);
                assertEquals(Map.of(), learns(read), entry);
                assertEquals(1, read.problems().size(), entry);
            }
        }

        /** A tag may have a value and rules, but teaches nothing. */
        @Test
        void fromJsonReadsATagsRulesAndRefusesItsLearns() {
            ValuesModel read =
                    read(
                            "{\"values\":{\"#c:d\":{\"value\":3,\"each\":\"a:e\",\"prices\":{\"x\":1}},"
                                    + "\"#c:f\":{\"learns\":false}}}");

            assertEquals(Map.of("#c:d", 3L), values(read));
            assertEquals(Set.of("#c:d"), read.toOverrides().rules().keySet());
            assertEquals(Map.of("c:d", 3L), values(read.toOverrides().tags()));
            assertEquals(1, read.problems().size());
        }

        /** A value of zero stays zero beside what the item teaches. */
        @Test
        void fromJsonReadsAZeroValueInAnObject() {
            ValuesModel read = read("{\"values\":{\"a:b\":{\"value\":0,\"learns\":\"c:d\"}}}");

            assertEquals(Map.of("a:b", 0L), values(read));
            assertEquals(Map.of("a:b", Optional.of("c:d")), learns(read));
        }

        /** An entry may have rules beside its value, and a bad one says why. */
        @Test
        void fromJsonReadsRulesAndSaysWhyOneIsBad() {
            ValuesModel read =
                    read(
                            "{\"values\":{\"a:b\":{\"value\":5,\"by\":\"a:c\",\"times\":{\"1\":2}},"
                                    + "\"a:d\":{\"by\":\"a:c\"}}}");

            assertEquals(Set.of("a:b"), read.toOverrides().rules().keySet());
            assertEquals(Map.of("a:b", 5L), values(read));
            assertEquals(
                    List.of("left out the value of 'a:d': a rule needs by, and prices or times"),
                    read.problems());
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
        void fromJsonOfTheSampleFileChangesNothing() throws ConfigException {
            assertEquals(Map.of(), values(read(shipped("economy/values.json"))));
        }
    }

    /** The value of each entry that has one. */
    private static Map<String, Long> values(Map<String, ValueEntryEntity> entries) {
        Map<String, Long> result = new HashMap<>();
        entries.forEach((key, entry) -> entry.value().ifPresent(v -> result.put(key, v)));
        return result;
    }

    /** The value of each of the file's entries that has one. */
    private static Map<String, Long> values(ValuesModel model) {
        return values(model.entries());
    }

    /** What each entry that says so teaches, empty for nothing. */
    private static Map<String, Optional<String>> taught(Map<String, ValueEntryEntity> entries) {
        Map<String, Optional<String>> result = new HashMap<>();
        entries.forEach((key, entry) -> entry.learns().ifPresent(l -> result.put(key, l.item())));
        return result;
    }

    /** What each of the file's entries teaches. */
    private static Map<String, Optional<String>> learns(ValuesModel model) {
        return taught(model.entries());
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

            assertEquals(Map.of("a:b", 3L), values(overrides.items()));
            assertEquals(Map.of("c:d", 4L), values(overrides.tags()));
        }

        /** Both kinds of learns reach the overrides. */
        @Test
        void toOverridesKeepsWhatEachItemTeaches() {
            ValueOverridesEntity overrides =
                    read("{\"values\":{\"a:b\":{\"learns\":\"c:d\"},\"a:c\":{\"learns\":false}}}")
                            .toOverrides();

            assertEquals(
                    Map.of("a:b", Optional.of("c:d"), "a:c", Optional.empty()),
                    taught(overrides.items()));
        }
    }
}
