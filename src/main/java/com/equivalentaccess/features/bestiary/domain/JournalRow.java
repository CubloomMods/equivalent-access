package com.equivalentaccess.features.bestiary.domain;

/**
 * One creature the player knows, as the contents page lists it.
 *
 * @param needed kills that unlock the sigil
 * @param sigil whether it has a sigil at all
 */
public record JournalRow(String id, Progress progress, int needed, boolean sigil) {
    /** Whether the sigil is unlocked. */
    public boolean sealed() {
        return sigil && progress.defeated() >= needed;
    }

    /** How much of the way to unlocking is done, 0 to 1. */
    public double share() {
        return Math.min(1.0, progress.defeated() / (double) needed);
    }
}
