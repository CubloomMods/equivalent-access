package com.equivalentaccess.features.shop.client;

/**
 * What a shop row says about itself, free of Minecraft types so it can be tested. A locked row
 * names what is missing, an owned row says it is done, otherwise the entry's own note is shown.
 */
record RowStatus(String button, String line, Tone tone) {
    enum Tone {
        NORMAL,
        LOCKED,
        DONE
    }

    /**
     * `lockBrief` is the short form of the lock reason: the row has room for about sixteen
     * characters, the tooltip carries the sentence.
     */
    static RowStatus of(
            boolean owned, boolean teaches, String lockBrief, String note, String price) {
        if (owned) return new RowStatus(teaches ? "Learned" : "Owned", note, Tone.DONE);
        if (!lockBrief.isEmpty()) return new RowStatus("Locked", lockBrief, Tone.LOCKED);
        return new RowStatus(price, note, Tone.NORMAL);
    }
}
