package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of what every requirement reports; {@link NoFacts} counts every statistic as 10. */
class RequirementStandingEntityTest {
    /** A player with no facts. */
    private final NoFacts facts = new NoFacts();

    @Nested
    @DisplayName("Method standing() behaves correctly")
    class Standing {
        @Test
        void standingOfAStatisticCountsItAgainstWhatIsNeeded() {
            assertEquals(
                    new RequirementStandingEntity("walked", "", 10, 11, false),
                    new StatRequirementEntity("walked", 11).standing(facts));
            assertEquals(
                    new RequirementStandingEntity("killed", "", 10, 10, true),
                    new StatRequirementEntity("killed", 10).standing(facts));
        }

        @Test
        void standingOfAMissingNumberStartsAtZero() {
            assertEquals(
                    new RequirementStandingEntity("fact", "Water", 0, 25, false),
                    new MinimumRequirementEntity("w", 24.5, "Water", "W").standing(facts));
        }

        @Test
        void standingOfAListCountsWhatIsKnown() {
            assertEquals(
                    new RequirementStandingEntity("fact", "spells", 0, 2, false),
                    new KnownRequirementEntity("s", 2, List.of("a", "b", "c"), "spells", "S")
                            .standing(facts));
        }

        @Test
        void standingOfAConditionWithoutACountIsZeroOrOne() {
            assertEquals(
                    new RequirementStandingEntity("fact", "Too high", 1, 1, true),
                    new BelowRequirementEntity("w", 5, "Too high", "H").standing(facts));
            assertEquals(
                    new RequirementStandingEntity("fact", "Known", 1, 1, true),
                    new LacksRequirementEntity("s", "a", "Known").standing(facts));
        }
    }
}
