package com.equivalentaccess.features.bestiary.client.states;

import com.equivalentaccess.features.bestiary.domain.entities.JournalEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import java.util.List;

/** What the server last said the player knows. */
public final class JournalBookState {
    /** What the server last told, with the changed lines put in. */
    private JournalEntity journal = new JournalEntity(List.of(), 0);

    /** Counts changes, so that a sorted list knows when to be made again. */
    private int revision;

    /** The creatures the player has met. */
    public List<JournalRowEntity> known() {
        return journal.known();
    }

    /** How many creatures the player has not met. */
    public int unknown() {
        return journal.unknown();
    }

    /**
     * Grows with every change, so that what was worked out from the book can be kept until then.
     */
    public int revision() {
        return revision;
    }

    /** Replaces the whole journal. */
    public void update(JournalEntity whole) {
        journal = whole;
        revision++;
    }

    /** Replaces or adds one line. */
    public void update(JournalRowEntity row) {
        update(journal.with(row));
    }

    /** Pins or unpins one line. */
    public void pin(String entityId, boolean pinned) {
        update(journal.pinned(entityId, pinned));
    }
}
