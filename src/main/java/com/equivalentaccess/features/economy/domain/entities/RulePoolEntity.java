package com.equivalentaccess.features.economy.domain.entities;

import java.util.List;
import java.util.Map;

/**
 * Every value rule once, so that one that many items share is sent once.
 *
 * @param rules each different rule
 * @param positions where each rule stands in {@code rules}
 */
public record RulePoolEntity(List<ValueRuleEntity> rules, Map<ValueRuleEntity, Integer> positions) {
    /** Keeps its own copies. */
    public RulePoolEntity {
        rules = List.copyOf(rules);
        positions = Map.copyOf(positions);
    }

    /** Where the item's rules stand, in their order. */
    public List<Integer> positionsOf(ItemValueEntity item) {
        return item.rules().stream().map(positions::get).toList();
    }
}
