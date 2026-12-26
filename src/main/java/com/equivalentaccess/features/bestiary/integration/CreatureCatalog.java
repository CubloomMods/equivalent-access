package com.equivalentaccess.features.bestiary.integration;

import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

/** Every creature the game has: what lives, mods' included, but not players or armor stands. */
final class CreatureCatalog {
    private CreatureCatalog() {}

    // Registries are fixed once the game runs, so the list is made once.
    private static final class Held {
        private static final List<String> IDS = list();
        private static final Set<String> SET = Set.copyOf(IDS);
    }

    /** Their ids. */
    static List<String> ids() {
        return Held.IDS;
    }

    /** Whether the game has a creature of this id. */
    static boolean has(String entityId) {
        return Held.SET.contains(entityId);
    }

    private static List<String> list() {
        return BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> DefaultAttributes.hasSupplier(type))
                .filter(type -> type != EntityType.PLAYER && type != EntityType.ARMOR_STAND)
                .map(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())
                .toList();
    }
}
