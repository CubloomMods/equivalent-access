package com.equivalentaccess.features.codex.shop.client;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;

/**
 * What a shop row says about itself, free of Minecraft types so it can be tested. A locked row
 * names what is missing, an owned row says it is done, otherwise the entry's own note is shown.
 */
record RowStatus(String button, String line, Enums.RowTone tone) {
    /**
     * {@code lockBrief} is the short lock reason: the row has room for about sixteen characters.
     */
    static RowStatus of(
            boolean owned,
            boolean teaches,
            Optional<String> lockBrief,
            Optional<String> note,
            String price) {
        if (owned) {
            return new RowStatus(
                    teaches ? "Learned" : "Owned", note.orElse(""), Enums.RowTone.DONE);
        }
        return lockBrief
                .map(brief -> new RowStatus("Locked", brief, Enums.RowTone.LOCKED))
                .orElseGet(() -> new RowStatus(price, note.orElse(""), Enums.RowTone.NORMAL));
    }
}
