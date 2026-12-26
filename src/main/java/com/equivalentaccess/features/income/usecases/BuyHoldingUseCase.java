package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.HoldingStores;
import java.util.Optional;

/** Buys one, ten or all affordable of a holding with copper. */
public final class BuyHoldingUseCase {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** Settled before the number owned changes. */
    private final HoldingStores stores;

    /** Sells the holdings of {@code holdings}. */
    public BuyHoldingUseCase(HoldingRepository holdings, HoldingStores stores) {
        this.holdings = holdings;
        this.stores = stores;
    }

    /** Buys it, or says why not and changes nothing. */
    public Optional<Failure> execute(BuyHoldingParams params) {
        Optional<Holding> found = holdings.find(params.holdingId());
        if (found.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        Holding holding = found.get();
        int owned = params.estate().owned(params.holdingId());
        int count =
                switch (params.amount()) {
                    case ONE -> 1;
                    case TEN -> IncomeConstants.TEN;
                    case ALL ->
                            holding.quote(
                                            owned,
                                            params.balance(),
                                            IncomeConstants.MOST_PER_PURCHASE)
                                    .count();
                };
        if (count == 0 || !params.wallet().tryCharge(holding.costOf(owned, count))) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        stores.settle(params.estate(), holding, params.now());
        for (int i = 0; i < count; i++) params.estate().add(params.holdingId());
        return Optional.empty();
    }
}
