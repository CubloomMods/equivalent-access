package com.equivalentaccess.features.economy.domain.entities;

import java.util.Optional;

/**
 * Everything the values say about one item.
 *
 * @param value what one is worth, empty when it cannot be traded as it is
 * @param teaches the item a sale of it teaches, empty for nothing
 * @param origin where the value comes from, empty when nothing gave or removed one
 */
public record ItemValueEntity(
        Optional<AmountEntity> value,
        Optional<String> teaches,
        Optional<ValueOriginEntity> origin) {
    /** An item the values say nothing about: worth nothing, and learned as itself. */
    public static ItemValueEntity untouched(String itemId) {
        return new ItemValueEntity(Optional.empty(), Optional.of(itemId), Optional.empty());
    }
}
