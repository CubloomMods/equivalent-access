package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.domain.SummonSettings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Lets what a sigil summoned die without dropping anything ("noLoot"), or with some drops thinned
 * out ("lootCuts"), as summon.json says. Runs last, after other mods added their drops.
 */
final class SummonedLoot {
    private SummonedLoot() {}

    private static boolean suppress(LivingEntity entity) {
        return SummonService.SETTINGS
                .get()
                .suppressesLoot(
                        entity.getPersistentData().getBoolean(SummonConstants.SUMMONED_TAG));
    }

    static void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (suppress(entity)) {
            event.setCanceled(true);
        } else if (entity.getPersistentData().getBoolean(SummonConstants.SUMMONED_TAG)) {
            SummonSettings settings = SummonService.SETTINGS.get();
            String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
            event.getDrops()
                    .removeIf(drop -> {
                        String itemId =
                                BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()).toString();
                        return entity.getRandom().nextDouble()
                                >= settings.keepChance(entityId, itemId);
                    });
        }
    }

    static void onExperience(LivingExperienceDropEvent event) {
        if (suppress(event.getEntity())) event.setDroppedExperience(0);
    }
}
