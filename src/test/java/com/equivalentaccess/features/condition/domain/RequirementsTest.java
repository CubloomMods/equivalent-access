package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

/** Tests of {@link Requirements}. */
class RequirementsTest {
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

    /** Cases for {@code firstUnmet()}. */
    @Nested
    @DisplayName("Method firstUnmet() behaves correctly")
    class FirstUnmetCalls {
        /** An entry without conditions is always available. */
        @Test
        void firstUnmetIsEmptyWithoutConditions() {
            assertEquals("", Requirements.firstUnmet(parse("{}"), new FakeFacts()).orElse(""));
        }

        /** The first unmet requirement is reported. */
        @Test
        void firstUnmetReportsTheFirstInOrder() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water\"}, {\"stat\": \"income\", \"min\": 100}]}");
            FakeFacts facts = new FakeFacts();
            facts.numbers.put("water", 30.0);
            assertEquals(
                    "Reach 100 income to unlock", Requirements.firstUnmet(reqs, facts).orElse(""));
            facts.numbers.put("water", 3.0);
            assertTrue(
                    Requirements.firstUnmet(reqs, facts).orElse("").startsWith("Needs Water 25"));
        }
    }

    /** Cases for {@code firstUnmetBrief()}. */
    @Nested
    @DisplayName("Method firstUnmetBrief() behaves correctly")
    class FirstUnmetBriefCalls {
        /** A met requirement has no brief reason. */
        @Test
        void firstUnmetBriefIsEmptyWithoutConditions() {
            assertEquals("", Requirements.firstUnmetBrief(parse("{}"), new FakeFacts()).orElse(""));
        }

        /** Stat and lacks brief forms. */
        @Test
        void firstUnmetBriefShortensStatAndLacksReasons() {
            FakeFacts facts = new FakeFacts();
            assertEquals(
                    "100 income",
                    Requirements.firstUnmetBrief(
                                    parse("{\"unlock\": {\"stat\": \"income\", \"value\": 100}}"),
                                    facts)
                            .orElse(""));
            facts.lists.put("spells", Set.of("a:x"));
            assertEquals(
                    "Already learned",
                    Requirements.firstUnmetBrief(
                                    parse(
                                            "{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\", \"label\": \"Already learned\"}]}"),
                                    facts)
                            .orElse(""));
        }
    }

    /** Cases for {@code isOwned()}. */
    @Nested
    @DisplayName("Method isOwned() behaves correctly")
    class IsOwnedCalls {
        /** Is owned only reacts to lacks. */
        @Test
        void isOwnedIgnoresOtherUnmetRequirements() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 99, \"label\": \"Water\"}, {\"lacks\": \"spells\", \"value\": \"a:x\"}]}");
            FakeFacts facts = new FakeFacts();
            assertFalse(
                    Requirements.isOwned(reqs, facts),
                    "a missing prerequisite is a lock, not ownership");
            facts.lists.put("spells", Set.of("a:x"));
            assertTrue(Requirements.isOwned(reqs, facts));
        }
    }
}
