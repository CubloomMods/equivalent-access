package com.equivalentaccess.features.codex.game.services;

import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The item icons tabs and rows draw. */
public final class IconsService {
    /** Holds functions only: never made. */
    private IconsService() {}

    /** A stack of the item with this id, if the game has it. */
    public static Optional<ItemStack> of(String itemId) {
        return Optional.ofNullable(ResourceLocation.tryParse(itemId))
                .flatMap(BuiltInRegistries.ITEM::getOptional)
                .map(ItemStack::new);
    }
}
