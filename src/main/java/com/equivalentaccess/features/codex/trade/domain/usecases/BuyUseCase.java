package com.equivalentaccess.features.codex.trade.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.Optional;

/**
 * Buys learned items: as many of those asked for as can be paid and fit. The caller hands over
 * exactly the count of the result.
 */
public final class BuyUseCase {
    /** What items cost. */
    private final PriceListService prices;

    /** Charges the prices of {@code prices}. */
    public BuyUseCase(PriceListService prices) {
        this.prices = prices;
    }

    /** Charges for them, or says why none can be bought. */
    public BuyResult execute(BuyParams params) {
        if (!params.account().knows(params.itemId())) return none(Enums.FailureReason.NOT_LEARNED);
        if (!prices.hasValue(params.itemId())) return none(Enums.FailureReason.NOT_TRADABLE);
        if (params.wanted() <= 0 || params.room() <= 0) return none(Enums.FailureReason.NO_ROOM);
        CopperEntity unit = prices.buyValue(params.itemId());
        long affordable = unit.countIn(params.account().balance());
        int count = (int) Math.min(Math.min(params.wanted(), params.room()), affordable);
        if (count <= 0 || !params.account().tryCharge(unit.times(count).roundedUp())) {
            return none(Enums.FailureReason.CANNOT_AFFORD);
        }
        return new BuyResult(count, Optional.empty());
    }

    /** Nothing bought, with the reason. */
    private static BuyResult none(Enums.FailureReason reason) {
        return new BuyResult(0, Failure.of(reason));
    }
}
