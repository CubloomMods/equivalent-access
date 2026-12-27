package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Sells a player the compass of a place, once. */
public final class BuyCompassUseCase {
    /** Why it did not happen, or empty when it did. */
    public Optional<Failure> execute(BuyCompassParams params) {
        if (params.place().isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        String id = params.place().get().id();
        if (params.owned().owns(id)) return Failure.of(Enums.FailureReason.LIMIT_REACHED);
        if (!params.wallet().tryCharge(params.place().get().price())) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        params.owned().add(id);
        return Optional.empty();
    }
}
