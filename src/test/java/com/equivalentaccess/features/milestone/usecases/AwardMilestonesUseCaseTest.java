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

/** Tests of {@link AwardMilestonesUseCase}. */
class AwardMilestonesUseCaseTest {
    private static final class NoFacts implements FactSource {
        /** Test double: the number kept for the fact, if any. */
        @Override
        public java.util.OptionalDouble number(String factId) {
            return java.util.OptionalDouble.empty();
        }

        /** Test double: the strings kept for the fact. */
        @Override
        public Set<String> values(String factId) {
            return Set.of();
        }

        /** Test double: the statistic kept, 0 when not set. */
        @Override
        public BigInteger stat(String stat) {
            return BigInteger.TEN;
        }

        /** Test double wording of a statistic. */
        @Override
        public String describeStat(String stat, long value) {
            return value + " " + stat;
        }

        /** Test double wording of a statistic. */
        @Override
        public String describeStatBrief(String stat, long value) {
            return value + stat;
        }
    }

    private final Set<String> reached = new HashSet<>();
    private final List<String> rewards = new ArrayList<>();

    private final ReachedMilestones store =
            new ReachedMilestones() {
                /** The ids kept. */
                @Override
                public Set<String> ids() {
                    return reached;
                }

                /** Adds to what is kept. */
                @Override
                public void add(String id) {
                    reached.add(id);
                }
            };
    private final MilestoneRewards given =
            new MilestoneRewards() {
                /** Records the set taught. */
                @Override
                public boolean learn(String setId) {
                    rewards.add("learn " + setId);
                    return false;
                }

                /** Records the command. */
                @Override
                public void run(String command) {
                    rewards.add("run " + command);
                }

                /** Records the message. */
                @Override
                public void say(String message) {
                    rewards.add("say " + message);
                }
            };

    private static Milestone milestone(String id, long copper) {
        return new Milestone(
                id,
                List.of(new StatRequirement("coins", copper)),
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
                                facts -> new NoFacts(), store, rewardsGiven, true, false));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Knowledge comes before commands and the message. */
        @Test
        void executeRecordsAReachedMilestoneAndGivesItsRewardsInOrder() {
            assertEquals(List.of("a"), award(milestone("a", 10), milestone("b", 11)));
            assertEquals(Set.of("a"), reached);
            assertEquals(List.of("learn k", "run c", "say m"), rewards);
        }

        /** A broken reward must not repeat every few seconds. */
        @Test
        void executeKeepsAMilestoneRecordedWhenItsRewardThrows() {
            rewardsGiven =
                    new MilestoneRewards() {
                        /** Records the set taught. */
                        @Override
                        public boolean learn(String setId) {
                            throw new IllegalStateException("boom");
                        }

                        /** Records the command. */
                        @Override
                        public void run(String command) {}

                        /** Records the message. */
                        @Override
                        public void say(String message) {}
                    };

            org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalStateException.class, () -> award(milestone("a", 10)));
            assertEquals(Set.of("a"), reached);
        }

        /** Milestones are once per player. */
        @Test
        void executeGrantsNothingTwice() {
            reached.add("a");

            assertTrue(award(milestone("a", 10)).isEmpty());
            assertTrue(rewards.isEmpty());
        }
    }
}
