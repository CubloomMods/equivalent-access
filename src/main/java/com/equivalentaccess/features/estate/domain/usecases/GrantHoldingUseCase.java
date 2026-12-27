package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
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

    /** Gives one more, or says why not and changes nothing. */
    public Optional<Failure> execute(GrantHoldingParams params) {
        Optional<HoldingEntity> found = holdings.find(params.holdingId());
        if (found.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        HoldingEntity holding = found.get();
        if (holding.room(params.estate().owned(holding.id())) == 0) {
            return Failure.of(Enums.FailureReason.LIMIT_REACHED);
        }
        stores.settle(params.estate(), holding, params.now());
        params.estate().add(holding.id(), 1);
        return Optional.empty();
    }
}
