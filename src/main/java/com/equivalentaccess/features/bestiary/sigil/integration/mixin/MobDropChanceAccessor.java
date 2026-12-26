package com.equivalentaccess.features.bestiary.sigil.integration.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Reads the chance that a mob's gear drops, which the game keeps to itself. */
@Mixin(Mob.class)
public interface MobDropChanceAccessor {
    /** The chance for one slot; over 1 for gear that always drops. */
    @Invoker("getEquipmentDropChance")
    float equivalentAccess$dropChance(EquipmentSlot slot);
}
