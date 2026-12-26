package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.features.bestiary.domain.JournalRow;
import java.util.List;

/** What the server last said the player knows. */
final class JournalBook {
    private List<JournalRow> known = List.of();
    private int unknown;

    List<JournalRow> known() {
        return known;
    }

    int unknown() {
        return unknown;
    }

    void pin(String entityId, boolean pinned) {
        known =
                known.stream()
                        .map(row -> row.id().equals(entityId) ? row.pinned(pinned) : row)
                        .toList();
    }

    void update(List<JournalRow> rows, int others) {
        known = List.copyOf(rows);
        unknown = others;
    }
}
