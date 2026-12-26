package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import java.util.Optional;

/** Buys one, a bulk or all affordable of a holding with copper. */
public final class BuyHoldingUseCase {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** Settled before the number owned changes. */
    private final HoldingStoresService stores;

    /** How much the pack lets one purchase buy. */
    private final IncomeSettingsRepository settings;

    /** Sells the holdings of {@code holdings}. */
    public BuyHoldingUseCase(
            HoldingRepository holdings,
            HoldingStoresService stores,
            IncomeSettingsRepository settings) {
        this.holdings = holdings;
        this.stores = stores;
        this.settings = settings;
    }

    /** Buys it, or says why not and changes nothing. */
    public Optional<Failure> execute(BuyHoldingParams params) {
        Optional<HoldingEntity> found = holdings.find(params.holdingId());
        if (found.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        HoldingEntity holding = found.get();
        int owned = params.estate().owned(params.holdingId());
        IncomeSettingsEntity limits = settings.get();
        int count =
                switch (params.amount()) {
                    case ONE -> 1;
                    case BULK -> limits.bulk();
                    case ALL ->
                            holding.quote(owned, params.balance(), limits.mostPerPurchase())
                                    .count();
                };
        // costOf stops at the most copper, so a dearer purchase would be sold short
        boolean tooDear = holding.quote(owned, Constants.Income.MOST_COPPER, count).count() < count;
        if (count == 0 || tooDear || !params.wallet().tryCharge(holding.costOf(owned, count))) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        stores.settle(params.estate(), holding, params.now());
        for (int i = 0; i < count; i++) params.estate().add(params.holdingId());
        return Optional.empty();
    }
}
