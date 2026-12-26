package com.equivalentaccess.features.bestiary.sigil.domain.usecases;

import com.equivalentaccess.features.bestiary.sigil.domain.gateways.SummonWorldGateway;

/** One sigil used at one place. */
public record SummonCreatureParams(String entityId, SummonWorldGateway world) {}
