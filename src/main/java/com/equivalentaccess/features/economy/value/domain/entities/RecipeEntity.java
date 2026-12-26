package com.equivalentaccess.features.economy.value.domain.entities;

import java.util.List;

/**
 * One way to make an item, as far as its value depends on it.
 *
 * @param result the item made
 * @param count how many it makes, at least 1
 * @param ingredients one list for each ingredient used up, holding the items that will do for it
 */
public record RecipeEntity(String result, int count, List<List<String>> ingredients) {
    /** Keeps its own copy. */
    public RecipeEntity {
        ingredients = ingredients.stream().map(List::copyOf).toList();
    }
}
