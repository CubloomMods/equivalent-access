package com.equivalentaccess.features.bestiary.domain.entities;

import java.util.List;

/**
 * One creature the player knows, as the contents page lists it.
 *
 * @param needed kills that unlock the sigil
 * @param sigil whether it has a sigil at all
 * @param price copper for one sigil, 0 when none is sold
 * @param drops the drop slots of its page
 * @param portraitScale how large to draw it, 1 being fitted to the frame
 * @param favourite whether the player pinned it
 * @param standing where the player is among its milestones
 */
public record JournalRowEntity(
        String id,
        ProgressEntity progress,
        int needed,
        boolean sigil,
        long price,
        List<DropLineEntity> drops,
        double portraitScale,
        boolean favourite,
        StandingEntity standing) {
    /** Keeps its own copy of the drops. */
    public JournalRowEntity {
        drops = List.copyOf(drops);
    }

    /** A row with no drops seen, drawn as fitted. */
    public JournalRowEntity(String id, ProgressEntity progress, int needed, boolean sigil) {
        this(id, progress, needed, sigil, 0, List.of(), 1, false, StandingEntity.NONE);
    }

    /** The same row, pinned or not. */
    public JournalRowEntity pinned(boolean now) {
        return new JournalRowEntity(
                id, progress, needed, sigil, price, drops, portraitScale, now, standing);
    }

    /** Whether the sigil is unlocked. */
    public boolean sealed() {
        return sigil && progress.defeated() >= needed;
    }

    /** How much of the way to unlocking is done, 0 to 1. */
    public double share() {
        return Math.min(1.0, progress.defeated() / (double) needed);
    }
}
