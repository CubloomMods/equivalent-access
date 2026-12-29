package com.equivalentaccess.features.codex.domain.entities;

import java.util.Set;

/**
 * What a sale would do.
 *
 * @param total money paid for everything
 * @param learns the items the sale teaches
 * @param lockKeys what each thing sold is locked as, learned or not
 * @param untradable items without a value, which block the sale
 */
public record SaleQuoteEntity(
        long total, Set<String> learns, Set<String> lockKeys, Set<String> untradable) {
    /** Keeps its own copies. */
    public SaleQuoteEntity {
        learns = Set.copyOf(learns);
        lockKeys = Set.copyOf(lockKeys);
        untradable = Set.copyOf(untradable);
    }
}
