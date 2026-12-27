package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Marks a sold place as a favourite, or unmarks it. */
public final class ToggleFavouriteUseCase {
    /** Why it did not happen, or empty when it did. */
    public Optional<Failure> execute(ToggleFavouriteParams params) {
        if (params.place().isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        params.favourites().toggle(params.place().get().id());
        return Optional.empty();
    }
}
