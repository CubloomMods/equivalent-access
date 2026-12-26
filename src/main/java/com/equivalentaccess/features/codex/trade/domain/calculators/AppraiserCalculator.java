package com.equivalentaccess.features.codex.trade.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.trade.domain.entities.SaleQuoteEntity;
import com.equivalentaccess.features.codex.trade.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Works out what a sale would pay and teach, with everything the stack holds. The server sells by
 * it and the client shows it on hover, so the two cannot disagree.
 */
public final class AppraiserCalculator {
    /** What items are worth. */
    private final PriceListService prices;

    /** Appraises at the prices of {@code prices}. */
    public AppraiserCalculator(PriceListService prices) {
        this.prices = prices;
    }

    /** What selling the stack would do; an item without a value is listed and pays nothing. */
    public SaleQuoteEntity appraise(TradeStackEntity stack) {
        Set<String> learns = new LinkedHashSet<>();
        Set<String> untradable = new LinkedHashSet<>();
        // exact until the whole of it is known, so that a stack is rounded once
        long total = add(stack, 1, learns, untradable).roundedUp();
        return new SaleQuoteEntity(total, learns, untradable);
    }

    /** What the stack and its contents pay; what cannot be priced is collected instead. */
    private CopperEntity add(
            TradeStackEntity stack, int depth, Set<String> learns, Set<String> untradable) {
        if (depth > Constants.Trade.DEEPEST_CONTENTS || !prices.hasValue(stack.itemId())) {
            untradable.add(stack.itemId());
            return CopperEntity.ZERO;
        }
        learns.add(prices.soldAs(stack.itemId()));
        CopperEntity one =
                prices.sellValue(stack.itemId(), stack.remaining(), stack.maxDurability());
        for (TradeStackEntity inside : stack.contents()) {
            one = one.plus(add(inside, depth + 1, learns, untradable));
        }
        return one.times(stack.count());
    }
}
