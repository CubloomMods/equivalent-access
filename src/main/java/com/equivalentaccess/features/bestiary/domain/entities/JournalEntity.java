package com.equivalentaccess.features.bestiary.domain.entities;

import java.util.ArrayList;
import java.util.List;

/**
 * What one player may see of the Bestiary.
 *
 * @param known the creatures the player has met
 * @param unknown how many more there are, of which nothing is told
 */
public record JournalEntity(List<JournalRowEntity> known, int unknown) {
    /** Keeps its own copy of the rows. */
    public JournalEntity {
        known = List.copyOf(known);
    }

    /**
     * The same journal with one row brought up to date. A creature it did not know yet comes off
     * the unknown ones.
     */
    public JournalEntity with(JournalRowEntity row) {
        List<JournalRowEntity> rows = new ArrayList<>(known);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).id().equals(row.id())) {
                rows.set(i, row);
                return new JournalEntity(rows, unknown);
            }
        }
        rows.add(row);
        return new JournalEntity(rows, Math.max(0, unknown - 1));
    }

    /** The same journal with one creature pinned or not. */
    public JournalEntity pinned(String entityId, boolean pinned) {
        return new JournalEntity(
                known.stream()
                        .map(row -> row.id().equals(entityId) ? row.pinned(pinned) : row)
                        .toList(),
                unknown);
    }
}
