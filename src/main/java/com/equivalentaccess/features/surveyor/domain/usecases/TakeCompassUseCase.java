package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Hands a player a compass they own. */
public final class TakeCompassUseCase {
    /** Why it did not happen, or empty when it did. */
    public Optional<Failure> execute(TakeCompassParams params) {
        if (!params.owned().owns(params.place())) {
            return Failure.of(Enums.FailureReason.NOT_ALLOWED);
        }
        if (params.inventory().carries(params.place())) {
            return Failure.of(Enums.FailureReason.LIMIT_REACHED);
        }
        if (!params.inventory().give(params.place())) {
            return Failure.of(Enums.FailureReason.NO_ROOM);
        }
        return Optional.empty();
    }
}
