package com.equivalentaccess.features.trade.domain;

import java.util.List;

/**
 * What a player offers to sell, as far as the price depends on it.
 *
 * @param itemId the item
 * @param count how many, at least one
 * @param remaining durability left on each, meaningful when {@code maxDurability} is above zero
 * @param maxDurability 0 for items that do not wear
 * @param altered enchanted, renamed or otherwise different from a new item
 * @param contents what each one holds
 */
public record TradeStack(
        String itemId,
        int count,
        int remaining,
        int maxDurability,
        boolean altered,
        List<TradeStack> contents) {
    /** Keeps its own copy of the contents. */
    public TradeStack {
        contents = List.copyOf(contents);
    }

    /** True when selling loses something that buying back does not give. */
    public boolean needsConfirmation() {
        return altered || !contents.isEmpty() || (maxDurability > 0 && remaining < maxDurability);
    }
}
