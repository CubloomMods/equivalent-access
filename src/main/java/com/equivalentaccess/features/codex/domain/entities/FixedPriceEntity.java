package com.equivalentaccess.features.codex.domain.entities;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;

/** The same price for everyone. */
public record FixedPriceEntity(long amount) implements PriceEntity {
    /** Always {@code amount}. */
    @Override
    public long of(FactGateway facts) {
        return amount;
    }
}
