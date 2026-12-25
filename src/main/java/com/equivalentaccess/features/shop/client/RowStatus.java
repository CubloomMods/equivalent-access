package com.equivalentaccess.features.shop.client;

import com.equivalentaccess.core.constants.Enums;

/**
 * What a shop row says about itself, free of Minecraft types so it can be tested. A locked row
 * names what is missing, an owned row says it is done, otherwise the entry's own note is shown.
 */
record RowStatus(String button, String line, Enums.RowTone tone) {
    /**
     * {@code lockBrief} is the short lock reason: the row has room for about sixteen characters.
     */
    static RowStatus of(
            boolean owned, boolean teaches, String lockBrief, String note, String price) {
        if (owned) {
            return new RowStatus(teaches ? "Learned" : "Owned", note, Enums.RowTone.DONE);
        }
        if (!lockBrief.isEmpty()) return new RowStatus("Locked", lockBrief, Enums.RowTone.LOCKED);
        return new RowStatus(price, note, Enums.RowTone.NORMAL);
    }
}
