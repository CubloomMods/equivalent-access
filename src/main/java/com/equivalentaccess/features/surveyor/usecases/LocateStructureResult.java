package com.equivalentaccess.features.surveyor.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.surveyor.domain.Bearing;
import com.equivalentaccess.features.surveyor.domain.StructureSpot;
import java.util.Optional;

/**
 * How a search ended: the spot and its bearing when found and paid for, else why not. {@code cost}
 * is what a search costs.
 */
public record LocateStructureResult(
        Optional<StructureSpot> spot,
        Optional<Bearing> bearing,
        Optional<Failure> failure,
        long cost) {}
