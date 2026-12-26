package com.equivalentaccess.features.codex.shop.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;

/** The same price for everyone. */
public record FixedPriceEntity(long copper) implements PriceEntity {
    /** Always {@code copper}. */
    @Override
    public long of(FactGateway facts) {
        return copper;
    }
}
