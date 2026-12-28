package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillFocusCalculator}. */
class SkillFocusCalculatorTest {
    /** A target of this kind. */
    private static SkillTargetEntity target(Enums.SkillTarget kind, String key) {
        return new SkillTargetEntity(kind, key, 0, 0, 1, 1);
    }

    /** A seal of the ring. */
    private static final SkillTargetEntity SEAL = target(Enums.SkillTarget.SEAL, "#0");

    /** A skill of the ring. */
    private static final SkillTargetEntity SKILL = target(Enums.SkillTarget.SKILL, "a");

    /** A step of the rail. */
    private static final SkillTargetEntity RANK = target(Enums.SkillTarget.RANK, "0");

    /** A ring with its middle and one rank. */
    private static final List<SkillTargetEntity> RING =
            List.of(SEAL, SKILL, target(Enums.SkillTarget.BACK, ""), RANK);

    /** Where the move from {@code from} leads. */
    private static Optional<SkillTargetEntity> move(SkillTargetEntity from, Enums.FocusMove move) {
        return SkillFocusCalculator.move(RING, Optional.ofNullable(from), move);
    }

    @Nested
    @DisplayName("Method move() behaves correctly")
    class Move {
        @Test
        void moveEntersTheRingFromOutside() {
            assertEquals(Optional.of(SEAL), move(null, Enums.FocusMove.RIGHT));
            assertEquals(Optional.of(SKILL), move(null, Enums.FocusMove.LEFT));
        }

        @Test
        void moveWalksRoundTheRingAndOverItsEnds() {
            assertEquals(Optional.of(SKILL), move(SEAL, Enums.FocusMove.RIGHT));
            assertEquals(Optional.of(SEAL), move(SKILL, Enums.FocusMove.RIGHT));
            assertEquals(Optional.of(SKILL), move(SEAL, Enums.FocusMove.LEFT));
        }

        @Test
        void moveGoesFromPartToPartAndSkipsTheMiddle() {
            assertEquals(Optional.of(RANK), move(SKILL, Enums.FocusMove.ONWARD));
            assertEquals(Optional.of(SEAL), move(RANK, Enums.FocusMove.BACKWARD));
        }

        @Test
        void moveLeavesThePageAtEitherEnd() {
            assertEquals(Optional.empty(), move(RANK, Enums.FocusMove.ONWARD));
            assertEquals(Optional.empty(), move(SEAL, Enums.FocusMove.BACKWARD));
        }
    }
}
