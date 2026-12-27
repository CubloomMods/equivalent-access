package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.Optional;

/** Which compass searches, how far, and from where. */
public record SearchCompassParams(
        Optional<PlaceEntity> place,
        int radiusChunks,
        OwnedCompassRepository owned,
        StructureSearchGateway search) {}
