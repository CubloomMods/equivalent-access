package com.equivalentaccess.features.economy.domain.services;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.repositories.EconomyRepository;
import com.equivalentaccess.features.economy.domain.repositories.ValueRepository;
import java.util.Map;
import java.util.Optional;

/** What items cost and pay. Items are named by id; one without a value is worth nothing. */
public final class PriceListService {
    /** Every item's value. */
    private final ValueRepository values;

    /** The buy and sell percentages. */
    private final EconomyRepository economy;

    /** Prices from {@code values} at the percentages of {@code economy}. */
    public PriceListService(ValueRepository values, EconomyRepository economy) {
        this.values = values;
        this.economy = economy;
    }

    /** Every item value, for a client that shows prices. */
    public Map<String, AmountEntity> values() {
        return values.all();
    }

    /** What the sale of each item that is not simply itself teaches, empty for nothing. */
    public Map<String, Optional<String>> learns() {
        return values.learns();
    }

    /** The item a sale of this one teaches, or none. */
    public Optional<String> teaches(String itemId) {
        return values.learns().getOrDefault(itemId, Optional.of(itemId));
    }

    /** The item this one is locked as; most items are their own. */
    public String soldAs(String itemId) {
        return teaches(itemId).orElse(itemId);
    }

    /** True when a player who learned the item can buy it. */
    public boolean canBuy(String itemId) {
        return hasValue(itemId) && teaches(itemId).isPresent();
    }

    /** Where the item's value comes from; empty for one that has none and was not removed. */
    public Optional<ValueOriginEntity> origin(String itemId) {
        return values.origin(itemId);
    }

    /** The source of every value and removal. */
    public Map<String, ValueOriginEntity> origins() {
        return values.origins();
    }

    /** The percentages in use. */
    public EconomySettingsEntity settings() {
        return economy.get();
    }

    /** True when the item can be traded. */
    public boolean hasValue(String itemId) {
        return values.all().containsKey(itemId);
    }

    /** What buying one costs, exactly; a purchase rounds the total of all of them. */
    public AmountEntity buyValue(String itemId) {
        return value(itemId).times(economy.get().buyPercent()).dividedBy(100);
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
        AmountEntity whole = value(itemId).times(economy.get().sellPercent()).dividedBy(100);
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
        return values.all().getOrDefault(itemId, AmountEntity.ZERO);
    }
}
