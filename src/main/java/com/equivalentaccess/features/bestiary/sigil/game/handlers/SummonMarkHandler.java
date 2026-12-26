package com.equivalentaccess.features.bestiary.sigil.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;

/**
 * The mark on a creature a sigil summoned, kept in its saved data. What it splits into or turns
 * into carries it on, so that neither escapes the rules of summoned creatures.
 */
public final class SummonMarkHandler {
    /** Holds functions only: never made. */
    private SummonMarkHandler() {}

    /** Whether a sigil summoned this creature, or what it came from. */
    public static boolean isOn(Entity entity) {
        return entity.getPersistentData().getBoolean(Constants.Summon.SUMMONED_TAG);
    }

    /** Marks a creature as summoned. */
    public static void put(Entity entity) {
        entity.getPersistentData().putBoolean(Constants.Summon.SUMMONED_TAG, true);
    }

    /** Marks the pieces a summoned creature splits into. */
    public static void onSplit(MobSplitEvent event) {
        if (!isOn(event.getParent())) return;
        for (Mob child : event.getChildren()) put(child);
    }

    /** Marks what a summoned creature turns into. */
    public static void onConversion(LivingConversionEvent.Post event) {
        if (isOn(event.getEntity())) put(event.getOutcome());
    }
}
