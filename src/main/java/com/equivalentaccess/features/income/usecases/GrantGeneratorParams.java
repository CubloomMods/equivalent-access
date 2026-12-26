package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;

/** A generator to give for free. */
public record GrantGeneratorParams(String generatorId, Estate estate, long now) {}
