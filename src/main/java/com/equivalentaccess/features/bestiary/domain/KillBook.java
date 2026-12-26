package com.equivalentaccess.features.bestiary.domain;

/** The kills of one player. */
public interface KillBook {
    /** The kills of one creature. */
    Progress of(String entityId);

    /** Counts one more kill, apart for creatures a sigil summoned. */
    void record(String entityId, boolean summoned);
}
