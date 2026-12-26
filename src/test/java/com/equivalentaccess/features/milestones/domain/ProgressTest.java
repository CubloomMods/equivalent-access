package com.equivalentaccess.features.milestones.domain;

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

/** Tests of {@link Progress}. */
class ProgressTest {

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
            assertEquals(new Progress(12, 50), Progress.of(requires, f));
            assertEquals(50, Progress.maxOf(requires));
        }

        /** Progress never passes the end. */
        @Test
        void ofNeverPassesTheEnd() {
            var f = facts();
            f.numbers.put("touki", 999.0);
            assertEquals(
                    new Progress(50, 50),
                    Progress.of(List.of(new MinimumRequirementEntity("touki", 50, "x", "x")), f));
        }

        /** Missing data is zero. */
        @Test
        void ofCountsMissingDataAsZero() {
            assertEquals(
                    new Progress(0, 50),
                    Progress.of(
                            List.of(new MinimumRequirementEntity("touki", 50, "x", "x")), facts()));
        }

        /** A statistic counts too. */
        @Test
        void ofCountsStatistics() {
            var f = facts();
            f.stats.put("holdings", 3L);
            assertEquals(
                    new Progress(3, 10),
                    Progress.of(List.of(new StatRequirementEntity("holdings", 10)), f));
            f.stats.put("coins", 5_000_000_000L);
            assertEquals(
                    new Progress(2_500, 2_500),
                    Progress.of(List.of(new StatRequirementEntity("coins", 2_500)), f));
        }

        /** A list fact counts the entries that are present. */
        @Test
        void ofCountsListedEntries() {
            var f = facts();
            f.lists.put("spells", java.util.Set.of("a", "b", "z"));
            var known =
                    new KnownRequirementEntity(
                            "spells", 3, List.of("a", "b", "c"), "spells", "Know 3");
            assertEquals(new Progress(2, 3), Progress.of(List.of(known), f));
        }

        /** A condition that is not a count is zero or one of one. */
        @Test
        void ofIsZeroOrOneForConditionsThatAreNotCounts() {
            var f = facts();
            var below =
                    List.<RequirementEntity>of(
                            new BelowRequirementEntity("x", 5, "too much", "much"));
            assertEquals(new Progress(1, 1), Progress.of(below, f));
            f.numbers.put("x", 9.0);
            assertEquals(new Progress(0, 1), Progress.of(below, f));
        }

        /** No conditions is an empty bar. */
        @Test
        void ofIsAnEmptyBarWithoutConditions() {
            assertEquals(new Progress(0, 1), Progress.of(List.of(), facts()));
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
                    26, Progress.maxOf(List.of(new MinimumRequirementEntity("x", 25.5, "x", "x"))));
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
                    new Progress(30, 40),
                    Progress.best(
                            List.of(
                                    new Progress(5, 40),
                                    new Progress(30, 40),
                                    new Progress(10, 40))));
            assertEquals(new Progress(0, 1), Progress.best(List.of()));
        }

        /** A tie keeps the first. */
        @Test
        void bestKeepsTheFirstOnATie() {
            assertEquals(
                    new Progress(1, 2),
                    Progress.best(List.of(new Progress(1, 2), new Progress(2, 4))));
        }
    }
}
