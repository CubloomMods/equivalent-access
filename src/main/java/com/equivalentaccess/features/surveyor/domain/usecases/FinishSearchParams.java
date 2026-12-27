package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.Optional;

/** What a search of a place ended with, and where the player stands now. */
public record FinishSearchParams(
        String place,
        Optional<FoundSpotEntity> found,
        String dimension,
        double x,
        double z,
        OwnedCompassRepository owned) {}
