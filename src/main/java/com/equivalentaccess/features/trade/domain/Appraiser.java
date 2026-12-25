package com.equivalentaccess.features.trade.domain;

import com.equivalentaccess.core.constants.TradeConstants;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.money.Pricing;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Works out what a sale would pay and teach, with everything the stack holds. The server sells by
 * it and the client shows it on hover, so the two cannot disagree.
 */
public final class Appraiser {
    private final PriceList prices;

    /** Appraises at the prices of {@code prices}. */
    public Appraiser(PriceList prices) {
        this.prices = prices;
    }

    /** What selling the stack would do; an item without a value is listed and pays nothing. */
    public SaleQuote appraise(TradeStack stack) {
        Set<String> learns = new LinkedHashSet<>();
        Set<String> untradable = new LinkedHashSet<>();
        long total = add(stack, 1, learns, untradable);
        return new SaleQuote(total, learns, untradable);
    }

    /** What the stack and its contents pay; what cannot be priced is collected instead. */
    private long add(TradeStack stack, int depth, Set<String> learns, Set<String> untradable) {
        if (depth > TradeConstants.DEEPEST_CONTENTS || !prices.hasValue(stack.itemId())) {
            untradable.add(stack.itemId());
            return 0;
        }
        learns.add(stack.itemId());
        long one = prices.sellPrice(stack.itemId(), stack.remaining(), stack.maxDurability());
        for (TradeStack inside : stack.contents()) {
            one = Pricing.sum(one, add(inside, depth + 1, learns, untradable));
        }
        return Pricing.total(one, stack.count());
    }
}
