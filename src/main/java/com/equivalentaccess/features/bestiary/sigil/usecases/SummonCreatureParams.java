package com.equivalentaccess.features.bestiary.sigil.usecases;

import com.equivalentaccess.features.bestiary.sigil.domain.SummonWorld;

/** One sigil used at one place. */
public record SummonCreatureParams(String entityId, SummonWorld world) {}
