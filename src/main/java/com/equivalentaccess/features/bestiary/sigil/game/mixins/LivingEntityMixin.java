package com.equivalentaccess.features.bestiary.sigil.game.mixins;

import com.equivalentaccess.features.bestiary.sigil.game.services.CarriedItemsService;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tells what a creature carried from what its death makes. No event separates the two: the game
 * fires one only after both are in the same list, when saddles and chests are already gone.
 */
@Mixin(LivingEntity.class)
@SuppressWarnings("UnusedMethod") // the game calls them once the mixin is applied
abstract class LivingEntityMixin {
    /** Notes what the creature carries for as long as its death drops things. */
    @WrapMethod(method = "dropAllDeathLoot")
    private void equivalentAccess$noteCarried(
            ServerLevel level, DamageSource source, Operation<Void> original) {
        CarriedItemsService.whileDying(
                (LivingEntity) (Object) this, () -> original.call(level, source));
    }

    /** Notes what emptying its equipment drops. Wraps, so another mod can wrap the same call. */
    @WrapOperation(
            method = "dropAllDeathLoot",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/LivingEntity;dropEquipment()V"))
    private void equivalentAccess$noteEquipment(LivingEntity entity, Operation<Void> original) {
        CarriedItemsService.whileEmptying(entity, () -> original.call(entity));
    }
}
