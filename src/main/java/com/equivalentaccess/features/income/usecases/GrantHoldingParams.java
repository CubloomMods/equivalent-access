package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;

/** A holding to give for free. */
public record GrantHoldingParams(String holdingId, Estate estate, long now) {}
