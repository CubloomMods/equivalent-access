package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.equivalentaccess.features.condition.data.RequirementModel;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link KnownRequirement}. */
class KnownRequirementTest {
    private static final Map<String, String> FACTS =
            Map.of("water", "a.b.water", "spells", "a.b.spells");

    private static List<Requirement> parse(String entry) {
        JsonObject json = JsonParser.parseString(entry).getAsJsonObject();
        return RequirementModel.fromEntry("test_entry", json, FACTS).stream()
                .map(RequirementModel::toEntity)
                .toList();
    }

    private static final class FakeFacts implements FactSource {
        private final Map<String, Double> numbers = new HashMap<>();
        private final Map<String, Set<String>> lists = new HashMap<>();
        private final Map<String, Long> stats = new HashMap<>();

        /** Test double: the number kept for the fact, if any. */
        @Override
        public OptionalDouble number(String id) {
            return numbers.containsKey(id)
                    ? OptionalDouble.of(numbers.get(id))
                    : OptionalDouble.empty();
        }

        /** Test double: the strings kept for the fact. */
        @Override
        public Set<String> values(String id) {
            return lists.getOrDefault(id, Set.of());
        }

        /** Test double: the statistic kept, 0 when not set. */
        @Override
        public BigInteger stat(String stat) {
            return BigInteger.valueOf(stats.getOrDefault(stat, 0L));
        }

        /** Test double wording of a statistic. */
        @Override
        public String describeStat(String stat, long value) {
            return value + " " + stat;
        }

        /** Test double wording of a statistic. */
        @Override
        public String describeStatBrief(String stat, long value) {
            return value + " " + stat;
        }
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
                    Requirements.firstUnmetBrief(explicit, new FakeFacts()).orElse(""));
            var implicit =
                    parse(
                            "{\"requires\": [{\"known\": \"spells\", \"count\": 3, \"of\": [\"a:x\", \"a:y\"], \"label\": \"spells\"}]}");
            assertEquals(
                    "Know 2",
                    Requirements.firstUnmetBrief(implicit, new FakeFacts()).orElse(""),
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
                    Requirements.firstUnmet(reqs, facts).orElse(""));
            facts.lists.put("spells", Set.of("a:x", "other:thing"));
            assertEquals(
                    "Needs 2 Elementary Water spells (you know 1)",
                    Requirements.firstUnmet(reqs, facts).orElse(""),
                    "values outside the list do not count");
            facts.lists.put("spells", Set.of("a:x", "a:z"));
            assertEquals("", Requirements.firstUnmet(reqs, facts).orElse(""));
        }

        /** Known never demands more than exists. */
        @Test
        void unmetNeverAsksForMoreThanTheListHas() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:only\"], \"label\": \"spells\"}]}");
            FakeFacts facts = new FakeFacts();
            assertFalse(Requirements.firstUnmet(reqs, facts).orElse("").isEmpty());
            facts.lists.put("spells", Set.of("a:only"));
            assertEquals(
                    "",
                    Requirements.firstUnmet(reqs, facts).orElse(""),
                    "a school with one spell per rank needs just that one");
        }

        /** Known with nothing to know is always met. */
        @Test
        void unmetIsNeverSetForAnEmptyList() {
            assertEquals(
                    "",
                    Requirements.firstUnmet(
                                    parse(
                                            "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [], \"label\": \"x\"}]}"),
                                    new FakeFacts())
                            .orElse(""));
        }
    }
}
