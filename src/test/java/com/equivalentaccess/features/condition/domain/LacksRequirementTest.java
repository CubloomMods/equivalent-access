package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

/** Tests of {@link LacksRequirement}. */
class LacksRequirementTest {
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
        /** Lacks blocks what the player already has. */
        @Test
        void unmetBlocksOnlyTheListedValue() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\", \"label\": \"Already learned\"}]}");
            FakeFacts facts = new FakeFacts();
            assertEquals("", Requirements.firstUnmet(reqs, facts).orElse(""));
            facts.lists.put("spells", Set.of("a:y"));
            assertEquals(
                    "",
                    Requirements.firstUnmet(reqs, facts).orElse(""),
                    "other values do not matter");
            facts.lists.put("spells", Set.of("a:x"));
            assertEquals("Already learned", Requirements.firstUnmet(reqs, facts).orElse(""));
        }

        /** Lacks has a default reason and needs a declared fact. */
        @Test
        void unmetUsesADefaultReason() {
            var reqs = parse("{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\"}]}");
            FakeFacts facts = new FakeFacts();
            facts.lists.put("spells", Set.of("a:x"));
            assertEquals("Already owned", Requirements.firstUnmet(reqs, facts).orElse(""));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> parse("{\"requires\": [{\"lacks\": \"ghost\", \"value\": \"a:x\"}]}"));
        }
    }
}
