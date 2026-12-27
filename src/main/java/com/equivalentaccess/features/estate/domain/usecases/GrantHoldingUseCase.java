package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import java.util.Optional;

/** Gives a holding for free, as deeds do. */
public final class GrantHoldingUseCase {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** Settled before the number owned changes. */
    private final HoldingStoresService stores;

    /** Grants the holdings of {@code holdings}. */
    public GrantHoldingUseCase(HoldingRepository holdings, HoldingStoresService stores) {
        this.holdings = holdings;
        this.stores = stores;
    }

    /** The granted holding, or empty when the pack defines none with that id. */
    public Optional<HoldingEntity> execute(GrantHoldingParams params) {
        Optional<HoldingEntity> found = holdings.find(params.holdingId());
        found.ifPresent(g -> {
            stores.settle(params.estate(), g, params.now());
            params.estate().add(g.id(), 1);
        });
        return found;
    }
}
