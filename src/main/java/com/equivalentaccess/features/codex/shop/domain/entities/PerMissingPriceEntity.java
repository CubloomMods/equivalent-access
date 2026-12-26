package com.equivalentaccess.features.codex.shop.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;

/**
 * {@code perMissing} coins for each unit between a numeric fact and {@code target}, rounded up.
 * Missing data counts as 0, and nothing missing costs nothing.
 */
public record PerMissingPriceEntity(String fact, double target, double perMissing)
        implements PriceEntity {
    /** At least 1 while anything is missing. */
    @Override
    public long of(FactGateway facts) {
        double missing = target - facts.number(fact).orElse(0);
        if (missing <= 0) return 0;
        return Math.max(1, (long) Math.ceil(missing * perMissing - Constants.Shop.PRICE_NOISE));
    }
}
