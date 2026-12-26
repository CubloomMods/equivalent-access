package com.equivalentaccess.features.economy.value.domain.services;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.value.domain.repositories.EconomyRepository;
import com.equivalentaccess.features.economy.value.domain.repositories.ValueRepository;
import java.util.Map;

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
    public Map<String, CopperEntity> values() {
        return values.all();
    }

    /** Which items trade as another one. */
    public Map<String, String> sellsAs() {
        return values.sellsAs();
    }

    /** The item a sale of this one teaches and locks; most items are their own. */
    public String soldAs(String itemId) {
        return values.sellsAs().getOrDefault(itemId, itemId);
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
    public CopperEntity buyValue(String itemId) {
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
    public CopperEntity sellValue(String itemId, int remaining, int maxDurability) {
        CopperEntity whole = value(itemId).times(economy.get().sellPercent()).dividedBy(100);
        if (maxDurability <= 0) return whole;
        int left = Math.max(0, Math.min(remaining, maxDurability));
        return whole.times(left).dividedBy(maxDurability);
    }

    /** What selling just one pays. */
    public long sellPrice(String itemId, int remaining, int maxDurability) {
        return sellValue(itemId, remaining, maxDurability).roundedUp();
    }

    /** An item's value, zero when it has none. */
    private CopperEntity value(String itemId) {
        return values.all().getOrDefault(itemId, CopperEntity.ZERO);
    }
}
