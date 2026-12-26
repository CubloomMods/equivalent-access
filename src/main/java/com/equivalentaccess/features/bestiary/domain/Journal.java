package com.equivalentaccess.features.bestiary.domain;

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
}
