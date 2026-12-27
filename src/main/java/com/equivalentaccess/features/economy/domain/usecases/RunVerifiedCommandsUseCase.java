package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.calculators.RequirementsCalculator;
import java.util.Optional;

/** Runs a purchase's commands and checks that they took. */
public final class RunVerifiedCommandsUseCase {
    /** Runs the commands in order, stopping at the first that fails. */
    public Optional<Failure> execute(RunVerifiedCommandsParams params) {
        try {
            for (String command : params.commands()) params.runner().run(command);
        } catch (CommandFailedException ex) {
            Constants.Mod.LOG.warn("{}: {}", params.what(), ex.getMessage());
            return Failure.of(Enums.FailureReason.COMMAND_FAILED);
        }
        if (params.verify().isEmpty()
                || RequirementsCalculator.firstUnmet(params.verify(), params.after().get())
                        .isEmpty()) {
            return Optional.empty();
        }
        Constants.Mod.LOG.warn(
                "{}: the commands ran but the player's data does not show the result",
                params.what());
        return Failure.of(Enums.FailureReason.VERIFY_FAILED);
    }
}
