package com.equivalentaccess.features.bestiary.game.services;

import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

/** Every creature the game has: what lives, mods' included, but not players or armor stands. */
public final class CreatureCatalogService {
    // registries are fixed by the time anything asks, so the list is made once
    /** The ids, made once: registries are fixed by the time anything asks. */
    private static final List<String> IDS = list();

    /** The same ids, for looking one up. */
    private static final Set<String> SET = Set.copyOf(IDS);

    /** Holds functions only: never made. */
    private CreatureCatalogService() {}

    /** Their ids. */
    public static List<String> ids() {
        return IDS;
    }

    /** Whether the game has a creature of this id. */
    public static boolean has(String entityId) {
        return SET.contains(entityId);
    }

    /** Every type with living attributes, but for players and armor stands. */
    private static List<String> list() {
        return BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> DefaultAttributes.hasSupplier(type))
                .filter(type -> type != EntityType.PLAYER && type != EntityType.ARMOR_STAND)
                .map(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())
                .toList();
    }
}
