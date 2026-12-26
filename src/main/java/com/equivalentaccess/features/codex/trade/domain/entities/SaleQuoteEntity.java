package com.equivalentaccess.features.codex.trade.domain.entities;

import java.util.Set;

/**
 * What a sale would do.
 *
 * @param total copper paid for everything
 * @param learns the items the sale teaches
 * @param untradable items without a value, which block the sale
 */
public record SaleQuoteEntity(long total, Set<String> learns, Set<String> untradable) {
    /** Keeps its own copies. */
    public SaleQuoteEntity {
        learns = Set.copyOf(learns);
        untradable = Set.copyOf(untradable);
    }
}
