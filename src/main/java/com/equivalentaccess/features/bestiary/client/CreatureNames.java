package com.equivalentaccess.features.bestiary.client;

import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/** A creature's name in the player's language. */
final class CreatureNames {
    private CreatureNames() {}

    static Optional<EntityType<?>> type(String entityId) {
        return Optional.ofNullable(ResourceLocation.tryParse(entityId))
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
    }

    static String of(String entityId) {
        return type(entityId).map(t -> t.getDescription().getString()).orElse(entityId);
    }
}
