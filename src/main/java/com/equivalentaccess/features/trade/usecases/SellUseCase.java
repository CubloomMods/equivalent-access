package com.equivalentaccess.features.trade.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.TradeConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.trade.domain.SaleQuote;
import com.equivalentaccess.features.trade.domain.TradeStack;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.money.Pricing;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Sells a stack with everything in it, and teaches what was sold. Nothing changes unless the whole
 * of it can be sold, and the player agreed when something would be lost. The caller removes the
 * stack only when the result has no failure.
 */
public final class SellUseCase {
    private final PriceList prices;

    /** Pays the prices of {@code prices}. */
    public SellUseCase(PriceList prices) {
        this.prices = prices;
    }

    /** Pays and teaches, or says why not. */
    public SellResult execute(SellParams params) {
        TradeStack stack = params.stack();
        Set<String> learns = new LinkedHashSet<>();
        Set<String> untradable = new LinkedHashSet<>();
        long total = add(stack, 1, learns, untradable);
        SaleQuote quote = new SaleQuote(total, learns, untradable);
        if (!prices.hasValue(stack.itemId())) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.NOT_TRADABLE));
        }
        if (!untradable.isEmpty()) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.CONTENT_NOT_TRADABLE));
        }
        if (stack.needsConfirmation() && !params.confirmed()) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.NOT_CONFIRMED));
        }
        params.account().add(total);
        params.account().learn(learns);
        return new SellResult(quote, Optional.empty());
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
