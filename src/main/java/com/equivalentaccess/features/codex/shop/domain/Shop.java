package com.equivalentaccess.features.codex.shop.domain;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One shop: one tab of the Codex.
 *
 * @param order where the tab goes, lowest first
 * @param facts names for places in the player's saved data
 */
public record Shop(
        String id,
        String title,
        String icon,
        int order,
        Map<String, String> facts,
        List<ShopCategory> categories,
        List<ShopEntry> entries) {
    /** Keeps its own copies of the collections. */
    public Shop {
        facts = Map.copyOf(facts);
        categories = List.copyOf(categories);
        entries = List.copyOf(entries);
    }

    /** The entry with this id. */
    public Optional<ShopEntry> entry(String entryId) {
        return entries.stream().filter(e -> e.id().equals(entryId)).findFirst();
    }
}
