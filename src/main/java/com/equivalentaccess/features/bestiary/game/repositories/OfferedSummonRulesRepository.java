package com.equivalentaccess.features.bestiary.game.repositories;

import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.LootRuleEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.SummonRulesRepository;
import com.equivalentaccess.features.bestiary.game.services.CreatureCatalogService;
import com.equivalentaccess.features.bestiary.game.services.SigilOffersService;

/** What sigils may do, by each creature's settings. */
public final class OfferedSummonRulesRepository implements SummonRulesRepository {
    /** Settings of creatures. */
    private final SigilOffersService offers;

    /** Rules from the settings of {@code offers}. */
    public OfferedSummonRulesRepository(SigilOffersService offers) {
        this.offers = offers;
    }

    /** Whether the creature has a sigil. */
    @Override
    public boolean allows(String entityId) {
        return CreatureCatalogService.has(entityId) && offers.settings(entityId).sigil();
    }

    /** The creature's loot settings. */
    @Override
    public LootRuleEntity loot(String entityId) {
        CreatureSettingsEntity settings = offers.settings(entityId);
        return new LootRuleEntity(settings.loot(), settings.keep());
    }
}
