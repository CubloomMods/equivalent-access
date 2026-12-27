package com.equivalentaccess.features.surveyor.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.surveyor.domain.entities.CommandAnswerEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CommandAnswerCalculator}. */
class CommandAnswerCalculatorTest {
    /** The spot of an answer with these values, for a player in x:over. */
    private static Optional<FoundSpotEntity> spot(
            boolean succeeded, Boolean found, Integer x, String dimension) {
        return CommandAnswerCalculator.spot(
                new CommandAnswerEntity(
                        succeeded,
                        false,
                        Optional.ofNullable(found),
                        Optional.ofNullable(x),
                        Optional.of(2),
                        Optional.ofNullable(dimension)),
                "x:over");
    }

    /** Cases for {@code progress()}. */
    @Nested
    @DisplayName("Method progress() behaves correctly")
    class Progress {
        /** An answer of this command, still searching or with a position. */
        private CommandAnswerEntity answer(boolean succeeded, boolean pending) {
            return new CommandAnswerEntity(
                    succeeded,
                    pending,
                    Optional.empty(),
                    Optional.of(1),
                    Optional.of(2),
                    Optional.empty());
        }

        /** A pending answer is waited for, even beside an older position. */
        @Test
        void progressWaitsWhileTheAnswerIsPending() {
            assertEquals(
                    SearchProgressEntity.PENDING,
                    CommandAnswerCalculator.progress(answer(true, true), "x:over"));
        }

        /** An answer that is not pending ends the search. */
        @Test
        void progressEndsWithTheSpot() {
            assertEquals(
                    Optional.of(new FoundSpotEntity("x:over", 1, 2)),
                    CommandAnswerCalculator.progress(answer(true, false), "x:over").spot());
        }

        /** A failed command is not waited for. */
        @Test
        void progressDoesNotWaitForAFailedCommand() {
            assertEquals(
                    SearchProgressEntity.done(Optional.empty()),
                    CommandAnswerCalculator.progress(answer(false, true), "x:over"));
        }
    }

    /** Cases for {@code spot()}. */
    @Nested
    @DisplayName("Method spot() behaves correctly")
    class Spot {
        /** Only the position is required. */
        @Test
        void spotReadsAPositionAlone() {
            assertEquals(
                    Optional.of(new FoundSpotEntity("x:over", 1, 2)), spot(true, null, 1, null));
        }

        /** A failed command leaves an older answer that must not be followed. */
        @Test
        void spotIgnoresTheStorageOfAFailedCommand() {
            assertEquals(Optional.empty(), spot(false, true, 1, "x:over"));
        }

        /** Nothing found, no position or another dimension give no spot. */
        @Test
        void spotIsEmptyWithoutAUsableAnswer() {
            assertEquals(Optional.empty(), spot(true, false, 1, null));
            assertEquals(Optional.empty(), spot(true, true, null, null));
            assertEquals(Optional.empty(), spot(true, true, 1, "x:nether"));
        }
    }
}
