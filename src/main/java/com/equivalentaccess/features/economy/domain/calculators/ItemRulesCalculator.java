package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** The rules each item is priced by. */
public final class ItemRulesCalculator {
    /** Holds functions only: never made. */
    private ItemRulesCalculator() {}

    /** Each item's own rules, then those of its tags, in the tags' name order. */
    public static Map<String, List<ValueRuleEntity>> calculate(
            ValueOverridesEntity changes, GameItemsGateway game) {
        Map<String, List<ValueRuleEntity>> result = new HashMap<>();
        changes.items()
                .forEach((id, entry) -> {
                    if (!entry.rules().isEmpty()) result.put(id, new ArrayList<>(entry.rules()));
                });
        new TreeMap<>(changes.tags())
                .forEach((tag, entry) -> {
                    if (entry.rules().isEmpty()) return;
                    game.tagged(tag)
                            .forEach(item ->
                                    result.computeIfAbsent(item, i -> new ArrayList<>())
                                            .addAll(entry.rules()));
                });
        return result;
    }
}
