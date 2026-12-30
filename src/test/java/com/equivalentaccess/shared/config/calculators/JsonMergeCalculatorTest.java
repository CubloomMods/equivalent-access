package com.equivalentaccess.shared.config.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of putting config layers together. */
class JsonMergeCalculatorTest {
    /** An object written as text. */
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** The layers merged, lowest first. */
    private static Optional<JsonObject> merge(String... layers) {
        return JsonMergeCalculator.merge(
                Arrays.stream(layers).map(JsonMergeCalculatorTest::json).toList());
    }

    /** Cases for {@code merge()}. */
    @Nested
    @DisplayName("Method merge() behaves correctly")
    class Merge {
        /** Nothing in, nothing out. */
        @Test
        void mergeGivesNothingWithoutLayers() {
            assertTrue(JsonMergeCalculator.merge(java.util.List.of()).isEmpty());
        }

        /** Objects keep what the upper layer does not name. */
        @Test
        void mergeKeepsAndOverridesFieldsByKey() {
            assertEquals(
                    json("{\"a\":1,\"m\":{\"x\":3,\"y\":2}}"),
                    merge("{\"a\":1,\"m\":{\"x\":1,\"y\":2}}", "{\"m\":{\"x\":3}}").orElseThrow());
        }

        /** A change of one field keeps the rest of the entry. */
        @Test
        void mergeChangesOneFieldOfAnEntryAndAddsNewOnes() {
            assertEquals(
                    json("{\"e\":[{\"id\":\"a\",\"p\":2,\"n\":9},{\"id\":\"b\"},{\"id\":\"c\"}]}"),
                    merge(
                                    "{\"e\":[{\"id\":\"a\",\"p\":1,\"n\":9},{\"id\":\"b\"}]}",
                                    "{\"e\":[{\"id\":\"c\"},{\"id\":\"a\",\"p\":2}]}")
                            .orElseThrow());
        }

        /** A milestone is named by its name and a tier by the count it starts at. */
        @Test
        void mergeNamesMilestonesByNameAndTiersByCount() {
            assertEquals(
                    json(
                            "{\"milestones\":[{\"name\":\"H\",\"kills\":30}],"
                                    + "\"tiers\":[{\"at\":10,\"percent\":50}]}"),
                    merge(
                                    "{\"milestones\":[{\"name\":\"H\",\"kills\":50},{\"name\":\"S\"}],"
                                            + "\"tiers\":[{\"at\":10,\"percent\":25},{\"at\":20}]}",
                                    "{\"milestones\":[{\"name\":\"H\",\"kills\":30},"
                                            + "{\"name\":\"S\",\"remove\":true}],"
                                            + "\"tiers\":[{\"at\":10,\"percent\":50},"
                                            + "{\"at\":20,\"remove\":true}]}")
                            .orElseThrow());
        }

        /** A compass is named by its structure. */
        @Test
        void mergeNamesAnEntryWithoutAnIdByItsStructure() {
            assertEquals(
                    json("{\"places\":[{\"structure\":\"s\",\"price\":2}]}"),
                    merge(
                                    "{\"places\":[{\"structure\":\"s\",\"price\":1}]}",
                                    "{\"places\":[{\"structure\":\"s\",\"price\":2}]}")
                            .orElseThrow());
        }

        /** A rank of the same name gains the upper skills. */
        @Test
        void mergeGoesIntoAnEntryThatHoldsEntries() {
            assertEquals(
                    json(
                            "{\"ranks\":[{\"id\":\"r\",\"name\":\"R\",\"skills\":[{\"id\":\"a\"},{\"id\":\"b\"}]}]}"),
                    merge(
                                    "{\"ranks\":[{\"id\":\"r\",\"name\":\"R\",\"skills\":[{\"id\":\"a\"}]}]}",
                                    "{\"ranks\":[{\"id\":\"r\",\"skills\":[{\"id\":\"b\"}]}]}")
                            .orElseThrow());
        }

        /** Lists of plain values have no names to merge by. */
        @Test
        void mergeReplacesAListWithoutNames() {
            assertEquals(
                    json("{\"hide\":[\"b\"]}"),
                    merge("{\"hide\":[\"a\"]}", "{\"hide\":[\"b\"]}").orElseThrow());
        }

        /** An empty list is how a whole list is cleared, and a later layer fills it again. */
        @Test
        void mergeEmptiesAListUnderAnEmptyList() {
            assertEquals(
                    json("{\"e\":[]}"),
                    merge("{\"e\":[{\"id\":\"a\"}]}", "{\"e\":[]}").orElseThrow());
            assertEquals(
                    json("{\"e\":[{\"id\":\"b\"}]}"),
                    merge(
                                    "{\"e\":[{\"id\":\"a\"}]}",
                                    "{\"e\":[]}",
                                    "{\"e\":[{\"id\":\"b\"},{\"id\":\"z\",\"remove\":true}]}")
                            .orElseThrow());
        }

        /** An entry or a key can be taken out. */
        @Test
        void mergeTakesOutWhatIsMarkedRemove() {
            assertEquals(
                    json("{\"e\":[{\"id\":\"b\"}],\"m\":{}}"),
                    merge(
                                    "{\"e\":[{\"id\":\"a\"},{\"id\":\"b\"}],\"m\":{\"k\":{\"v\":1}}}",
                                    "{\"e\":[{\"id\":\"a\",\"remove\":true},{\"id\":\"z\",\"remove\":true}],"
                                            + "\"m\":{\"k\":{\"remove\":true}}}")
                            .orElseThrow());
        }

        /** A layer can take out what it added itself. */
        @Test
        void mergeTakesOutAnEntryAddedByTheSameLayer() {
            assertEquals(
                    json("{\"e\":[{\"id\":\"b\"}]}"),
                    merge("{\"e\":[{\"id\":\"a\"},{\"id\":\"b\"},{\"id\":\"a\",\"remove\":true}]}")
                            .orElseThrow());
        }

        /** A whole file can be taken out, and written again by a higher layer. */
        @Test
        void mergeTakesOutAWholeFile() {
            assertTrue(merge("{\"a\":1}", "{\"remove\":true}").isEmpty());
            assertEquals(
                    json("{\"b\":2}"),
                    merge("{\"a\":1}", "{\"remove\":true}", "{\"b\":2}").orElseThrow());
        }

        /** A file can drop what is below it and say what it wants instead. */
        @Test
        void mergeStartsOverWithTheRestOfARemovingLayer() {
            assertEquals(
                    json("{\"b\":2}"),
                    merge("{\"a\":1}", "{\"remove\":true,\"b\":2}").orElseThrow());
        }

        /** A compass is taken out by its structure, and a new boss milestone goes last. */
        @Test
        void mergeTakesOutByStructureAndAddsANewNamedEntry() {
            assertEquals(
                    json(
                            "{\"places\":[],"
                                    + "\"bossMilestones\":[{\"name\":\"C\"},{\"name\":\"D\"}]}"),
                    merge(
                                    "{\"places\":[{\"structure\":\"s\"}],"
                                            + "\"bossMilestones\":[{\"name\":\"C\"}]}",
                                    "{\"places\":[{\"structure\":\"s\",\"remove\":true}],"
                                            + "\"bossMilestones\":[{\"name\":\"D\"}]}")
                            .orElseThrow());
        }

        /** Twins of one file are left for the reader to report. */
        @Test
        void mergeKeepsTwoEntriesOfOneNameInOneLayer() {
            assertEquals(
                    2,
                    merge("{\"e\":[{\"id\":\"a\"},{\"id\":\"a\"}]}")
                            .orElseThrow()
                            .getAsJsonArray("e")
                            .size());
        }
    }
}
