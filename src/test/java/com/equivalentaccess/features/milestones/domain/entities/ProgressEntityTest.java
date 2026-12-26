package com.equivalentaccess.features.milestones.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.condition.domain.entities.BelowRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.KnownRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.MinimumRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ProgressEntity}. */
class ProgressEntityTest {

    /** A player with nothing set yet. */
    private static FakeFactSource facts() {
        return new FakeFactSource();
    }

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class OfCalls {
        /** A numeric fact counts up to its threshold. */
        @Test
        void ofCountsWholeUnitsTowardsTheThreshold() {
            var f = facts();
            f.numbers.put("touki", 12.7);
            var requires =
                    List.<RequirementEntity>of(
                            new MinimumRequirementEntity("touki", 50, "Conditioning", "Cond"));
            assertEquals(new ProgressEntity(12, 50), ProgressEntity.of(requires, f));
            assertEquals(50, ProgressEntity.maxOf(requires));
        }

        /** Progress never passes the end. */
        @Test
        void ofNeverPassesTheEnd() {
            var f = facts();
            f.numbers.put("touki", 999.0);
            assertEquals(
                    new ProgressEntity(50, 50),
                    ProgressEntity.of(
                            List.of(new MinimumRequirementEntity("touki", 50, "x", "x")), f));
        }

        /** Missing data is zero. */
        @Test
        void ofCountsMissingDataAsZero() {
            assertEquals(
                    new ProgressEntity(0, 50),
                    ProgressEntity.of(
                            List.of(new MinimumRequirementEntity("touki", 50, "x", "x")), facts()));
        }

        /** A statistic counts too. */
        @Test
        void ofCountsStatistics() {
            var f = facts();
            f.stats.put("holdings", 3L);
            assertEquals(
                    new ProgressEntity(3, 10),
                    ProgressEntity.of(List.of(new StatRequirementEntity("holdings", 10)), f));
            f.stats.put("coins", 5_000_000_000L);
            assertEquals(
                    new ProgressEntity(2_500, 2_500),
                    ProgressEntity.of(List.of(new StatRequirementEntity("coins", 2_500)), f));
        }

        /** A list fact counts the entries that are present. */
        @Test
        void ofCountsListedEntries() {
            var f = facts();
            f.lists.put("spells", java.util.Set.of("a", "b", "z"));
            var known =
                    new KnownRequirementEntity(
                            "spells", 3, List.of("a", "b", "c"), "spells", "Know 3");
            assertEquals(new ProgressEntity(2, 3), ProgressEntity.of(List.of(known), f));
        }

        /** A condition that is not a count is zero or one of one. */
        @Test
        void ofIsZeroOrOneForConditionsThatAreNotCounts() {
            var f = facts();
            var below =
                    List.<RequirementEntity>of(
                            new BelowRequirementEntity("x", 5, "too much", "much"));
            assertEquals(new ProgressEntity(1, 1), ProgressEntity.of(below, f));
            f.numbers.put("x", 9.0);
            assertEquals(new ProgressEntity(0, 1), ProgressEntity.of(below, f));
        }

        /** No conditions is an empty bar. */
        @Test
        void ofIsAnEmptyBarWithoutConditions() {
            assertEquals(new ProgressEntity(0, 1), ProgressEntity.of(List.of(), facts()));
        }
    }

    /** Cases for {@code maxOf()}. */
    @Nested
    @DisplayName("Method maxOf() behaves correctly")
    class MaxOfCalls {
        /** A fractional threshold rounds the bar up. */
        @Test
        void maxOfRoundsAFractionalThresholdUp() {
            assertEquals(
                    26,
                    ProgressEntity.maxOf(
                            List.of(new MinimumRequirementEntity("x", 25.5, "x", "x"))));
        }
    }

    /** Cases for {@code best()}. */
    @Nested
    @DisplayName("Method best() behaves correctly")
    class BestCalls {
        /** Of several ways the furthest one shows. */
        @Test
        void bestPicksTheFurthestAlong() {
            assertEquals(
                    new ProgressEntity(30, 40),
                    ProgressEntity.best(
                            List.of(
                                    new ProgressEntity(5, 40),
                                    new ProgressEntity(30, 40),
                                    new ProgressEntity(10, 40))));
            assertEquals(new ProgressEntity(0, 1), ProgressEntity.best(List.of()));
        }

        /** A tie keeps the first. */
        @Test
        void bestKeepsTheFirstOnATie() {
            assertEquals(
                    new ProgressEntity(1, 2),
                    ProgressEntity.best(
                            List.of(new ProgressEntity(1, 2), new ProgressEntity(2, 4))));
        }
    }
}
