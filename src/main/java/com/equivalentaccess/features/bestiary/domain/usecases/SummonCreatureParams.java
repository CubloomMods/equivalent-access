package com.equivalentaccess.features.bestiary.domain.usecases;

import com.equivalentaccess.features.bestiary.domain.gateways.SummonWorldGateway;

/** One sigil used at one place. */
public record SummonCreatureParams(String entityId, SummonWorldGateway world) {}
