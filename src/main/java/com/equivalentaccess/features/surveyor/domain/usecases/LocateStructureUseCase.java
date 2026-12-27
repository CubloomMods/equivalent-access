package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.surveyor.domain.entities.BearingEntity;
import com.equivalentaccess.features.surveyor.domain.entities.LocatorSettingsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.StructureSpotEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.LocatorSettingsRepository;
import java.util.Optional;

/** Finds the nearest structure; only a successful search is charged. */
public final class LocateStructureUseCase {
    /** The compass's cost and reach. */
    private final LocatorSettingsRepository settings;

    /** Charges and searches as {@code settings} says. */
    public LocateStructureUseCase(LocatorSettingsRepository settings) {
        this.settings = settings;
    }

    /** Searches and charges. */
    public LocateStructureResult execute(LocateStructureParams params) {
        LocatorSettingsEntity current = settings.get();
        StructureSearchGateway search = params.search();
        long cost = current.cost();
        if (!search.knows(params.target())) {
            return failed(Enums.FailureReason.BROKEN, cost);
        }
        Optional<StructureSpotEntity> spot =
                search.nearest(params.target(), current.searchRadiusChunks());
        if (spot.isEmpty()) return failed(Enums.FailureReason.NOT_FOUND, cost);
        if (!params.wallet().tryCharge(cost)) {
            return failed(Enums.FailureReason.CANNOT_AFFORD, cost);
        }
        BearingEntity bearing = BearingEntity.from(search.x(), search.z(), spot.get());
        return new LocateStructureResult(spot, Optional.of(bearing), Optional.empty(), cost);
    }

    /** A search that found nothing, with the reason and the cost. */
    private static LocateStructureResult failed(Enums.FailureReason reason, long cost) {
        return new LocateStructureResult(
                Optional.empty(), Optional.empty(), Failure.of(reason), cost);
    }
}
