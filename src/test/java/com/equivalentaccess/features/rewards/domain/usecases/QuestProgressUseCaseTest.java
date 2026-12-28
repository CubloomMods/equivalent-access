package com.equivalentaccess.features.rewards.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.rewards.domain.entities.ProgressEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link QuestProgressUseCase}. */
class QuestProgressUseCaseTest {

    /** A reward at this many coins for the quest. */
    private static RewardEntity reward(String id, long copper) {
        return new RewardEntity(
                id,
                List.of(new StatRequirementEntity("coins", copper)),
                Optional.empty(),
                List.of(),
                Optional.empty(),
                Optional.of("AB"));
    }

    /** The progress shown on the task of this code. */
    private Optional<ProgressEntity> progress(String code) {
        RewardSetEntity set =
                new RewardSetEntity(Map.of(), List.of(reward("a", 100), reward("b", 20)));
        return new QuestProgressUseCase(() -> set)
                .execute(new QuestProgressParams(code, facts -> new NoFacts()));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** One quest can be reached by several rewards. */
        @Test
        void executeReturnsTheFurthestWayToReachTheTask() {
            assertEquals(Optional.of(new ProgressEntity(10, 20)), progress("ab"));
        }

        /** Other custom tasks are left alone. */
        @Test
        void executeReturnsNothingForATaskNoRewardNames() {
            assertEquals(Optional.empty(), progress("cd"));
        }
    }
}
