package com.equivalentaccess.features.bestiary.integration;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

/** Every creature the game has: what lives, mods' included, but not players or armor stands. */
final class CreatureCatalog {
    private CreatureCatalog() {}

    /** Their ids. */
    static List<String> ids() {
        return BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> DefaultAttributes.hasSupplier(type))
                .filter(type -> type != EntityType.PLAYER && type != EntityType.ARMOR_STAND)
                .map(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())
                .toList();
    }
}
