package com.equivalentaccess.features.locator.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.locator.domain.Bearing;
import com.equivalentaccess.features.locator.domain.StructureSpot;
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
