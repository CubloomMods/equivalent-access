package com.equivalentaccess.features.milestones.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.condition.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.equivalentaccess.features.milestones.domain.gateways.MilestoneRewardsGateway;
import com.equivalentaccess.features.milestones.domain.repositories.ReachedMilestonesRepository;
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

    /** The ids of the milestones reached. */
    private final Set<String> reached = new HashSet<>();

    /** What was given, in order. */
    private final List<String> rewards = new ArrayList<>();

    /** A record of reached milestones kept in memory. */
    private final ReachedMilestonesRepository store =
            new ReachedMilestonesRepository() {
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

    /** Rewards that are only written down. */
    private final MilestoneRewardsGateway given =
            new MilestoneRewardsGateway() {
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

    /** A milestone at this many coins that teaches and runs a command. */
    private static MilestoneEntity milestone(String id, long copper) {
        return new MilestoneEntity(
                id,
                List.of(new StatRequirementEntity("coins", copper)),
                Optional.of("k"),
                List.of("c"),
                Optional.of("m"),
                Optional.empty());
    }

    /** The rewards in use; a test may replace them. */
    private MilestoneRewardsGateway rewardsGiven = given;

    /** Awards what is due and returns the ids. */
    private List<String> award(MilestoneEntity... milestones) {
        MilestoneSetEntity set = new MilestoneSetEntity(Map.of(), List.of(milestones));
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
                    new MilestoneRewardsGateway() {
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
