package com.equivalentaccess.summon;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/** Lets what a sigil summoned die without dropping anything, when summon.json says so ("noLoot"). Runs last, after other mods added their drops. */
final class SummonedLoot {
    private SummonedLoot() {}

    private static boolean suppress(LivingEntity entity) {
        return SummonService.SETTINGS.get().suppressesLoot(entity.getPersistentData().getBoolean(SummonService.SUMMONED_TAG));
    }

    static void onDrops(LivingDropsEvent event) {
        if (suppress(event.getEntity())) event.setCanceled(true);
    }

    static void onExperience(LivingExperienceDropEvent event) {
        if (suppress(event.getEntity())) event.setDroppedExperience(0);
    }
}
