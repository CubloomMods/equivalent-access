package com.equivalentaccess.features.bestiary.domain.calculators;

import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.RowBarEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;

/**
 * Picks what a creature's line shows progress toward, so that a bar only shows with more to earn.
 */
public final class RowBarCalculator {
    /** Holds functions only: never made. */
    private RowBarCalculator() {}

    /** The sigil until it unlocks, then the next milestone, then only the last one's name. */
    public static RowBarEntity of(JournalRowEntity row) {
        int defeated = row.progress().defeated();
        if (!row.sigil()) return new RowBarEntity(defeated, 0, "", false);
        if (!row.sealed()) return new RowBarEntity(defeated, row.needed(), "", true);
        StandingEntity standing = row.standing();
        if (standing.nextKills() > 0) {
            return new RowBarEntity(defeated, standing.nextKills(), standing.next(), false);
        }
        return new RowBarEntity(defeated, 0, standing.title(), false);
    }
}
