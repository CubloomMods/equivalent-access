package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Moves coins from one player to another, never making or losing any. */
public final class PayUseCase {
    /** Moves them, or says why not and changes nothing. */
    public Optional<Failure> execute(PayParams params) {
        if (params.self() || params.amount() <= 0) {
            return Failure.of(Enums.FailureReason.NOT_ALLOWED);
        }
        // asked before charging, so that nothing is taken for coins that cannot be given
        if (params.to().balance() > Long.MAX_VALUE - params.amount()) {
            return Failure.of(Enums.FailureReason.NO_ROOM);
        }
        if (!params.from().tryCharge(params.amount())) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        params.to().add(params.amount());
        return Optional.empty();
    }
}
