package com.equivalentaccess.features.economy.domain.services;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.repositories.EconomyRepository;
import com.equivalentaccess.features.economy.domain.repositories.ValueRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** What items cost and pay. Items are named by id; one without a value is worth nothing. */
public final class PriceListService {
    /** Every item's value. */
    private final ValueRepository values;

    /** What a sale pays, and the coins. */
    private final EconomyRepository economy;

    /** Prices from {@code values} selling at the percentage of {@code economy}. */
    public PriceListService(ValueRepository values, EconomyRepository economy) {
        this.values = values;
        this.economy = economy;
    }

    /** What is known about every item; the same map until something changes. */
    public Map<String, ItemValueEntity> items() {
        return values.items();
    }

    /** What is known about the item. */
    public ItemValueEntity item(String itemId) {
        ItemValueEntity known = values.items().get(itemId);
        return known == null ? ItemValueEntity.untouched(itemId) : known;
    }

    /** The item a sale of this one teaches, or none. */
    public Optional<String> teaches(String itemId) {
        return item(itemId).teaches();
    }

    /** The id this one is locked under; most items are their own. */
    public String lockKey(String itemId) {
        return teaches(itemId).orElse(itemId);
    }

    /** True when a player who learned the item can buy it. */
    public boolean canBuy(String itemId) {
        return hasValue(itemId) && teaches(itemId).isPresent();
    }

    /** True when a player who sold the item can buy back what the sale taught. */
    public boolean buysBack(String itemId) {
        return teaches(itemId).filter(this::canBuy).isPresent();
    }

    /** Where the item's value comes from; empty for one that has none and was not removed. */
    public Optional<ValueOriginEntity> origin(String itemId) {
        return values.origin(itemId);
    }

    /** The settings in use. */
    public EconomySettingsEntity settings() {
        return economy.get();
    }

    /** The data a stack of the item is priced by. */
    public List<DataKeyEntity> keys(String itemId) {
        return item(itemId).rules().stream().map(ValueRuleEntity::key).distinct().toList();
    }

    /** True when a stack with this data can be traded. */
    public boolean hasValue(String itemId, Map<DataKeyEntity, DataReadEntity> data) {
        return item(itemId).worth(itemId, data).isPresent();
    }

    /** What selling one stack's item with this data pays, exactly and less for wear. */
    public AmountEntity sellValue(
            String itemId,
            Map<DataKeyEntity, DataReadEntity> data,
            int remaining,
            int maxDurability) {
        return sold(
                item(itemId).worth(itemId, data).orElse(AmountEntity.ZERO),
                remaining,
                maxDurability);
    }

    /** True when the item can be traded. */
    public boolean hasValue(String itemId) {
        return item(itemId).value().isPresent();
    }

    /** What buying one costs, which is its value; a purchase rounds the total of all of them. */
    public AmountEntity buyValue(String itemId) {
        return value(itemId);
    }

    /** What buying just one costs. */
    public long buyPrice(String itemId) {
        return buyValue(itemId).roundedUp();
    }

    /**
     * What selling one pays, exactly and less for wear; a sale rounds the total of everything sold.
     * {@code maxDurability} is 0 for items that do not wear.
     */
    public AmountEntity sellValue(String itemId, int remaining, int maxDurability) {
        return sold(value(itemId), remaining, maxDurability);
    }

    /** What a sale pays for one of this worth with this wear. */
    private AmountEntity sold(AmountEntity worth, int remaining, int maxDurability) {
        AmountEntity whole = worth.times(economy.get().sellPercent()).dividedBy(100);
        if (maxDurability <= 0) return whole;
        int left = Math.max(0, Math.min(remaining, maxDurability));
        return whole.times(left).dividedBy(maxDurability);
    }

    /** What selling just one pays. */
    public long sellPrice(String itemId, int remaining, int maxDurability) {
        return sellValue(itemId, remaining, maxDurability).roundedUp();
    }

    /** An item's value, zero when it has none. */
    private AmountEntity value(String itemId) {
        return item(itemId).value().orElse(AmountEntity.ZERO);
    }
}
