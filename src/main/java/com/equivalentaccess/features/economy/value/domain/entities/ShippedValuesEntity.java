package com.equivalentaccess.features.economy.value.domain.entities;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import java.util.Map;

/**
 * What the mod ships about values.
 *
 * @param values what is dug, gathered or looted
 * @param follows items the game has no recipe to read for, each worth what the named item is
 * @param sellsAs items that trade as another one, such as an enchanted book as a book
 */
public record ShippedValuesEntity(
        Map<String, CopperEntity> values,
        Map<String, String> follows,
        Map<String, String> sellsAs) {
    /** Keeps its own copies. */
    public ShippedValuesEntity {
        values = Map.copyOf(values);
        follows = Map.copyOf(follows);
        sellsAs = Map.copyOf(sellsAs);
    }
}
