package com.equivalentaccess.features.codex.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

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
 * @param locked this very item is locked against selling
 * @param holding what the item keeps outside its {@code contents}
 * @param data what the item's value rules read from it
 */
public record TradeStackEntity(
        String itemId,
        int count,
        int remaining,
        int maxDurability,
        boolean altered,
        List<TradeStackEntity> contents,
        boolean conjured,
        boolean locked,
        Enums.Holding holding,
        Map<DataKeyEntity, DataReadEntity> data) {
    /** Keeps its own copy of the contents, without what is conjured: nobody paid for it. */
    public TradeStackEntity {
        contents = contents.stream().filter(inside -> !inside.conjured()).toList();
        data = Map.copyOf(data);
    }

    /** A stack whose data no value rule reads. */
    public TradeStackEntity(
            String itemId,
            int count,
            int remaining,
            int maxDurability,
            boolean altered,
            List<TradeStackEntity> contents,
            boolean conjured,
            boolean locked,
            Enums.Holding holding) {
        this(
                itemId,
                count,
                remaining,
                maxDurability,
                altered,
                contents,
                conjured,
                locked,
                holding,
                Map.of());
    }

    /** A stack that keeps nothing outside its contents. */
    public TradeStackEntity(
            String itemId,
            int count,
            int remaining,
            int maxDurability,
            boolean altered,
            List<TradeStackEntity> contents,
            boolean conjured,
            boolean locked) {
        this(
                itemId,
                count,
                remaining,
                maxDurability,
                altered,
                contents,
                conjured,
                locked,
                Enums.Holding.EMPTY,
                Map.of());
    }

    /** A stack of unlocked items that were really used to make it. */
    public TradeStackEntity(
            String itemId,
            int count,
            int remaining,
            int maxDurability,
            boolean altered,
            List<TradeStackEntity> contents) {
        this(itemId, count, remaining, maxDurability, altered, contents, false, false);
    }

    /** The same stack reading this data. */
    public TradeStackEntity withData(Map<DataKeyEntity, DataReadEntity> read) {
        return new TradeStackEntity(
                itemId,
                count,
                remaining,
                maxDurability,
                altered,
                contents,
                conjured,
                locked,
                holding,
                read);
    }

    /** True when this item, or anything it holds, is locked: selling the holder would sell it. */
    public boolean holdsALock() {
        return locked || contents.stream().anyMatch(TradeStackEntity::holdsALock);
    }

    /** True when this item, or anything it holds, is of a kind that matches. */
    public boolean holdsAny(Predicate<String> itemIds) {
        return itemIds.test(itemId)
                || contents.stream().anyMatch(inside -> inside.holdsAny(itemIds));
    }

    /** The worst of what this item and everything inside it keeps outside their contents. */
    public Enums.Holding worstHolding() {
        return contents.stream()
                .map(TradeStackEntity::worstHolding)
                .reduce(holding, (a, b) -> a.compareTo(b) >= 0 ? a : b);
    }

    /** True when selling loses something that buying back does not give. */
    public boolean needsConfirmation() {
        return altered
                || !contents.isEmpty()
                || worstHolding() == Enums.Holding.UNKNOWN
                || (maxDurability > 0 && remaining < maxDurability);
    }
}
