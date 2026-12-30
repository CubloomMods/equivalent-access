package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;
import java.util.Optional;

/**
 * A factor for each level.
 *
 * @param factors by what the data reads
 */
public record ScaleRuleEntity(DataKeyEntity key, Map<String, AmountEntity> factors)
        implements ValueRuleEntity {
    /** Keeps its own copy. */
    public ScaleRuleEntity {
        factors = Map.copyOf(factors);
    }

    /** The value times the listed factor; no value stays none. */
    @Override
    public Optional<AmountEntity> apply(
            Optional<AmountEntity> value, DataReadEntity read, String namespace) {
        if (!(read instanceof TextReadEntity one)) return value;
        Optional<AmountEntity> factor = ValueRuleEntity.listed(factors, one.text(), namespace);
        return value.map(amount -> factor.map(amount::times).orElse(amount));
    }
}
