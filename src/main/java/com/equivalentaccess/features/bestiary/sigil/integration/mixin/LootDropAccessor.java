package com.equivalentaccess.features.bestiary.sigil.integration.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Asks the game whether a creature drops loot at all, which it keeps to itself. */
@Mixin(LivingEntity.class)
public interface LootDropAccessor {
    /** False for the young of animals, among others. */
    @Invoker("shouldDropLoot")
    boolean equivalentAccess$dropsLoot();
}
