package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

/** Tests of {@link MinimumRequirement}. */
class MinimumRequirementTest {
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
        /** Every reason has a brief form for narrow places. */
        @Test
        void unmetGivesASentenceAndABriefForm() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\", \"short\": \"Water\"}]}");
            assertEquals(
                    "Water 25", Requirements.firstUnmetBrief(reqs, new FakeFacts()).orElse(""));
            assertTrue(
                    Requirements.firstUnmet(reqs, new FakeFacts())
                            .orElse("")
                            .startsWith("Needs Water proficiency 25"),
                    "the sentence stays available");
        }

        /** A numeric fact must reach its minimum. */
        @Test
        void unmetClearsExactlyAtTheMinimum() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\"}]}");
            FakeFacts facts = new FakeFacts();
            facts.numbers.put("water", 12.4);
            assertEquals(
                    "Needs Water proficiency 25 (you have 12.4)",
                    Requirements.firstUnmet(reqs, facts).orElse(""));
            facts.numbers.put("water", 25.0);
            assertEquals(
                    "",
                    Requirements.firstUnmet(reqs, facts).orElse(""),
                    "exactly the minimum is enough");
        }

        /** Missing data counts as zero not as an error. */
        @Test
        void unmetCountsMissingDataAsZero() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water\"}]}");
            assertEquals(
                    "Needs Water 25 (you have 0)",
                    Requirements.firstUnmet(reqs, new FakeFacts()).orElse(""));
        }
    }
}
