package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** Which price of the pack counts for each item: its own, else that of a tag. */
public final class PackPricesCalculator {
    /** Holds functions only: never made. */
    private PackPricesCalculator() {}

    /** Tags go in name order, so that an item in two of them always gets the same value. */
    public static PackPricesEntity calculate(ValueOverridesEntity changes, GameItemsGateway game) {
        Map<String, Long> prices = new HashMap<>();
        Map<String, String> tags = new HashMap<>();
        new TreeMap<>(changes.tags())
                .forEach((tag, entry) ->
                        entry.value()
                                .ifPresent(value ->
                                        game.tagged(tag)
                                                .forEach(id -> {
                                                    prices.put(id, value);
                                                    tags.put(id, tag);
                                                })));
        changes.items()
                .forEach((id, entry) ->
                        entry.value()
                                .ifPresent(value -> {
                                    prices.put(id, value);
                                    tags.remove(id);
                                }));
        return new PackPricesEntity(prices, tags);
    }
}
