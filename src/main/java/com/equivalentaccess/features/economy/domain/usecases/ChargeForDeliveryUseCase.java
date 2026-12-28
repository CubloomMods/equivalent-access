package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import java.util.Optional;

/**
 * Charges and delivers. Nothing is delivered unless the player was charged, and the charge is
 * returned when the delivery fails, so nobody pays for something they did not get.
 */
public final class ChargeForDeliveryUseCase {
    /** Charges, delivers and refunds, or says why the player got nothing. */
    public Optional<Failure> execute(ChargeForDeliveryParams params) {
        if (!params.wallet().tryCharge(params.price())) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        Optional<Failure> failure;
        try {
            failure = params.delivery().deliver();
        } catch (RuntimeException ex) {
            // Commands and saved data belong to other mods: their error fails the purchase.
            Constants.Mod.LOG.error("{} failed", params.what(), ex);
            failure = Failure.of(Enums.FailureReason.COMMAND_FAILED);
        }
        if (failure.isPresent() && !refund(params.wallet(), params.price(), params.what())) {
            return Failure.of(Enums.FailureReason.REFUND_FAILED);
        }
        return failure;
    }

    // A wallet can refuse a refund, and the player is then told that the coins did not come back.
    /** Gives the price back after a failed delivery; false when that failed too. */
    private static boolean refund(WalletGateway wallet, long price, String what) {
        if (wallet.add(price)) {
            Constants.Mod.LOG.info("{}: {} coins refunded", what, price);
            return true;
        }
        Constants.Mod.LOG.error(
                "{}: the refund of {} coins was refused, the player did not get it back",
                what,
                price);
        return false;
    }
}
