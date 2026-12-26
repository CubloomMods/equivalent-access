package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.features.bestiary.domain.Journal;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import java.util.List;

/** What the server last said the player knows. */
final class JournalBook {
    private Journal journal = new Journal(List.of(), 0);
    private int revision;

    List<JournalRow> known() {
        return journal.known();
    }

    int unknown() {
        return journal.unknown();
    }

    /**
     * Grows with every change, so that what was worked out from the book can be kept until then.
     */
    int revision() {
        return revision;
    }

    void update(Journal whole) {
        journal = whole;
        revision++;
    }

    void update(JournalRow row) {
        update(journal.with(row));
    }

    void pin(String entityId, boolean pinned) {
        update(journal.pinned(entityId, pinned));
    }
}
