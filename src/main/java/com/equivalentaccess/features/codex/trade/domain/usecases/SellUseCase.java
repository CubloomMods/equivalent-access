package com.equivalentaccess.features.codex.trade.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.trade.domain.calculators.AppraiserCalculator;
import com.equivalentaccess.features.codex.trade.domain.entities.SaleQuoteEntity;
import com.equivalentaccess.features.codex.trade.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.Optional;

/**
 * Sells a stack with everything in it, and teaches what was sold. Nothing changes unless the whole
 * of it can be sold, and the player agreed when something would be lost. The caller removes the
 * stack only when the result has no failure.
 */
public final class SellUseCase {
    /** What items are worth. */
    private final PriceListService prices;

    /** Values an offered stack with what is inside it. */
    private final AppraiserCalculator appraiser;

    /** Pays the prices of {@code prices}. */
    public SellUseCase(PriceListService prices) {
        this.prices = prices;
        this.appraiser = new AppraiserCalculator(prices);
    }

    /** Pays and teaches, or says why not. */
    public SellResult execute(SellParams params) {
        TradeStackEntity stack = params.stack();
        SaleQuoteEntity quote = appraiser.appraise(stack);
        if (!prices.hasValue(stack.itemId())) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.NOT_TRADABLE));
        }
        if (!quote.untradable().isEmpty()) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.CONTENT_NOT_TRADABLE));
        }
        if (stack.worstHolding() == Enums.Holding.HOLDS) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.HOLDS_ITEMS));
        }
        if (stack.holdsALock()
                || quote.learns().stream().anyMatch(params.account().locked()::contains)) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.ITEM_LOCKED));
        }
        if (stack.needsConfirmation() && !params.confirmed()) {
            return new SellResult(quote, Failure.of(Enums.FailureReason.NOT_CONFIRMED));
        }
        params.account().add(quote.total());
        params.account().learn(quote.learns());
        return new SellResult(quote, Optional.empty());
    }
}
