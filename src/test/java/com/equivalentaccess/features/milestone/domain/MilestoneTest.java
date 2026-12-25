package com.equivalentaccess.features.milestone.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.milestone.data.MilestoneSetModel;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Milestone}. */
class MilestoneTest {
    private static MilestoneSet set(String text) {
        return MilestoneSetModel.fromJson(JsonParser.parseString(text).getAsJsonObject())
                .toEntity();
    }

    private static final class Facts implements FactSource {
        private final Map<String, Double> numbers = new HashMap<>();
        private final Map<String, Set<String>> lists = new HashMap<>();
        private final Map<String, Long> stats = new HashMap<>();
        private int dataReads;

        /** Test double: the number kept for the fact, if any. */
        @Override
        public OptionalDouble number(String id) {
            dataReads++;
            return numbers.containsKey(id)
                    ? OptionalDouble.of(numbers.get(id))
                    : OptionalDouble.empty();
        }

        /** Test double: the strings kept for the fact. */
        @Override
        public Set<String> values(String id) {
            dataReads++;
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

    /** Cases for {@code reachedBy()}. */
    @Nested
    @DisplayName("Method reachedBy() behaves correctly")
    class ReachedByCalls {
        /** A milestone can require saved data. */
        @Test
        void reachedByFollowsSavedData() {
            MilestoneSet s =
                    set(
                            "{\"facts\":{\"water\":\"neoforge:attachments.\\\"m:magic\\\".proficiency.water\"},"
                                    + "\"milestones\":[{\"id\":\"w\",\"requires\":[{\"fact\":\"water\",\"min\":25,\"label\":\"Water\"}]}]}");
            Milestone m = s.milestones().get(0);
            assertTrue(m.readsPlayerData());
            Facts facts = new Facts();
            facts.numbers.put("water", 10.0);
            assertFalse(m.reachedBy(facts));
            facts.numbers.put("water", 30.0);
            assertTrue(m.reachedBy(facts));
        }

        /** Every condition must hold when statistic and requirements are mixed. */
        @Test
        void reachedByNeedsEveryCondition() {
            MilestoneSet s =
                    set(
                            "{\"facts\":{\"water\":\"p\"},\"milestones\":[{\"id\":\"w\",\"stat\":\"coins\",\"coins\":100,"
                                    + "\"requires\":[{\"fact\":\"water\",\"min\":25}]}]}");
            Facts facts = new Facts();
            facts.numbers.put("water", 30.0);
            facts.stats.put("coins", 50L);
            assertFalse(s.milestones().get(0).reachedBy(facts));
            facts.stats.put("coins", 100L);
            assertTrue(s.milestones().get(0).reachedBy(facts));
        }

        /** A statistic milestone never reads saved data. */
        @Test
        void reachedByReadsNoSavedDataForStatistics() {
            Facts facts = new Facts();
            facts.stats.put("coins", 500L);
            assertTrue(
                    set("{\"milestones\":[{\"id\":\"a\",\"coins\":100}]}")
                            .milestones()
                            .get(0)
                            .reachedBy(facts));
            assertEquals(0, facts.dataReads);
        }
    }
}
