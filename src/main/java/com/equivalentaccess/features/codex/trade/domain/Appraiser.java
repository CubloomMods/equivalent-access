package com.equivalentaccess.features.codex.trade.domain;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.money.domain.Copper;
import com.equivalentaccess.features.economy.value.domain.PriceList;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Works out what a sale would pay and teach, with everything the stack holds. The server sells by
 * it and the client shows it on hover, so the two cannot disagree.
 */
public final class Appraiser {
    /** What items are worth. */
    private final PriceList prices;

    /** Appraises at the prices of {@code prices}. */
    public Appraiser(PriceList prices) {
        this.prices = prices;
    }

    /** What selling the stack would do; an item without a value is listed and pays nothing. */
    public SaleQuote appraise(TradeStack stack) {
        Set<String> learns = new LinkedHashSet<>();
        Set<String> untradable = new LinkedHashSet<>();
        // exact until the whole of it is known, so that a stack is rounded once
        long total = add(stack, 1, learns, untradable).roundedUp();
        return new SaleQuote(total, learns, untradable);
    }

    /** What the stack and its contents pay; what cannot be priced is collected instead. */
    private Copper add(TradeStack stack, int depth, Set<String> learns, Set<String> untradable) {
        if (depth > Constants.Trade.DEEPEST_CONTENTS || !prices.hasValue(stack.itemId())) {
            untradable.add(stack.itemId());
            return Copper.ZERO;
        }
        learns.add(prices.soldAs(stack.itemId()));
        Copper one = prices.sellValue(stack.itemId(), stack.remaining(), stack.maxDurability());
        for (TradeStack inside : stack.contents()) {
            one = one.plus(add(inside, depth + 1, learns, untradable));
        }
        return one.times(stack.count());
    }
}
