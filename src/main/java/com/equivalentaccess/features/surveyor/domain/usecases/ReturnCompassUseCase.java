package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Puts a carried compass back in the Codex. */
public final class ReturnCompassUseCase {
    /** Why it did not happen, or empty when it did. */
    public Optional<Failure> execute(ReturnCompassParams params) {
        if (!params.inventory().carries(params.place())) {
            return Failure.of(Enums.FailureReason.NOT_FOUND);
        }
        params.inventory().take(params.place());
        return Optional.empty();
    }
}
