package com.equivalentaccess.features.bestiary.sigil.domain.repositories;

import com.equivalentaccess.features.bestiary.sigil.domain.entities.LootRuleEntity;

/** What the pack lets sigils do, as whoever owns the creature settings says. */
public interface SummonRulesRepository {
    /** Whether a sigil of this creature works. */
    boolean allows(String entityId);

    /** What a summoned one leaves behind. */
    LootRuleEntity loot(String entityId);
}
