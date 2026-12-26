package com.equivalentaccess.features.bestiary.client;

import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/** A creature's name in the player's language. */
final class CreatureNames {
    /** Holds functions only: never made. */
    private CreatureNames() {}

    /** The creature type of an id; empty when no mod here has it. */
    static Optional<EntityType<?>> type(String entityId) {
        return Optional.ofNullable(ResourceLocation.tryParse(entityId))
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
    }

    /** The creature's translated name, or the id itself when it is unknown. */
    static String of(String entityId) {
        return type(entityId).map(t -> t.getDescription().getString()).orElse(entityId);
    }
}
