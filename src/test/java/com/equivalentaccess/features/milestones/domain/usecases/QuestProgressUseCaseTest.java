package com.equivalentaccess.features.milestones.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.condition.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.equivalentaccess.features.milestones.domain.entities.ProgressEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link QuestProgressUseCase}. */
class QuestProgressUseCaseTest {

    /** A milestone at this many coins for the quest. */
    private static MilestoneEntity milestone(String id, long copper) {
        return new MilestoneEntity(
                id,
                List.of(new StatRequirementEntity("coins", copper)),
                Optional.empty(),
                List.of(),
                Optional.empty(),
                Optional.of("AB"));
    }

    /** The progress shown on the task of this code. */
    private Optional<ProgressEntity> progress(String code) {
        MilestoneSetEntity set =
                new MilestoneSetEntity(Map.of(), List.of(milestone("a", 100), milestone("b", 20)));
        return new QuestProgressUseCase(() -> set)
                .execute(new QuestProgressParams(code, facts -> new NoFacts()));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** One quest can be reached by several milestones. */
        @Test
        void executeReturnsTheFurthestWayToReachTheTask() {
            assertEquals(Optional.of(new ProgressEntity(10, 20)), progress("ab"));
        }

        /** Other custom tasks are left alone. */
        @Test
        void executeReturnsNothingForATaskNoMilestoneNames() {
            assertEquals(Optional.empty(), progress("cd"));
        }
    }
}
