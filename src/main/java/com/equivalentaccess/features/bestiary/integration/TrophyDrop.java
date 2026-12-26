package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.shared.codex.Icons;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Adds a creature's trophy to what it drops for a player. */
final class TrophyDrop {
    private final Function<String, Optional<String>> trophies;

    /** Drops what {@code trophies} names for a creature id. */
    TrophyDrop(Function<String, Optional<String>> trophies) {
        this.trophies = trophies;
    }

    /** Runs before the drops of a summoned creature are thinned, so that the rules reach it. */
    void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.getKillCredit() instanceof ServerPlayer player)
                || player instanceof FakePlayer
                || entity instanceof ServerPlayer) {
            return;
        }
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        trophies.apply(id)
                .flatMap(Icons::of)
                .ifPresent(trophy ->
                        event.getDrops()
                                .add(
                                        new ItemEntity(
                                                entity.level(),
                                                entity.getX(),
                                                entity.getY(),
                                                entity.getZ(),
                                                trophy)));
    }
}
