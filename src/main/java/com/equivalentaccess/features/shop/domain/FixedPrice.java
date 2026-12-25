package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.features.condition.domain.FactSource;

/** The same price for everyone. */
public record FixedPrice(long emc) implements Price {
    /** Always {@code emc}. */
    @Override
    public long of(FactSource facts) {
        return emc;
    }
}
