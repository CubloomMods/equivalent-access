package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.equivalentaccess.features.summon.domain.SummonSettingsRepository;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Lets what a sigil summoned die without dropping anything, or with some drops thinned out, as
 * {@code summon.json} says. Runs last, after other mods added their drops.
 */
final class SummonedLoot {
    private final SummonSettingsRepository settings;

    /** Follows {@code settings}. */
    SummonedLoot(SummonSettingsRepository settings) {
        this.settings = settings;
    }

    /** Cancels or thins the drops of a summoned creature. */
    void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!summoned(entity)) return;
        SummonSettings current = settings.get();
        if (current.suppressesLoot(true)) {
            event.setCanceled(true);
            return;
        }
        String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        event.getDrops()
                .removeIf(drop -> {
                    String itemId =
                            BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()).toString();
                    return entity.getRandom().nextDouble() >= current.keepChance(entityId, itemId);
                });
    }

    /** Drops no experience when summons drop nothing. */
    void onExperience(LivingExperienceDropEvent event) {
        if (summoned(event.getEntity()) && settings.get().suppressesLoot(true)) {
            event.setDroppedExperience(0);
        }
    }

    private static boolean summoned(LivingEntity entity) {
        return entity.getPersistentData().getBoolean(SummonConstants.SUMMONED_TAG);
    }
}
