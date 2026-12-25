package com.equivalentaccess.features.milestone.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.StatRequirement;
import com.equivalentaccess.features.milestone.domain.Milestone;
import com.equivalentaccess.features.milestone.domain.MilestoneRewards;
import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import com.equivalentaccess.features.milestone.domain.ReachedMilestones;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AwardMilestonesUseCaseTest {
    private static final class NoFacts implements FactSource {
        @Override
        public java.util.OptionalDouble number(String factId) {
            return java.util.OptionalDouble.empty();
        }

        @Override
        public Set<String> values(String factId) {
            return Set.of();
        }

        @Override
        public BigInteger stat(String stat) {
            return BigInteger.TEN;
        }

        @Override
        public String describeStat(String stat, long value) {
            return value + " " + stat;
        }

        @Override
        public String describeStatBrief(String stat, long value) {
            return value + stat;
        }
    }

    private final Set<String> reached = new HashSet<>();
    private final List<String> rewards = new ArrayList<>();

    private final ReachedMilestones store =
            new ReachedMilestones() {
                @Override
                public Set<String> ids() {
                    return reached;
                }

                @Override
                public void add(String id) {
                    reached.add(id);
                }
            };
    private final MilestoneRewards given =
            new MilestoneRewards() {
                @Override
                public boolean learn(String setId) {
                    rewards.add("learn " + setId);
                    return false;
                }

                @Override
                public void run(String command) {
                    rewards.add("run " + command);
                }

                @Override
                public void say(String message) {
                    rewards.add("say " + message);
                }
            };

    private static Milestone milestone(String id, long emc) {
        return new Milestone(
                id,
                List.of(new StatRequirement("emc", emc)),
                Optional.of("k"),
                List.of("c"),
                Optional.of("m"),
                Optional.empty());
    }

    private MilestoneRewards rewardsGiven = given;

    private List<String> award(Milestone... milestones) {
        MilestoneSet set = new MilestoneSet(Map.of(), List.of(milestones));
        return new AwardMilestonesUseCase(() -> set)
                .execute(
                        new AwardMilestonesParams(
                                facts -> new NoFacts(), store, rewardsGiven, true, false, "p"));
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeRecordsAReachedMilestoneAndGivesItsRewardsInOrder() {
            assertEquals(List.of("a"), award(milestone("a", 10), milestone("b", 11)));
            assertEquals(Set.of("a"), reached);
            assertEquals(List.of("learn k", "run c", "say m"), rewards);
        }

        @Test
        void executeKeepsAMilestoneRecordedWhenItsRewardThrows() {
            rewardsGiven =
                    new MilestoneRewards() {
                        @Override
                        public boolean learn(String setId) {
                            throw new IllegalStateException("boom");
                        }

                        @Override
                        public void run(String command) {}

                        @Override
                        public void say(String message) {}
                    };

            org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalStateException.class, () -> award(milestone("a", 10)));
            assertEquals(Set.of("a"), reached);
        }

        @Test
        void executeGrantsNothingTwice() {
            reached.add("a");

            assertTrue(award(milestone("a", 10)).isEmpty());
            assertTrue(rewards.isEmpty());
        }
    }
}
