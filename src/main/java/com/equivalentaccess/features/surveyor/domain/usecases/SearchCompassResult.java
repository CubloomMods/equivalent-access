package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.Optional;

/** What a search found, and how many blocks away. */
public record SearchCompassResult(
        Enums.SearchOutcome outcome, Optional<FoundSpotEntity> spot, long distance) {}
