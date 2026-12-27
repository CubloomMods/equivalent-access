package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.surveyor.domain.entities.BearingEntity;
import com.equivalentaccess.features.surveyor.domain.entities.StructureSpotEntity;
import java.util.Optional;

/**
 * How a search ended: the spot and its bearing when found and paid for, else why not. {@code cost}
 * is what a search costs.
 */
public record LocateStructureResult(
        Optional<StructureSpotEntity> spot,
        Optional<BearingEntity> bearing,
        Optional<Failure> failure,
        long cost) {}
