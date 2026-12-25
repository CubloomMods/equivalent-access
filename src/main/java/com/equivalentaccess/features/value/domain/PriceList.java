package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.shared.money.Pricing;
import java.util.Map;

/** What items cost and pay. Items are named by id; one without a value is priced at 0. */
public final class PriceList {
    private final ValueRepository values;
    private final EconomyRepository economy;

    /** Prices from {@code values} at the percentages of {@code economy}. */
    public PriceList(ValueRepository values, EconomyRepository economy) {
        this.values = values;
        this.economy = economy;
    }

    /** Every item value, for a client that shows prices. */
    public Map<String, Long> values() {
        return values.all();
    }

    /** The percentages in use. */
    public EconomySettings settings() {
        return economy.get();
    }

    /** True when the item can be traded. */
    public boolean hasValue(String itemId) {
        return values.all().containsKey(itemId);
    }

    /** What buying one costs. */
    public long buyPrice(String itemId) {
        return Pricing.unit(value(itemId), economy.get().buyPercent());
    }

    /**
     * What selling one pays, less for wear. {@code maxDurability} is 0 for items that do not wear.
     */
    public long sellPrice(String itemId, int remaining, int maxDurability) {
        return Pricing.worn(value(itemId), economy.get().sellPercent(), remaining, maxDurability);
    }

    private long value(String itemId) {
        return values.all().getOrDefault(itemId, 0L);
    }
}
