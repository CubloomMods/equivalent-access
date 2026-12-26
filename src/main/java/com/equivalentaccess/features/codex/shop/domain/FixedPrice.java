package com.equivalentaccess.features.codex.shop.domain;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;

/** The same price for everyone. */
public record FixedPrice(long copper) implements Price {
    /** Always {@code copper}. */
    @Override
    public long of(FactGateway facts) {
        return copper;
    }
}
