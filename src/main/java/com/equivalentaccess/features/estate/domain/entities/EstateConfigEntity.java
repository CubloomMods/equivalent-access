package com.equivalentaccess.features.estate.domain.entities;

import java.util.List;

/**
 * Everything a pack says about the Estate.
 *
 * @param settings the base income and the default cap
 * @param holdings what players can buy
 */
public record EstateConfigEntity(IncomeSettingsEntity settings, List<HoldingEntity> holdings) {
    /** Keeps its own copy of the holdings. */
    public EstateConfigEntity {
        holdings = List.copyOf(holdings);
    }
}
