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
 * @param contents what each one holds; copies the game made are left out
 * @param conjured a copy the game made without using an item, such as the extra arrows of multishot
 */
public record TradeStack(
        String itemId,
        int count,
        int remaining,
        int maxDurability,
        boolean altered,
        List<TradeStack> contents,
        boolean conjured) {
    /** Keeps its own copy of the contents, without what is conjured: nobody paid for it. */
    public TradeStack {
        contents = contents.stream().filter(inside -> !inside.conjured()).toList();
    }

    /** A stack of items that were really used to make it. */
    public TradeStack(
            String itemId,
            int count,
            int remaining,
            int maxDurability,
            boolean altered,
            List<TradeStack> contents) {
        this(itemId, count, remaining, maxDurability, altered, contents, false);
    }

    /** True when selling loses something that buying back does not give. */
    public boolean needsConfirmation() {
        return altered || !contents.isEmpty() || (maxDurability > 0 && remaining < maxDurability);
    }
}
