package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;
import java.util.Optional;

/**
 * A price for each variant.
 *
 * @param prices by what the data reads
 */
public record TableRuleEntity(DataKeyEntity key, Map<String, AmountEntity> prices)
        implements ValueRuleEntity {
    /** Keeps its own copy. */
    public TableRuleEntity {
        prices = Map.copyOf(prices);
    }

    /** The listed price in place of the value. */
    @Override
    public Optional<AmountEntity> apply(
            Optional<AmountEntity> value, String read, String namespace) {
        return ValueRuleEntity.listed(prices, read, namespace).or(() -> value);
    }
}
