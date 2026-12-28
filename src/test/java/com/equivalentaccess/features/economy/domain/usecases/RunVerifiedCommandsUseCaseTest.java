package com.equivalentaccess.features.economy.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RunVerifiedCommandsUseCase}. */
class RunVerifiedCommandsUseCaseTest {
    /** The commands run. */
    private final List<String> ran = new ArrayList<>();

    /** Runs the commands, where "bad" fails, and says why it stopped. */
    private Optional<Enums.FailureReason> run(
            List<String> commands, List<RequirementEntity> verify) {
        return new RunVerifiedCommandsUseCase()
                .execute(
                        new RunVerifiedCommandsParams(
                                "test",
                                commands,
                                verify,
                                command -> {
                                    if (command.equals("bad")) {
                                        throw new CommandFailedException("bad");
                                    }
                                    ran.add(command);
                                },
                                NoFacts::new))
                .map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeRunsEveryCommandInOrder() {
            assertEquals(Optional.empty(), run(List.of("a", "b"), List.of()));
            assertEquals(List.of("a", "b"), ran);
        }

        @Test
        void executeSucceedsWhenTheCheckHoldsAfterwards() {
            assertEquals(
                    Optional.empty(),
                    run(List.of("a"), List.of(new StatRequirementEntity("coins", 10))));
        }

        @Test
        void executeStopsAtTheCommandThatFails() {
            assertEquals(
                    Optional.of(Enums.FailureReason.COMMAND_FAILED),
                    run(List.of("a", "bad", "c"), List.of()));
            assertEquals(List.of("a"), ran);
        }

        @Test
        void executeFailsWhenTheCheckDoesNotHoldAfterwards() {
            assertEquals(
                    Optional.of(Enums.FailureReason.VERIFY_FAILED),
                    run(List.of("a"), List.of(new StatRequirementEntity("coins", 11))));
        }
    }
}
