package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.summon.integration.SummonMark;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Counts a death for the player the game credits it to, which covers arrows and pets. A machine
 * that acts as a player counts nothing.
 */
final class KillCounter {
    private KillCounter() {}

    /** Runs after anything that might still cancel the death. */
    static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || entity instanceof ServerPlayer) return;
        if (entity.getKillCredit() instanceof ServerPlayer player
                && !(player instanceof FakePlayer)) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
            new PlayerKillBook(player).record(id, SummonMark.isOn(entity));
        }
    }
}
