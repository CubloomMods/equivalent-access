package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.domain.Milestones;
import java.util.Optional;

/** Sells sigils of a creature the player has unlocked. */
public final class BuySigilUseCase {
    /** Charges and hands them over, or says why not and changes nothing. */
    public Optional<Failure> execute(BuySigilParams params) {
        boolean offered = params.count() == 1 || params.count() == BestiaryConstants.MANY;
        if (!offered
                || !params.settings().shown()
                || !params.settings().sigil()
                || params.price() <= 0) {
            return Failure.of(Enums.FailureReason.NOT_ALLOWED);
        }
        if (!params.progress().unlocks(params.settings())) {
            return Failure.of(Enums.FailureReason.LOCKED);
        }
        int discount =
                Milestones.standing(params.settings().milestones(), params.progress().defeated())
                        .discount();
        if (!params.wallet().tryCharge(Milestones.cost(params.price(), params.count(), discount))) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        params.hand().accept(params.count());
        return Optional.empty();
    }
}
