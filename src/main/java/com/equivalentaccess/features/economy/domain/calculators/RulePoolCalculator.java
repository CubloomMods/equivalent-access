package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.RulePoolEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gathers the rules of all items, each different one once. */
public final class RulePoolCalculator {
    /** Holds functions only: never made. */
    private RulePoolCalculator() {}

    /** The pool of the items' rules. */
    public static RulePoolEntity pool(Collection<ItemValueEntity> items) {
        List<ValueRuleEntity> rules = new ArrayList<>();
        Map<ValueRuleEntity, Integer> positions = new HashMap<>();
        for (ItemValueEntity item : items) {
            for (ValueRuleEntity rule : item.rules()) {
                if (positions.putIfAbsent(rule, rules.size()) == null) rules.add(rule);
            }
        }
        return new RulePoolEntity(rules, positions);
    }
}
