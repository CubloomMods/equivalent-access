package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.features.condition.domain.FactSource;

/** The same price for everyone. */
public record FixedPrice(long copper) implements Price {
    /** Always {@code copper}. */
    @Override
    public long of(FactSource facts) {
        return copper;
    }
}
