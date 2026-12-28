package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillOpenedCalculator}. */
class SkillOpenedCalculatorTest {
    /** A school whose ranks are open or not. */
    private static SchoolViewEntity school(Boolean... open) {
        return new SchoolViewEntity(
                "a",
                "a",
                "{}",
                0,
                Arrays.stream(open)
                        .map(o ->
                                new RankViewEntity("r", 0, true, o, 0, List.of(), false, List.of()))
                        .toList());
    }

    @Nested
    @DisplayName("Method opened() behaves correctly")
    class Opened {
        @Test
        void openedNamesTheHighestRankThatOpened() {
            assertEquals(
                    OptionalInt.of(2),
                    SkillOpenedCalculator.opened(
                            school(true, false, false), school(true, true, true)));
        }

        @Test
        void openedIsEmptyWhenNothingOpened() {
            assertEquals(
                    OptionalInt.empty(),
                    SkillOpenedCalculator.opened(school(true, false), school(true, false)));
        }
    }
}
