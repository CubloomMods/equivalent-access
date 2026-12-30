package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Says where each value comes from; what a recipe was made of is looked up only when asked. */
public final class ValueOriginsCalculator {
    /** Holds functions only: never made. */
    private ValueOriginsCalculator() {}

    /**
     * One origin for each item with a value or one the pack took away. {@code fixed} are the items
     * with a value set by the pack or the mod.
     */
    public static Map<String, ValueOriginEntity> calculate(
            Set<String> valued,
            Set<String> fixed,
            Map<String, String> copies,
            PackPricesEntity pack) {
        Map<String, ValueOriginEntity> origins = new HashMap<>();
        pack.prices()
                .forEach((item, price) -> {
                    if (price == 0) origins.put(item, origin(Enums.ValueOrigin.REMOVED, List.of()));
                });
        valued.forEach(item -> {
            if (copies.containsKey(item)) {
                origins.put(item, origin(Enums.ValueOrigin.COPIED, List.of(copies.get(item))));
            } else if (pack.named(item)) {
                origins.put(item, origin(Enums.ValueOrigin.PACK_ITEM, List.of()));
            } else if (pack.prices().containsKey(item)) {
                origins.put(
                        item, origin(Enums.ValueOrigin.PACK_TAG, List.of(pack.tags().get(item))));
            } else if (fixed.contains(item)) {
                origins.put(item, origin(Enums.ValueOrigin.BUILT_IN, List.of()));
            } else {
                origins.put(item, origin(Enums.ValueOrigin.RECIPE, List.of()));
            }
        });
        return origins;
    }

    /** One origin. */
    private static ValueOriginEntity origin(Enums.ValueOrigin kind, List<String> from) {
        return new ValueOriginEntity(kind, from);
    }
}
