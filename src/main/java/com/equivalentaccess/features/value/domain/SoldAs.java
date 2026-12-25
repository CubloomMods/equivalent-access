package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.core.constants.TradeConstants;

/**
 * Which item a sale of a potion, a tipped arrow or an enchanted book teaches and locks. What they
 * add is not remembered. Each is worth what its base is, unless a pack says otherwise for it.
 */
public final class SoldAs {
    private SoldAs() {}

    /** The base item of this one; most items are their own. */
    public static String itemId(String itemId) {
        return TradeConstants.TRADED_AS.getOrDefault(itemId, itemId);
    }
}
