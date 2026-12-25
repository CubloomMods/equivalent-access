package com.equivalentaccess.features.condition.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.Requirement;
import com.equivalentaccess.features.condition.domain.Requirements;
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

/** Tests of {@link RequirementModel}. */
class RequirementModelTest {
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

    /** Cases for {@code fromEntry()}. */
    @Nested
    @DisplayName("Method fromEntry() behaves correctly")
    class FromEntryCalls {
        /** The brief name defaults to the first word of the label. */
        @Test
        void fromEntryDefaultsTheBriefNameToTheFirstWord() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\"}]}");
            assertEquals(
                    "Water 25", Requirements.firstUnmetBrief(reqs, new FakeFacts()).orElse(""));
        }

        /** Below on an undeclared fact is rejected at load time. */
        @Test
        void fromEntryRefusesABoundOnAnUndeclaredFact() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> parse("{\"requires\": [{\"fact\": \"ghost\", \"below\": 3}]}"));
        }

        /** An undeclared fact is rejected at load time and names the entry. */
        @Test
        void fromEntryNamesTheEntryWithAnUndeclaredFact() {
            var error =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> parse("{\"requires\": [{\"fact\": \"ghost\", \"min\": 1}]}"));
            assertTrue(
                    error.getMessage().contains("test_entry")
                            && error.getMessage().contains("ghost"));
        }

        /** A requirement without a kind is rejected. */
        @Test
        void fromEntryRefusesAConditionWithoutAKind() {
            assertThrows(
                    IllegalArgumentException.class, () -> parse("{\"requires\": [{\"min\": 5}]}"));
        }
    }
}
