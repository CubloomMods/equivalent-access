package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;

/** A holding to give for free. */
public record GrantHoldingParams(String holdingId, EstateRepository estate, long now) {}
