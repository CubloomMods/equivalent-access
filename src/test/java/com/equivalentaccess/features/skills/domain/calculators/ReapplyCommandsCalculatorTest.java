package com.equivalentaccess.features.skills.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ReapplyCommandsCalculator}. */
class ReapplyCommandsCalculatorTest {
    /** A skill that runs a command named after it. */
    private static SkillEntity skill(String id, boolean reapply) {
        return new SkillEntity(
                id,
                id,
                "{}",
                Optional.empty(),
                new FixedPriceEntity(0),
                List.of(),
                List.of(),
                List.of(id),
                List.of(),
                reapply,
                Optional.empty());
    }

    @Nested
    @DisplayName("Method commands() behaves correctly")
    class Commands {
        @Test
        void commandsGivesOnlyThoseOfBoughtSkillsThatAskForIt() {
            SchoolEntity school =
                    new SchoolEntity(
                            "s",
                            "S",
                            "{}",
                            0,
                            0,
                            Map.of(),
                            List.of(
                                    new RankEntity(
                                            "r",
                                            "r",
                                            0,
                                            Optional.empty(),
                                            List.of(
                                                    skill("kept", true),
                                                    skill("once", false),
                                                    skill("unbought", true)))));
            assertEquals(
                    List.of("kept"),
                    ReapplyCommandsCalculator.commands(
                            List.of(school), (id, key) -> Set.of("kept", "once").contains(key)));
        }
    }
}
