package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.features.bestiary.domain.Journal;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import java.util.List;

/** What the server last said the player knows. */
final class JournalBook {
    /** What the server last told, with the changed lines put in. */
    private Journal journal = new Journal(List.of(), 0);

    /** Counts changes, so that a sorted list knows when to be made again. */
    private int revision;

    /** The creatures the player has met. */
    List<JournalRow> known() {
        return journal.known();
    }

    /** How many creatures the player has not met. */
    int unknown() {
        return journal.unknown();
    }

    /**
     * Grows with every change, so that what was worked out from the book can be kept until then.
     */
    int revision() {
        return revision;
    }

    /** Replaces the whole journal. */
    void update(Journal whole) {
        journal = whole;
        revision++;
    }

    /** Replaces or adds one line. */
    void update(JournalRow row) {
        update(journal.with(row));
    }

    /** Pins or unpins one line. */
    void pin(String entityId, boolean pinned) {
        update(journal.pinned(entityId, pinned));
    }
}
