package com.equivalentaccess.features.surveyor.domain.entities;

import com.equivalentaccess.core.constants.Enums;

/**
 * A group's coin, the next one and how many more compasses it takes; no next once all are owned.
 */
public record MetalStandingEntity(Enums.Metal metal, Enums.Metal next, int needed) {}
