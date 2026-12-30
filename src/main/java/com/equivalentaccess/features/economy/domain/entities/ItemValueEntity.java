package com.equivalentaccess.features.economy.domain.entities;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Everything the values say about one item.
 *
 * @param value what one is worth, empty when it cannot be traded as it is
 * @param teaches the item a sale of it teaches, empty for nothing
 * @param origin where the value comes from, empty when nothing gave or removed one
 * @param rules what the data on a stack changes, applied in order
 */
public record ItemValueEntity(
        Optional<AmountEntity> value,
        Optional<String> teaches,
        Optional<ValueOriginEntity> origin,
        List<ValueRuleEntity> rules) {
    /** Keeps its own copy. */
    public ItemValueEntity {
        rules = List.copyOf(rules);
    }

    /** An item without rules. */
    public ItemValueEntity(
            Optional<AmountEntity> value,
            Optional<String> teaches,
            Optional<ValueOriginEntity> origin) {
        this(value, teaches, origin, List.of());
    }

    /** An item the values say nothing about: worth nothing, and learned as itself. */
    public static ItemValueEntity untouched(String itemId) {
        return new ItemValueEntity(Optional.empty(), Optional.of(itemId), Optional.empty());
    }

    /** What one stack with this data is worth; empty when it cannot be traded. */
    public Optional<AmountEntity> worth(String itemId, Map<DataKeyEntity, DataReadEntity> data) {
        String namespace = itemId.substring(0, Math.max(0, itemId.indexOf(':')));
        Optional<AmountEntity> worth = value;
        for (ValueRuleEntity rule : rules) {
            Optional<DataReadEntity> read = Optional.ofNullable(data.get(rule.key()));
            if (read.isPresent()) worth = rule.apply(worth, read.get(), namespace);
        }
        return worth.filter(amount -> !amount.isZero());
    }
}
