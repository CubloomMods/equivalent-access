package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.core.constants.ShopConstants;
import com.equivalentaccess.features.condition.domain.FactSource;

/**
 * {@code perMissing} coins for each unit between a numeric fact and {@code target}, rounded up.
 * Missing data counts as 0, and nothing missing costs nothing.
 */
public record PerMissingPrice(String fact, double target, double perMissing) implements Price {
    /** At least 1 while anything is missing. */
    @Override
    public long of(FactSource facts) {
        double missing = target - facts.number(fact).orElse(0);
        if (missing <= 0) return 0;
        return Math.max(1, (long) Math.ceil(missing * perMissing - ShopConstants.PRICE_NOISE));
    }
}
