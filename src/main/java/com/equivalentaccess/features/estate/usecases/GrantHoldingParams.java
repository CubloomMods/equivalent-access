package com.equivalentaccess.features.estate.usecases;

import com.equivalentaccess.features.estate.domain.Estate;

/** A holding to give for free. */
public record GrantHoldingParams(String holdingId, Estate estate, long now) {}
