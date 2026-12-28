package com.equivalentaccess.features.bestiary.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.entities.RowBarEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RowBarCalculator}. */
class RowBarCalculatorTest {
    /** A creature needing ten kills, with these kills and standing. */
    private static JournalRowEntity row(int kills, boolean sigil, StandingEntity standing) {
        return new JournalRowEntity(
                "a:b", new ProgressEntity(kills, 0), 10, sigil, 0, List.of(), 1, false, standing);
    }

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** Before the sigil, the bar is toward it. */
        @Test
        void ofCountsTowardTheSigilFirst() {
            assertEquals(
                    new RowBarEntity(7, 10, "", true),
                    RowBarCalculator.of(row(7, true, StandingEntity.NONE)));
        }

        /** Then toward the next milestone, by its name. */
        @Test
        void ofCountsTowardTheNextMilestone() {
            assertEquals(
                    new RowBarEntity(22, 50, "Hunter", false),
                    RowBarCalculator.of(row(22, true, new StandingEntity(0, "", 0, "Hunter", 50))));
        }

        /** After the last one there is nothing left to fill. */
        @Test
        void ofShowsOnlyTheNameAfterTheLastMilestone() {
            assertEquals(
                    new RowBarEntity(131, 0, "Slayer", false),
                    RowBarCalculator.of(
                            row(131, true, new StandingEntity(2, "Slayer", 20, "", 0))));
        }

        /** A creature without a sigil only counts. */
        @Test
        void ofHasNoBarWithoutASigil() {
            assertEquals(
                    new RowBarEntity(3, 0, "", false),
                    RowBarCalculator.of(row(3, false, StandingEntity.NONE)));
        }
    }
}
