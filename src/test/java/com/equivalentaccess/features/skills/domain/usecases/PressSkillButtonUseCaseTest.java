package com.equivalentaccess.features.skills.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillButtonEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PressSkillButtonUseCase}. */
class PressSkillButtonUseCaseTest {
    /** The commands run. */
    private final List<String> ran = new ArrayList<>();

    /** Presses the button of the only skill, whose commands are these; "bad" fails. */
    private Optional<Enums.FailureReason> press(String skillId, String... commands) {
        SkillEntity skill =
                new SkillEntity(
                        "a",
                        "a",
                        "{}",
                        Optional.empty(),
                        new FixedPriceEntity(0),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        false,
                        Optional.empty(),
                        Optional.of(new SkillButtonEntity("B", "", List.of(commands))));
        SchoolEntity school =
                new SchoolEntity(
                        "s",
                        "S",
                        "{}",
                        0,
                        0,
                        Map.of(),
                        List.of(new RankEntity("r", "r", 0, Optional.empty(), List.of(skill))));
        return new PressSkillButtonUseCase(() -> List.of(school))
                .execute(
                        new PressSkillButtonParams(
                                "s",
                                skillId,
                                command -> {
                                    if (command.equals("bad")) {
                                        throw new CommandFailedException("bad");
                                    }
                                    ran.add(command);
                                }))
                .map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeRunsEveryCommandAsOftenAsItIsPressed() {
            assertEquals(Optional.empty(), press("a", "x", "y"));
            assertEquals(Optional.empty(), press("a", "x"));
            assertEquals(List.of("x", "y", "x"), ran);
        }

        @Test
        void executeStopsAtACommandThatFails() {
            assertEquals(Optional.of(Enums.FailureReason.COMMAND_FAILED), press("a", "bad", "y"));
            assertEquals(List.of(), ran);
        }

        @Test
        void executeFindsNoButtonOnAnUnknownSkillOrOneWithoutCommands() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), press("z", "x"));
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), press("a"));
        }
    }
}
