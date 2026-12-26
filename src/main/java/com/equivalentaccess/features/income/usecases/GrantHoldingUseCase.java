package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.HoldingStores;
import java.util.Optional;

/** Gives a holding for free, as deeds do. */
public final class GrantHoldingUseCase {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** Settled before the number owned changes. */
    private final HoldingStores stores;

    /** Grants the holdings of {@code holdings}. */
    public GrantHoldingUseCase(HoldingRepository holdings, HoldingStores stores) {
        this.holdings = holdings;
        this.stores = stores;
    }

    /** The granted holding, or empty when the pack defines none with that id. */
    public Optional<Holding> execute(GrantHoldingParams params) {
        Optional<Holding> found = holdings.find(params.holdingId());
        found.ifPresent(g -> {
            stores.settle(params.estate(), g, params.now());
            params.estate().add(g.id());
        });
        return found;
    }
}
