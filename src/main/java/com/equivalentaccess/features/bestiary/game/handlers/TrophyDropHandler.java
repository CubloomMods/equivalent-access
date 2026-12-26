package com.equivalentaccess.features.bestiary.game.handlers;

import com.equivalentaccess.features.bestiary.sigil.game.mixins.LootDropAccessor;
import com.equivalentaccess.features.codex.game.services.IconsService;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Adds a creature's trophy to what it drops for a player. */
public final class TrophyDropHandler {
    /** The trophy of a creature id, if it has one. */
    private final Function<String, Optional<String>> trophies;

    /** Drops what {@code trophies} names for a creature id. */
    public TrophyDropHandler(Function<String, Optional<String>> trophies) {
        this.trophies = trophies;
    }

    /** Runs before the drops of a summoned creature are thinned, so that the rules reach it. */
    public void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.getKillCredit() instanceof ServerPlayer player)
                || player instanceof FakePlayer
                || entity instanceof ServerPlayer
                || !dropsLoot(entity)) {
            return;
        }
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        trophies.apply(id)
                .flatMap(IconsService::of)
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

    /** Whether the game would give this creature loot: the rule is on and it is one that drops. */
    private static boolean dropsLoot(LivingEntity entity) {
        return entity.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                && ((LootDropAccessor) entity).equivalentAccess$dropsLoot();
    }
}
