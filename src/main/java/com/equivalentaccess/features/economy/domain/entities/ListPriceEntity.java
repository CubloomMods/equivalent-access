package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

/**
 * What one name of a list costs at each level.
 *
 * @param base the price of level 1
 * @param levels a price for each whole level from 1; empty when the price grows from {@code base}
 */
public record ListPriceEntity(AmountEntity base, List<AmountEntity> levels) {
    /** Keeps its own copy. */
    public ListPriceEntity {
        levels = List.copyOf(levels);
    }

    /**
     * The price at a level. A whole level takes the written price or {@code perLevel} for each step
     * above 1; a level with decimals is that share of level 1's price.
     */
    public AmountEntity at(AmountEntity level, Optional<AmountEntity> perLevel) {
        if (level.isZero()) return AmountEntity.ZERO;
        boolean whole = level.denominator().equals(BigInteger.ONE);
        if (whole && !levels.isEmpty()) {
            return levels.get((int) Math.min(level.roundedUp(), levels.size()) - 1);
        }
        AmountEntity first = levels.isEmpty() ? base : levels.get(0);
        if (!whole || perLevel.isEmpty())
            return first.times(level).atMost(Constants.Value.MOST_WORTH);
        AmountEntity price = first;
        // step by step, so that a huge level stops at the cap instead of growing without end
        long most = Math.min(level.roundedUp(), Constants.Value.MOST_LEVEL);
        for (long step = 1; step < most; step++) {
            price = price.times(perLevel.get()).atMost(Constants.Value.MOST_WORTH);
        }
        return price;
    }
}
