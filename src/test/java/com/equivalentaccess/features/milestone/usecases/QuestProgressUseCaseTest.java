package com.equivalentaccess.features.milestone.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.StatRequirement;
import com.equivalentaccess.features.milestone.domain.Milestone;
import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import com.equivalentaccess.features.milestone.domain.Progress;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link QuestProgressUseCase}. */
class QuestProgressUseCaseTest {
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

    private static Milestone milestone(String id, long copper) {
        return new Milestone(
                id,
                List.of(new StatRequirement("coins", copper)),
                Optional.empty(),
                List.of(),
                Optional.empty(),
                Optional.of("AB"));
    }

    private Optional<Progress> progress(String code) {
        MilestoneSet set =
                new MilestoneSet(Map.of(), List.of(milestone("a", 100), milestone("b", 20)));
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
            assertEquals(Optional.of(new Progress(10, 20)), progress("ab"));
        }

        /** Other custom tasks are left alone. */
        @Test
        void executeReturnsNothingForATaskNoMilestoneNames() {
            assertEquals(Optional.empty(), progress("cd"));
        }
    }
}
