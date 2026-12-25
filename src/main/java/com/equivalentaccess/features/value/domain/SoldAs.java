package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.core.constants.TradeConstants;

/**
 * Which item a sale or a value change counts as. What a potion, a tipped arrow or an enchanted book
 * adds pays nothing and is not remembered, so each is traded as what it was made on.
 */
public final class SoldAs {
    private SoldAs() {}

    /** The id the item is priced, taught and locked by; most items are their own. */
    public static String itemId(String itemId) {
        return TradeConstants.TRADED_AS.getOrDefault(itemId, itemId);
    }
}
