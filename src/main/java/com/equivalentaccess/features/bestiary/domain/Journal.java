package com.equivalentaccess.features.bestiary.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * What one player may see of the Bestiary.
 *
 * @param known the creatures the player has met
 * @param unknown how many more there are, of which nothing is told
 */
public record Journal(List<JournalRow> known, int unknown) {
    /** Keeps its own copy of the rows. */
    public Journal {
        known = List.copyOf(known);
    }

    /**
     * The same journal with one row brought up to date. A creature it did not know yet comes off
     * the unknown ones.
     */
    public Journal with(JournalRow row) {
        List<JournalRow> rows = new ArrayList<>(known);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).id().equals(row.id())) {
                rows.set(i, row);
                return new Journal(rows, unknown);
            }
        }
        rows.add(row);
        return new Journal(rows, Math.max(0, unknown - 1));
    }

    /** The same journal with one creature pinned or not. */
    public Journal pinned(String entityId, boolean pinned) {
        return new Journal(
                known.stream()
                        .map(row -> row.id().equals(entityId) ? row.pinned(pinned) : row)
                        .toList(),
                unknown);
    }
}
