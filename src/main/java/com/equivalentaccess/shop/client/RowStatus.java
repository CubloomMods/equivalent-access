package com.equivalentaccess.shop.client;

/**
 * What a shop row says about itself, free of Minecraft types so it can be tested.
 * A locked row names what is missing, an owned row says it is done, otherwise the entry's own note is shown.
 */
record RowStatus(String button, String line, Tone tone) {
    enum Tone { NORMAL, LOCKED, DONE }

    static RowStatus of(boolean owned, boolean teaches, String lock, String note, String price) {
        if (owned) return new RowStatus(teaches ? "Learned" : "Owned", note, Tone.DONE);
        if (!lock.isEmpty()) return new RowStatus("Locked", lock, Tone.LOCKED);
        return new RowStatus(price, note, Tone.NORMAL);
    }
}
