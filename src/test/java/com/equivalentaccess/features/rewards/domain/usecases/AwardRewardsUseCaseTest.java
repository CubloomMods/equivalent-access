package com.equivalentaccess.features.rewards.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import com.equivalentaccess.features.rewards.domain.gateways.RewardDeliveryGateway;
import com.equivalentaccess.features.rewards.domain.repositories.ReachedRewardsRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AwardRewardsUseCase}. */
class AwardRewardsUseCaseTest {

    /** The ids of the rewards reached. */
    private final Set<String> reached = new HashSet<>();

    /** What was given, in order. */
    private final List<String> given = new ArrayList<>();

    /** A record of reached rewards kept in memory. */
    private final ReachedRewardsRepository store =
            new ReachedRewardsRepository() {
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
    private final RewardDeliveryGateway recording =
            new RewardDeliveryGateway() {
                /** Records the set taught. */
                @Override
                public boolean learn(String setId) {
                    given.add("learn " + setId);
                    return false;
                }

                /** Records the command. */
                @Override
                public void run(String command) {
                    given.add("run " + command);
                }

                /** Records the message. */
                @Override
                public void say(String message) {
                    given.add("say " + message);
                }
            };

    /** A reward at this many coins that teaches and runs a command. */
    private static RewardEntity reward(String id, long amount) {
        return new RewardEntity(
                id,
                List.of(new StatRequirementEntity("coins", amount)),
                Optional.of("k"),
                List.of("c"),
                Optional.of("m"),
                Optional.empty());
    }

    /** The rewards in use; a test may replace them. */
    private RewardDeliveryGateway delivery = recording;

    /** Awards what is due and returns the ids. */
    private List<String> award(RewardEntity... rewards) {
        RewardSetEntity set = new RewardSetEntity(Map.of(), List.of(rewards));
        return new AwardRewardsUseCase(() -> set)
                .execute(
                        new AwardRewardsParams(
                                facts -> new NoFacts(), store, delivery, true, false));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Knowledge comes before commands and the message. */
        @Test
        void executeRecordsAReachedRewardAndGivesItsRewardsInOrder() {
            assertEquals(List.of("a"), award(reward("a", 10), reward("b", 11)));
            assertEquals(Set.of("a"), reached);
            assertEquals(List.of("learn k", "run c", "say m"), given);
        }

        /** A broken reward must not repeat every few seconds. */
        @Test
        void executeKeepsARewardRecordedWhenItsRewardThrows() {
            delivery =
                    new RewardDeliveryGateway() {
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
                    IllegalStateException.class, () -> award(reward("a", 10)));
            assertEquals(Set.of("a"), reached);
        }

        /** Rewards are once per player. */
        @Test
        void executeGrantsNothingTwice() {
            reached.add("a");

            assertTrue(award(reward("a", 10)).isEmpty());
            assertTrue(given.isEmpty());
        }
    }
}
