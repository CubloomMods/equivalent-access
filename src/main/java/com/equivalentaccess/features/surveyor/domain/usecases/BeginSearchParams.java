package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.Optional;

/** Which compass is used, how many rings it may search, and from where. */
public record BeginSearchParams(
        Optional<PlaceEntity> place, int rings, StructureSearchGateway search) {}
