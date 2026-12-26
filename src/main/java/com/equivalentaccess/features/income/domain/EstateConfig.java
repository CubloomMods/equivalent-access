package com.equivalentaccess.features.income.domain;

import java.util.List;

/**
 * Everything a pack says about the Estate.
 *
 * @param settings the base income and the default cap
 * @param holdings what players can buy
 */
public record EstateConfig(IncomeSettings settings, List<Holding> holdings) {
    /** Keeps its own copy of the holdings. */
    public EstateConfig {
        holdings = List.copyOf(holdings);
    }
}
