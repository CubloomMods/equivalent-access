package com.equivalentaccess.features.economy.domain.entities;

import java.util.List;
import java.util.Optional;

/**
 * Everything one entry of a pack's values says.
 *
 * @param value a whole price, 0 meaning it cannot be traded
 * @param learns what a sale teaches; empty when the entry does not say
 * @param rules what the data on a stack changes, applied in order
 */
public record ValueEntryEntity(
        Optional<Long> value, Optional<LearnsEntity> learns, List<ValueRuleEntity> rules) {
    /** An entry that says nothing. */
    public static final ValueEntryEntity EMPTY =
            new ValueEntryEntity(Optional.empty(), Optional.empty(), List.of());

    /** Keeps its own copy. */
    public ValueEntryEntity {
        rules = List.copyOf(rules);
    }
}
