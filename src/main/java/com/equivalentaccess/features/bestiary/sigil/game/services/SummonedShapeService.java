package com.equivalentaccess.features.bestiary.sigil.game.services;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;

/**
 * What a summoned creature is like, so that it drops what its price counted. The price is learned
 * from the same shape.
 */
public final class SummonedShapeService {
    /** Holds functions only: never made. */
    private SummonedShapeService() {}

    /**
     * Gives a slime the size whose kill the price counts: the smallest, which alone drops slime,
     * and for a magma cube the next one, which alone drops cream.
     */
    public static void size(Entity entity) {
        if (entity instanceof MagmaCube cube) {
            cube.setSize(2, true);
        } else if (entity instanceof Slime slime) {
            slime.setSize(1, true);
        }
    }

    /**
     * Keeps the gear a creature appears with from ever dropping, but for what a fox holds and a
     * strider's saddle, which the game drops whatever the chance and which are a bonus. What it
     * picks up later, or a player puts on it, still drops.
     */
    public static void keepGear(Entity entity) {
        if (!(entity instanceof Mob mob)) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) mob.setDropChance(slot, 0);
    }
}
