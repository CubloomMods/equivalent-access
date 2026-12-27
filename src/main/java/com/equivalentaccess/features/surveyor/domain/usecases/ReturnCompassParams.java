package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;

/** Which compass is returned, and by whom. */
public record ReturnCompassParams(String place, CompassInventoryGateway inventory) {}
