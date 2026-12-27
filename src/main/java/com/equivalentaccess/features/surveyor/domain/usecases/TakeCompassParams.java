package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;

/** Which compass is taken out, and by whom. */
public record TakeCompassParams(
        String place, OwnedCompassRepository owned, CompassInventoryGateway inventory) {}
