package com.equivalentaccess.features.codex.shop.client.states;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;

/**
 * What a shop row says about itself, free of Minecraft types so it can be tested. A locked row
 * names what is missing, an owned row says it is done, otherwise the entry's own note is shown.
 */
public record RowStatusState(String button, String line, Enums.RowTone tone) {
    /**
     * {@code lockBrief} is the short lock reason: the row has room for about sixteen characters.
     */
    public static RowStatusState of(
            boolean owned,
            boolean teaches,
            Optional<String> lockBrief,
            Optional<String> note,
            String price) {
        if (owned) {
            return new RowStatusState(
                    teaches ? "Learned" : "Owned", note.orElse(""), Enums.RowTone.DONE);
        }
        return lockBrief
                .map(brief -> new RowStatusState("Locked", brief, Enums.RowTone.LOCKED))
                .orElseGet(() -> new RowStatusState(price, note.orElse(""), Enums.RowTone.NORMAL));
    }
}
