package com.equivalentaccess.features.economy.condition.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link KnownRequirementEntity}. */
class KnownRequirementEntityTest {
    /** The data paths the test entries may name. */
    private static final Map<String, String> FACTS =
            Map.of("water", "a.b.water", "spells", "a.b.spells");

    /** The requirements of an entry written as JSON. */
    private static List<RequirementEntity> parse(String entry) {
        JsonObject json = JsonParser.parseString(entry).getAsJsonObject();
        return RequirementModel.fromEntry("test_entry", json, FACTS).stream()
                .map(RequirementModel::toEntity)
                .toList();
    }

    /** Cases for {@code unmet()}. */
    @Nested
    @DisplayName("Method unmet() behaves correctly")
    class UnmetCalls {
        /** Known has an explicit or a default brief form. */
        @Test
        void unmetUsesTheGivenOrDefaultBriefForm() {
            var explicit =
                    parse(
                            "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:x\", \"a:y\"], \"label\": \"Elementary Water spells\", \"short\": \"Know 2 Elem.\"}]}");
            assertEquals(
                    "Know 2 Elem.",
                    RequirementsCalculator.firstUnmetBrief(explicit, new FakeFacts()).orElse(""));
            var implicit =
                    parse(
                            "{\"requires\": [{\"known\": \"spells\", \"count\": 3, \"of\": [\"a:x\", \"a:y\"], \"label\": \"spells\"}]}");
            assertEquals(
                    "Know 2",
                    RequirementsCalculator.firstUnmetBrief(implicit, new FakeFacts()).orElse(""),
                    "never asks for more than exists, even in brief");
        }

        /** Known requires enough of the listed values. */
        @Test
        void unmetCountsOnlyListedValues() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:x\", \"a:y\", \"a:z\"], \"label\": \"Elementary Water spells\"}]}");
            FakeFacts facts = new FakeFacts();
            assertEquals(
                    "Needs 2 Elementary Water spells (you know 0)",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
            facts.lists.put("spells", Set.of("a:x", "other:thing"));
            assertEquals(
                    "Needs 2 Elementary Water spells (you know 1)",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""),
                    "values outside the list do not count");
            facts.lists.put("spells", Set.of("a:x", "a:z"));
            assertEquals("", RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
        }

        /** Known never demands more than exists. */
        @Test
        void unmetNeverAsksForMoreThanTheListHas() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:only\"], \"label\": \"spells\"}]}");
            FakeFacts facts = new FakeFacts();
            assertFalse(RequirementsCalculator.firstUnmet(reqs, facts).orElse("").isEmpty());
            facts.lists.put("spells", Set.of("a:only"));
            assertEquals(
                    "",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""),
                    "a school with one spell per rank needs just that one");
        }

        /** Known with nothing to know is always met. */
        @Test
        void unmetIsNeverSetForAnEmptyList() {
            assertEquals(
                    "",
                    RequirementsCalculator.firstUnmet(
                                    parse(
                                            "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [], \"label\": \"x\"}]}"),
                                    new FakeFacts())
                            .orElse(""));
        }
    }
}
