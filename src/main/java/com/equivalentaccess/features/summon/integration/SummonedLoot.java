package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.domain.LootRule;
import com.equivalentaccess.features.summon.domain.SummonRules;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Lets what a sigil summoned die without dropping anything, or with some drops thinned out, as its
 * creature settings say. Runs last, after other mods added their drops.
 */
final class SummonedLoot {
    private final SummonRules rules;

    /** Follows {@code rules}. */
    SummonedLoot(SummonRules rules) {
        this.rules = rules;
    }

    /** Cancels or thins the drops of a summoned creature. */
    void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!summoned(entity)) return;
        LootRule rule = rules.loot(idOf(entity));
        if (rule.mode() == Enums.LootMode.NONE) {
            event.setCanceled(true);
            return;
        }
        event.getDrops()
                .removeIf(drop -> {
                    String itemId =
                            BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()).toString();
                    return entity.getRandom().nextDouble() >= rule.keepChance(itemId);
                });
    }

    /** Drops no experience when summons drop nothing. */
    void onExperience(LivingExperienceDropEvent event) {
        if (summoned(event.getEntity())
                && rules.loot(idOf(event.getEntity())).mode() == Enums.LootMode.NONE) {
            event.setDroppedExperience(0);
        }
    }

    private static String idOf(LivingEntity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    private static boolean summoned(LivingEntity entity) {
        return entity.getPersistentData().getBoolean(SummonConstants.SUMMONED_TAG);
    }
}
