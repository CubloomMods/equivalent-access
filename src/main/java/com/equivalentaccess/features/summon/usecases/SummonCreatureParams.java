package com.equivalentaccess.features.summon.usecases;

import com.equivalentaccess.features.summon.domain.SummonWorld;

/** One sigil used at one place. */
public record SummonCreatureParams(String entityId, SummonWorld world) {}
