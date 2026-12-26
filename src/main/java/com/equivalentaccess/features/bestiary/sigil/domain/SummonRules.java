package com.equivalentaccess.features.bestiary.sigil.domain;

/** What the pack lets sigils do, as whoever owns the creature settings says. */
public interface SummonRules {
    /** Whether a sigil of this creature works. */
    boolean allows(String entityId);

    /** What a summoned one leaves behind. */
    LootRule loot(String entityId);
}
